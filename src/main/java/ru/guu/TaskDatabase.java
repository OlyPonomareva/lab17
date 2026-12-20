package ru.guu;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Только этот класс выполняет SQL. Каждый запрос закрывает свои ресурсы.
public class TaskDatabase {
    private final String url;

    public TaskDatabase(String file) throws SQLException {
        url = "jdbc:sqlite:" + file;
        try (Connection c = DriverManager.getConnection(url);
             Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name TEXT NOT NULL, done INTEGER NOT NULL DEFAULT 0 CHECK(done IN (0, 1)))");
        }
    }

    public List<Task> read() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement s = c.prepareStatement("SELECT id, name, done FROM tasks ORDER BY id");
             ResultSet r = s.executeQuery()) {
            while (r.next()) tasks.add(new Task(r.getInt("id"), r.getString("name"), r.getInt("done") == 1));
        }
        return tasks;
    }

    public void add(String name) throws SQLException {
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement s = c.prepareStatement("INSERT INTO tasks(name, done) VALUES (?, 0)")) {
            s.setString(1, name);
            s.executeUpdate();
        }
    }

    public void update(int id, boolean done) throws SQLException {
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement s = c.prepareStatement("UPDATE tasks SET done = ? WHERE id = ?")) {
            s.setInt(1, done ? 1 : 0);
            s.setInt(2, id);
            s.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection c = DriverManager.getConnection(url);
             PreparedStatement s = c.prepareStatement("DELETE FROM tasks WHERE id = ?")) {
            s.setInt(1, id);
            s.executeUpdate();
        }
    }
}
