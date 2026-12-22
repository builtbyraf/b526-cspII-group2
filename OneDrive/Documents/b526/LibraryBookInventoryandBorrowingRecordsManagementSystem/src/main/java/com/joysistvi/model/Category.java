package com.joysistvi.model;

public class Category {
    private int id;
    private String name;
    private boolean archived;

    public Category() {}

    public Category(int id, String name, boolean archived) {
        this.id = id;
        this.name = name;
        this.archived = archived;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    @Override
    public String toString() {
        return "Category{id=" + id + ", name='" + name + "', archived=" + archived + "}";
    }
}