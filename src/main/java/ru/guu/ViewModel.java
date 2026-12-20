package ru.guu;

import java.sql.SQLException;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

// Полный список хранится отдельно. Фильтр изменяет только то, что видно на экране.
public class ViewModel {
    private final TaskDatabase database;
    private final ObservableList<Task> all = FXCollections.observableArrayList();
    public final FilteredList<Task> tasks = new FilteredList<>(all, task -> true);
    public final StringProperty message = new SimpleStringProperty("");

    public ViewModel(TaskDatabase database) throws SQLException {
        this.database = database;
        reload();
    }

    private void reload() throws SQLException {
        all.setAll(database.read());
    }

    public void filter(String value) {
        switch (value) {
            case "Выполненные" -> tasks.setPredicate(task -> task.done);
            case "Невыполненные" -> tasks.setPredicate(task -> !task.done);
            default -> tasks.setPredicate(task -> true);
        }
    }

    public boolean add(String name) {
        if (name == null || name.trim().isEmpty()) {
            message.set("Введите название задачи");
            return false;
        }
        try {
            database.add(name.trim());
            reload();
            message.set("Задача добавлена");
            return true;
        } catch (SQLException e) {
            message.set("Ошибка базы: " + e.getMessage());
            return false;
        }
    }

    public void toggle(Task task) {
        if (task == null) return;
        try {
            database.update(task.id, !task.done);
            // Новые объекты из базы заново проходят фильтр и обновляют ячейки.
            reload();
            message.set("Статус сохранён");
        } catch (SQLException e) {
            message.set("Ошибка базы: " + e.getMessage());
        }
    }

    public void delete(Task task) {
        if (task == null) {
            message.set("Сначала выберите задачу");
            return;
        }
        try {
            database.delete(task.id);
            reload();
            message.set("Задача удалена");
        } catch (SQLException e) {
            message.set("Ошибка базы: " + e.getMessage());
        }
    }
}
