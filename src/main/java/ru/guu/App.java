package ru.guu;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        try {
            String file = getParameters().getNamed().getOrDefault("db", "tasks.db");
            ViewModel model = new ViewModel(new TaskDatabase(file));
            stage.setScene(new Scene(new View(model), 580, 460));
            stage.setTitle("ЛЗ17 — Пономарева Ольга");
            stage.show();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Не удалось открыть базу: " + e.getMessage()).showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
