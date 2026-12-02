package com.commission.cl.commission.controller;

import com.commission.cl.commission.SceneManager;
import com.commission.cl.commission.login.SistemaLogin;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class LoginController{

    @FXML
    private Button btnIngresar;

    @FXML
    private Button btnSalir;
    @FXML
    private Button btnRegistrar;


    @FXML
    private PasswordField psswdContrasena;

    @FXML
    private TextField txtUsuario;

    @FXML
    private Label lblLoginMensaje;

    private final SistemaLogin login = new SistemaLogin();;


    @FXML
    void registrarse() {
        try {
            String username = validarTexto(txtUsuario);
            String pass = validarTexto(psswdContrasena);
            if (login.registrarUsuario(username, pass)) {
                lblLoginMensaje.setText("¡Usuario registrado! Ahora inicia sesión");
                psswdContrasena.clear();

            }

        }
        catch (IllegalArgumentException e) {
            lblLoginMensaje.setText(e.getMessage());
        }
        catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                lblLoginMensaje.setText("El usuario ya existe, elige otro nombre");
            } else {
                lblLoginMensaje.setText("Error de conexión con la base de datos");
                e.printStackTrace();
            }
        }
    }


    @FXML
    void ingresoLogin() {
        try {
            String username = validarTexto(txtUsuario);
            String pass = validarTexto(psswdContrasena);
            if (login.autenticar(username, pass)) {
                SceneManager.cambiarEscena("main-view");
            } else {
                lblLoginMensaje.setText("¡Usuario o contraseña incorrecto!");
            }
        }
        catch (IllegalArgumentException e){
            lblLoginMensaje.setText(e.getMessage());

        }

    }

    @FXML
    void salir() {
        Platform.exit();

    }

    private String validarTexto(TextField campo){
        String texto = campo.getText().trim();
        if (texto.isEmpty()){
            throw new IllegalArgumentException("Debes ingresar usuario y contraseña");
        }
        return texto;
    }

}

