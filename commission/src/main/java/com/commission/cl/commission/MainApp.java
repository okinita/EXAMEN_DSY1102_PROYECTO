package com.commission.cl.commission;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        SceneManager.setStage(stage);
        SceneManager.cambiarEscena("login-view");
        stage.setTitle("Gestor de Comisiones");
        stage.show();
    }
}
