package com.example.mathrepo.data;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mathrepo.database.DatabaseHelper;
import com.example.mathrepo.model.Answer;
import com.example.mathrepo.model.Question;
import com.example.mathrepo.model.Topic;

import java.util.ArrayList;
import java.util.List;

/** Synchronous, read-only queries. Call from a background worker, not the UI thread. */
public final class QuestionRepository {
    private final DatabaseHelper helper;

    public QuestionRepository(DatabaseHelper helper) {
        this.helper = helper;
    }

    public List<Topic> getTopics() {
        SQLiteDatabase db = helper.getReadableDatabase();
        List<Topic> result = new ArrayList<>();
        try (Cursor cursor = db.query("topics", new String[]{"id", "name", "is_available"},
                null, null, null, null, "id")) {
            while (cursor.moveToNext()) {
                result.add(new Topic(cursor.getInt(0), cursor.getString(1), cursor.getInt(2) != 0));
            }
        }
        return result;
    }

    public List<Question> getQuestionsByTopic(int topicId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        List<Question> result = new ArrayList<>();
        try (Cursor cursor = db.query("questions", new String[]{"id", "topic_id", "expression"},
                "topic_id = ?", new String[]{String.valueOf(topicId)}, null, null, "id")) {
            while (cursor.moveToNext()) {
                result.add(readQuestion(cursor));
            }
        }
        return result;
    }

    /** Returns null if the requested question is absent. */
    public Question getQuestionById(int questionId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query("questions", new String[]{"id", "topic_id", "expression"},
                "id = ?", new String[]{String.valueOf(questionId)}, null, null, null)) {
            return cursor.moveToFirst() ? readQuestion(cursor) : null;
        }
    }

    public List<Answer> getAnswersByQuestion(int questionId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        List<Answer> result = new ArrayList<>();
        try (Cursor cursor = db.query("answers", new String[]{"id", "question_id", "text", "is_correct"},
                "question_id = ?", new String[]{String.valueOf(questionId)}, null, null, "id")) {
            while (cursor.moveToNext()) {
                result.add(new Answer(cursor.getInt(0), cursor.getInt(1), cursor.getString(2),
                        cursor.getInt(3) != 0));
            }
        }
        return result;
    }

    private static Question readQuestion(Cursor cursor) {
        return new Question(cursor.getInt(0), cursor.getInt(1), cursor.getString(2));
    }
}
