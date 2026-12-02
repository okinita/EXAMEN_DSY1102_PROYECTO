package com.commission.cl.commission.login;

public class SesionUsuario {
    private static int idUsuarioActual = -1;
    private static String usernameActual;

    public static void iniciarSesion(int idUsuario,String username){
        idUsuarioActual = idUsuario;
        usernameActual = username;
    }

    public static int getIdUsuarioActual(){
    return idUsuarioActual;
    }

    public static String getUsernameActual(){
        return usernameActual;
    }

    public static void cerrarSesion(){
        idUsuarioActual = -1;
        usernameActual = null;
    }
}
