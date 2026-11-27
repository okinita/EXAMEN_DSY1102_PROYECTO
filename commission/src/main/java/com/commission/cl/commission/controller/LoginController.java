package com.commission.cl.commission.controller;

import com.commission.cl.commission.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML
    private Button btnIngresar;

    @FXML
    private Button btnSalir;


    @FXML
    private PasswordField psswdContrasena;

    @FXML
    private TextField txtUsuario;

    @FXML
    private Label lblLoginMensaje;


    @FXML
    void ingresoLogin(ActionEvent event) {

        String username = txtUsuario.getText().trim();
        String password = psswdContrasena.getText().trim();

        if (username.isEmpty() && password.isEmpty()){

            lblLoginMensaje.setText("Debes ingresar Usuario y Contraseña!");

        }
        else{
            SceneManager.cambiarEscena("vistaCliente");
        }




    }

    @FXML
    void salir(ActionEvent event) {

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }
}

