package com.commission.cl.commission;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.kordamp.bootstrapfx.BootstrapFX;

import java.io.IOException;
import java.net.URL;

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

            Scene scene = new Scene(root);
            aplicarEstilos(scene);

            stagePrimaria.setScene(scene);

            if ("login-view".equals(fxml)) {
                stagePrimaria.setMinWidth(0);
                stagePrimaria.setMinHeight(0);
                stagePrimaria.setResizable(false);
                stagePrimaria.sizeToScene();
            } else {
                stagePrimaria.setResizable(true);
                stagePrimaria.setMinWidth(950);
                stagePrimaria.setMinHeight(620);
                stagePrimaria.setWidth(1120);
                stagePrimaria.setHeight(700);
            };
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

    public static void aplicarEstilos(Scene scene){
        Font.loadFont(SceneManager.class.getResourceAsStream("/com/commission/cl/commission/fonts/Quicksand-Medium.ttf"), 14);
        Font.loadFont(SceneManager.class.getResourceAsStream("/com/commission/cl/commission/fonts/Quicksand-Bold.ttf"), 14);
        scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());
        URL cssUrl = SceneManager.class.getResource("/com/commission/cl/commission/css/estilos.css");
        if (cssUrl != null){
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }
}
