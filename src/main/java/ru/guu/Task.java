package ru.guu;

// Одна задача. Статус хранится в данных, а цвет задаётся в View.
public class Task {
    public final int id;
    public final String name;
    public final boolean done;

    public Task(int id, String name, boolean done) {
        this.id = id;
        this.name = name;
        this.done = done;
    }
}
