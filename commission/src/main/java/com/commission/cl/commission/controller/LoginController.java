package com.commission.cl.commission.controller;

import com.commission.cl.commission.SceneManager;
import com.commission.cl.commission.connection.SistemaLogin;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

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
    void registrarse(){
        String username = validarTexto(txtUsuario);
        String pass = validarTexto(psswdContrasena);
        if (login.registrarUsuario(username,pass)){
            lblLoginMensaje.setText("¡Usuario registrado! Ahora inicia sesión");
            psswdContrasena.clear();

        }
        else{
            lblLoginMensaje.setText("El usuario ya existe");
        }

    }

    private String validarTexto(TextField campo){
        String texto = campo.getText().trim();
        if (texto.isEmpty()){
            throw new IllegalArgumentException("Debes ingresar usuario y contraseña");
        }
        return texto;
    }
    @FXML
    void ingresoLogin() {
        String username = validarTexto(txtUsuario);
        String pass = validarTexto(psswdContrasena);
        if (login.autenticar(username, pass)){
            SceneManager.cambiarEscena("vistaCliente");
        }
        else {
            lblLoginMensaje.setText("¡Usuario o contraseña incorrecto!");
        }







    }

    @FXML
    void salir() {

    }

}

