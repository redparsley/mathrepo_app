package com.example.mathrepo.model;

public final class Answer {
    private final int id;
    private final int questionId;
    private final String text;
    private final boolean correct;

    public Answer(int id, int questionId, String text, boolean correct) {
        this.id = id;
        this.questionId = questionId;
        this.text = text;
        this.correct = correct;
    }

    public int getId() {
        return id;
    }

    public int getQuestionId() {
        return questionId;
    }

    public String getText() {
        return text;
    }

    public boolean isCorrect() {
        return correct;
    }
}
