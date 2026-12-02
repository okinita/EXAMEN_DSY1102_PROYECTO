package com.commission.cl.commission.login;

import com.commission.cl.commission.connection.ConexionDB;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SistemaLogin {
    public boolean registrarUsuario(String username, String plainPass) throws SQLException {
        if (username == null || username.trim().isEmpty() || plainPass == null || plainPass.trim().isEmpty()) {
            return false;
        }
        String hash = BCrypt.hashpw(plainPass, BCrypt.gensalt(12));
        String sql = "INSERT INTO usuario (username, hash_pass) VALUES (?,?) RETURNING id_usuario";
        try (Connection cnx = ConexionDB.getConnection()) {
            cnx.setAutoCommit(false);
            try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, hash);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int nuevoIdUsuario = rs.getInt("id_usuario");
                        ConfiguracionInicial.generarPorDefecto(cnx, nuevoIdUsuario);
                        cnx.commit();
                        return true;
                    }
                } catch (SQLException e) {
                    cnx.rollback();
                    throw e;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return false;

    }


    public boolean autenticar(String username, String plainPass) {
        String sql = "SELECT id_usuario, hash_pass FROM usuario WHERE username = ?";
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String hashGuardado = rs.getString("hash_pass");

                    if (BCrypt.checkpw(plainPass, hashGuardado)){
                        SesionUsuario.iniciarSesion(rs.getInt("id_usuario"),username);
                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}


