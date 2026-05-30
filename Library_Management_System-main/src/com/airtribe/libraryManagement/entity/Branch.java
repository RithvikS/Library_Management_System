package com.airtribe.libraryManagement.entity;

public class Branch {
    private final String id;
    private String name;

    public Branch(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
