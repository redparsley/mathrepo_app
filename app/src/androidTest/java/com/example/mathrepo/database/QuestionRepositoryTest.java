package com.example.mathrepo.database;

import static org.junit.Assert.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.mathrepo.data.QuestionRepository;
import com.example.mathrepo.model.Answer;
import com.example.mathrepo.model.Question;
import com.example.mathrepo.model.Topic;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class QuestionRepositoryTest {
    private DatabaseHelper newInMemoryDatabase() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        return new DatabaseHelper(context, null);
    }

    @Test
    public void seededBankHasFourChoicesAndOneCorrectAnswerPerQuestion() {
        try (DatabaseHelper helper = newInMemoryDatabase()) {
            QuestionRepository repository = new QuestionRepository(helper);
            List<Topic> topics = repository.getTopics();
            assertEquals(5, topics.size());
            int availableTopics = 0;
            int questions = 0;
            for (Topic topic : topics) {
                List<Question> bank = repository.getQuestionsByTopic(topic.getId());
                if (topic.isAvailable()) {
                    availableTopics++;
                    assertEquals(8, bank.size());
                } else {
                    assertTrue(bank.isEmpty());
                }
                for (Question question : bank) {
                    questions++;
                    List<Answer> answers = repository.getAnswersByQuestion(question.getId());
                    assertEquals(4, answers.size());
                    int correct = 0;
                    for (Answer answer : answers) {
                        assertEquals(question.getId(), answer.getQuestionId());
                        if (answer.isCorrect()) {
                            correct++;
                        }
                    }
                    assertEquals(1, correct);
                }
            }
            assertEquals(4, availableTopics);
            assertEquals(32, questions);
            assertNotNull(repository.getQuestionById(1));
            assertEquals("\\log_{5}(20 - x) = 2", repository.getQuestionById(1).getExpression());
            assertEquals("\\text{решений нет}", repository.getAnswersByQuestion(1).get(0).getText());
            assertNull(repository.getQuestionById(-1));
            assertTrue(repository.getAnswersByQuestion(-1).isEmpty());
            assertEquals("x = -5", repository.getAnswersByQuestion(1).get(2).getText());
            assertTrue(repository.getAnswersByQuestion(1).get(2).isCorrect());
        }
    }

    @Test
    public void upgradesExistingVersionTwoWithoutChangingOriginalExercises() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "migration-" + UUID.randomUUID() + ".db";
        try {
            try (SQLiteDatabase old = context.openOrCreateDatabase(databaseName, 0, null)) {
                old.setForeignKeyConstraintsEnabled(true);
                for (String asset : new String[]{"schema.sql", "seed.sql"}) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                            context.getAssets().open("database/" + asset), StandardCharsets.UTF_8))) {
                        StringBuilder sql = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.trim().isEmpty() || line.trim().startsWith("--")) continue;
                            sql.append(line).append('\n');
                            if (line.trim().endsWith(";")) {
                                old.execSQL(sql.toString());
                                sql.setLength(0);
                            }
                        }
                    }
                }
                old.setVersion(2);
            }
            try (DatabaseHelper helper = new DatabaseHelper(context, databaseName)) {
                QuestionRepository repo = new QuestionRepository(helper);
                assertEquals(3, helper.getReadableDatabase().getVersion());
                assertEquals(8, repo.getQuestionsByTopic(1).size());
                assertEquals("x = -5", repo.getAnswersByQuestion(1).get(2).getText());
                assertTrue(repo.getAnswersByQuestion(1).get(2).isCorrect());
                assertNotNull(repo.getQuestionById(32));
            }
        } finally {
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void constraintsRejectOrphansInvalidFlagsAndSecondCorrectAnswer() {
        try (DatabaseHelper helper = newInMemoryDatabase()) {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues row = new ContentValues();
            row.put("question_id", -1);
            row.put("text", "test");
            row.put("is_correct", 0);
            assertThrows(SQLiteConstraintException.class, () -> db.insertOrThrow("answers", null, row));
            row.put("question_id", 1);
            row.put("is_correct", 2);
            assertThrows(SQLiteConstraintException.class, () -> db.insertOrThrow("answers", null, row));
            row.put("is_correct", 1);
            assertThrows(SQLiteConstraintException.class, () -> db.insertOrThrow("answers", null, row));
        }
    }
}
