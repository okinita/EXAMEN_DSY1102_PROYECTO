package com.commission.cl.commission.controller;

import com.commission.cl.commission.SceneManager;
import com.commission.cl.commission.login.SesionUsuario;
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
    private Button btnConfig;

    @FXML
    private StackPane contenedorCentral;


    @FXML
    void initialize(){
        SceneManager.setContenedorCentral(contenedorCentral);
        actualizarEstadoMenu(true);
        SceneManager.cambiarSubVista("dashboard-view");
    }

    @FXML
    void irADashboard(){
        SceneManager.cambiarSubVista("dashboard-view");

    }

    @FXML
    void cerrar() {
        SesionUsuario.cerrarSesion();
        SceneManager.cambiarEscena("login-view");
    }



    @FXML
    void irAClientes() {
        SceneManager.cambiarSubVista("cliente-view");


    }

    @FXML
    void irAComision() {
        SceneManager.cambiarSubVista("comm-view");

    }
    @FXML void irAConfiguracion(){
        SceneManager.cambiarSubVista("config-view");
    }

    public void actualizarEstadoMenu(boolean sesionActiva) {
        btnDashboard.setDisable(!sesionActiva);
        btnClientes.setDisable(!sesionActiva);
        btnComision.setDisable(!sesionActiva);
        btnConfig.setDisable(!sesionActiva);
        btnCerrar.setDisable(!sesionActiva);
    }



}

