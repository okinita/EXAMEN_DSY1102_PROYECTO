package com.commission.cl.commission;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneManager {

    private static Stage stagePrimaria;

    public static void setStage(Stage stage) {
        stagePrimaria = stage;
    }

    public static void cambiarEscena(String fxml){
        try{
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/com/commission/cl/commission/"+ fxml + ".fxml"));
            Parent root = loader.load();

            stagePrimaria.setScene(new Scene(root));
            stagePrimaria.sizeToScene();
            stagePrimaria.centerOnScreen();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
