package com.example.mathrepo.model;

public final class Topic {
    private final int id;
    private final String name;
    private final boolean available;

    public Topic(int id, String name, boolean available) {
        this.id = id;
        this.name = name;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isAvailable() {
        return available;
    }
}
