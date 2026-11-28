package com.commission.cl.commission.connection;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SistemaLogin {
    public boolean registrarUsuario(String username, String plainPass) {
        if (username == null || username.trim().isEmpty() || plainPass == null || plainPass.trim().isEmpty()){
            return  false;
        }
        String hash = BCrypt.hashpw(plainPass, BCrypt.gensalt(12));
        String sql = "INSERT INTO usuario (username, hash_pass) VALUES (?,?)";
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean autenticar(String username, String plainPass) {
        String sql = "SELECT hash_pass FROM usuario WHERE username = ?";
        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String hashGuardado = rs.getString("hash_pass");
                    return BCrypt.checkpw(plainPass, hashGuardado);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}


