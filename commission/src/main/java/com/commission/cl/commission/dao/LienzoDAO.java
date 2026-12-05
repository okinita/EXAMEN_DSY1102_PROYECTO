package com.commission.cl.commission.dao;

import com.commission.cl.commission.connection.ConexionDB;
import com.commission.cl.commission.login.SesionUsuario;
import com.commission.cl.commission.model.detalle.FormatoLienzo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LienzoDAO implements DAOInterface<FormatoLienzo, Integer>{

    @Override
    public List<FormatoLienzo> obtenerTodos() throws SQLException {
        List<FormatoLienzo> lienzos = new ArrayList<>();
        String sql = "SELECT * FROM public.formato_lienzo WHERE id_usuario = ? ORDER BY id_formato_lienzo";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,SesionUsuario.getIdUsuarioActual());
            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    int idLienzo = rs.getInt("id_formato_lienzo");
                    String descLienzo = rs.getString("desc_formato_lienzo");
                    FormatoLienzo lienzo = new FormatoLienzo(idLienzo,descLienzo);
                    lienzos.add(lienzo);
                }
        }

        }
        return lienzos;
    }

    @Override
    public void guardar(FormatoLienzo lienzo) throws SQLException {
        String sql = "INSERT INTO public.formato_lienzo(desc_formato_lienzo,id_usuario) VALUES(?,?)";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){

            ps.setString(1, lienzo.getDescLienzo());
            ps.setInt(2, SesionUsuario.getIdUsuarioActual());
            ps.executeUpdate();
        }

    }

    @Override
    public void actualizar(FormatoLienzo lienzo) throws SQLException {
        String sql = "UPDATE public.formato_lienzo SET desc_formato_lienzo = ? WHERE id_formato_lienzo = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){

            ps.setString(1, lienzo.getDescLienzo());
            ps.setInt(2,lienzo.getIdLienzo());
            ps.executeUpdate();
        }

    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "DELETE FROM public.formato_lienzo WHERE id_formato_lienzo = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){

            ps.setInt(1, id);
            ps.executeUpdate();
        }

    }

    @Override
    public Optional<FormatoLienzo> buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT * FROM public.formato_lienzo WHERE id_formato_lienzo = ? ORDER BY id_formato_lienzo";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,id);
            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    int idLienzo = rs.getInt("id_formato_lienzo");
                    String descLienzo = rs.getString("desc_formato_lienzo");
                    FormatoLienzo lienzo = new FormatoLienzo(idLienzo,descLienzo);
                    return Optional.of(lienzo);
                }
            }

        }
        return Optional.empty();
    }
}
