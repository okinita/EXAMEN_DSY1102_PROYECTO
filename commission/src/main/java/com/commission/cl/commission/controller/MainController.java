package com.commission.cl.commission.controller;

import com.commission.cl.commission.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public class MainController {

    @FXML
    private Button btnCerrar;

    @FXML
    private Button btnClientes;

    @FXML
    private Button btnComision;

    @FXML
    private Button btnDashboard;

    @FXML
    private Button btnTarifa;

    @FXML
    private StackPane contenedorCentral;


    @FXML
    void initialize(){
        SceneManager.setContenedorCentral(contenedorCentral);
        SceneManager.cambiarSubVista("login-view");
    }

    @FXML
    void cerrar(ActionEvent event) {

    }

    @FXML
    void irAClientes() {
        SceneManager.cambiarSubVista("cliente-view");


    }

    @FXML
    void irAComision() {
        SceneManager.cambiarSubVista("comm-view");

    }
    @FXML void irATarifa(){
        SceneManager.cambiarSubVista("config-view");
    }

}

