package com.commission.cl.commission.connection;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASS = System.getenv("DB_PASSWORD");
    private static HikariDataSource dataSource;
    private ConexionDB() {
    }

    static {
        if (URL != null && USER != null && PASS != null){
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(URL);
            config.setUsername(USER);
            config.setPassword(PASS);

            config.setMaximumPoolSize(4);
            config.setMinimumIdle(1);
            config.setIdleTimeout(300000);
            config.setConnectionTimeout(10000);
            config.addDataSourceProperty("prepareThreshold", "0");

            dataSource = new HikariDataSource(config);

        }
    }


    public static Connection getConnection() throws SQLException {
        if (dataSource == null){
            throw  new SQLException("Falta configurar las variables de entorno de la base de datos");
        }
        else{
            System.out.println("Conexion APROBADA");
        }
        return dataSource.getConnection();


    }
    public static void cerrarPool(){
        if (dataSource != null && !dataSource.isClosed()){
            dataSource.close();
        }
    }


}
