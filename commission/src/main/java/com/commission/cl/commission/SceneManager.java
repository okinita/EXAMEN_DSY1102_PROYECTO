package com.commission.cl.commission;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneManager {

    private static Stage stagePrimaria;
    private static StackPane contenedorCentral;


    public static void setStage(Stage stage) {
        stagePrimaria = stage;
    }

    public static void setContenedorCentral(StackPane contenedorCentral) {
        SceneManager.contenedorCentral = contenedorCentral;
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


    public static void cambiarSubVista(String fxml){
        try{
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/com/commission/cl/commission/"+ fxml + ".fxml"));
            Parent vista = loader.load();
            contenedorCentral.getChildren().setAll(vista);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
