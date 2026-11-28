package com.commission.cl.commission.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASS = System.getenv("DB_PASSWORD");

    private ConexionDB() {
    }


    public static Connection getConnection() throws SQLException {
        if (URL == null || USER == null || PASS == null){
            throw  new SQLException("Falta configurar las variables de entorno de la base de datos");
        }
        else{
            System.out.println("Conexion APROBADA");
        }
        return DriverManager.getConnection(URL,USER,PASS);
    }

    static void main() throws SQLException {
        Connection cnx = getConnection();
    }

    //https://kzvpqigbopudptigigzq.supabase.co/rest/v1/
}
