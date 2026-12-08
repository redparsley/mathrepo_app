package com.example.mathrepo;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mathrepo.data.QuestionRepository;
import com.example.mathrepo.database.DatabaseHelper;
import com.example.mathrepo.databinding.ActivityTaskBinding;
import com.example.mathrepo.databinding.ItemAnswerBinding;
import com.example.mathrepo.model.Answer;
import com.example.mathrepo.model.Question;
import com.example.mathrepo.ui.FormulaView;
import com.example.mathrepo.ui.ScreenInsets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class TaskActivity extends AppCompatActivity {
    public static final String EXTRA_TOPIC_ID = "com.example.mathrepo.topic_id";

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private ActivityTaskBinding binding;
    private ItemAnswerBinding[] rows;
    private List<Exercise> bank = Collections.emptyList();
    private int index;
    private int selection = -1;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ScreenInsets.apply(this, binding.getRoot());
        rows = new ItemAnswerBinding[]{binding.answer1, binding.answer2, binding.answer3, binding.answer4};
        if (state != null) {
            index = state.getInt("question_index");
            selection = state.getInt("answer_index", -1);
        }
        binding.back.setOnClickListener(v -> finish());
        binding.next.setOnClickListener(v -> {
            if (bank.isEmpty()) return;
            if (index + 1 == bank.size()) {
                finish();
            } else {
                index++;
                selection = -1;
                binding.getRoot().scrollTo(0, 0);
                drawQuestion();
            }
        });
        String[] letters = getResources().getStringArray(R.array.answer_letters);
        for (int i = 0; i < rows.length; i++) {
            int answerIndex = i;
            rows[i].letter.setText(letters[i]);
            rows[i].getRoot().setOnClickListener(v -> {
                if (selection >= 0 || bank.isEmpty()) return;
                selection = answerIndex;
                drawAnswers();
                rows[answerIndex].getRoot().sendAccessibilityEvent(
                        AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
            });
        }
        int topicId = getIntent().getIntExtra(EXTRA_TOPIC_ID, -1);
        worker.execute(() -> loadQuestions(topicId));
    }

    private void loadQuestions(int topicId) {
        List<Exercise> loaded = new ArrayList<>();
        try (DatabaseHelper helper = new DatabaseHelper(getApplicationContext())) {
            QuestionRepository repository = new QuestionRepository(helper);
            for (Question question : repository.getQuestionsByTopic(topicId)) {
                List<Answer> options = repository.getAnswersByQuestion(question.getId());
                int correctCount = 0;
                for (Answer option : options) {
                    if (option.isCorrect()) correctCount++;
                }
                if (options.size() == rows.length && correctCount == 1) {
                    loaded.add(new Exercise(question, options));
                }
            }
        } catch (RuntimeException error) {
            Log.e("Mathrepo", "Could not read the question bank", error);
        }
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (loaded.isEmpty()) {
                binding.loadingMessage.setText(R.string.questions_unavailable);
                return;
            }
            bank = loaded;
            if (index < 0 || index >= bank.size()) {
                index = 0;
                selection = -1;
            }
            binding.loadingMessage.setVisibility(View.GONE);
            binding.questionContent.setVisibility(View.VISIBLE);
            drawQuestion();
        });
    }

    private void drawQuestion() {
        Exercise exercise = bank.get(index);
        binding.questionNumber.setText(getString(R.string.question_number, index + 1));
        binding.questionFormula.showFormula(exercise.question.getExpression(),
                getColor(R.color.math_on_card), true, 25);
        drawAnswers();
    }

    private void drawAnswers() {
        Exercise exercise = bank.get(index);
        boolean answered = selection >= 0;
        for (int i = 0; i < rows.length; i++) {
            ItemAnswerBinding row = rows[i];
            Answer answer = exercise.answers.get(i);
            boolean correct = answered && answer.isCorrect();
            boolean wrong = answered && i == selection && !answer.isCorrect();
            row.getRoot().setBackgroundResource(correct ? R.drawable.bg_answer_correct
                    : wrong ? R.drawable.bg_answer_wrong : R.drawable.bg_answer);
            row.getRoot().setClickable(!answered);
            GradientDrawable badge = (GradientDrawable) row.letter.getBackground().mutate();
            badge.setColor(getColor(correct ? R.color.math_correct_mark
                    : wrong ? R.color.math_wrong_mark : R.color.math_accent));
            row.letter.setTextColor(getColor(correct || wrong ? R.color.math_on_wrong : R.color.math_on_accent));
            row.mark.setVisibility(correct || wrong ? View.VISIBLE : View.INVISIBLE);
            row.mark.setImageResource(correct ? R.drawable.ic_check : R.drawable.ic_close);
            row.mark.setImageTintList(ColorStateList.valueOf(getColor(R.color.math_text)));
            int color = getColor(correct ? R.color.math_on_correct
                    : wrong ? R.color.math_on_wrong : R.color.math_on_card);
            row.formula.showFormula(answer.getText(), color, false, 20);
            String description = getString(R.string.answer_description, row.letter.getText(), answer.getText());
            if (correct || wrong) {
                description = getString(R.string.answer_result_description, description,
                        getString(correct ? R.string.correct_answer : R.string.wrong_answer));
            }
            row.getRoot().setContentDescription(description);
        }
        binding.next.setVisibility(answered ? View.VISIBLE : View.GONE);
        binding.next.setText(index + 1 == bank.size() ? R.string.return_to_topics : R.string.next_question);
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("question_index", index);
        outState.putInt("answer_index", selection);
        super.onSaveInstanceState(outState);
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        if (binding != null) {
            destroyFormula(binding.questionFormula);
            for (ItemAnswerBinding row : rows) destroyFormula(row.formula);
        }
        super.onDestroy();
    }

    private static void destroyFormula(FormulaView view) {
        ((ViewGroup) view.getParent()).removeView(view);
        view.destroy();
    }

    private static final class Exercise {
        final Question question;
        final List<Answer> answers;
        Exercise(Question question, List<Answer> answers) {
            this.question = question;
            this.answers = answers;
        }
    }
}
