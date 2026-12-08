package com.example.mathrepo.model;

public final class Question {
    private final int id;
    private final int topicId;
    private final String expression;

    public Question(int id, int topicId, String expression) {
        this.id = id;
        this.topicId = topicId;
        this.expression = expression;
    }

    public int getId() {
        return id;
    }

    public int getTopicId() {
        return topicId;
    }

    public String getExpression() {
        return expression;
    }
}
