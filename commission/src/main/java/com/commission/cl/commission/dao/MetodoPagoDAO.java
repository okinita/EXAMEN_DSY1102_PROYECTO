package com.commission.cl.commission.dao;


import com.commission.cl.commission.connection.ConexionDB;
import com.commission.cl.commission.login.SesionUsuario;
import com.commission.cl.commission.model.pago.MetodoPago;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MetodoPagoDAO implements DAOInterface<MetodoPago, Integer>{

    @Override
    public List<MetodoPago> obtenerTodos() throws SQLException {
        List<MetodoPago> archivos = new ArrayList<>();
        String sql = "SELECT * FROM public.metodo_pago WHERE id_usuario = ? ORDER BY id_metodo_pago";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,SesionUsuario.getIdUsuarioActual());
            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    int idMetodo = rs.getInt("id_metodo_pago");
                    String descMetodo = rs.getString("desc_metodo_pago");
                    MetodoPago metodo = new MetodoPago(idMetodo,descMetodo);
                    archivos.add(metodo);
                }
        }

        }
        return archivos;
    }

    @Override
    public void guardar(MetodoPago pago) throws SQLException {
        String sql = "INSERT INTO public.metodo_pago(desc_metodo_pago,id_usuario) VALUES(?,?)";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){

            ps.setString(1, pago.getDescMetodoPago());
            ps.setInt(2, SesionUsuario.getIdUsuarioActual());
            ps.executeUpdate();
        }

    }

    @Override
    public void actualizar(MetodoPago pago) throws SQLException {
        String sql = "UPDATE public.metodo_pago SET desc_metodo_pago = ? WHERE id_metodo_pago = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){

            ps.setString(1, pago.getDescMetodoPago());
            ps.setInt(2,pago.getIdMetodoPago());
            ps.executeUpdate();
        }

    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "DELETE FROM public.metodo_pago WHERE id_metodo_pago = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){

            ps.setInt(1, id);
            ps.executeUpdate();
        }

    }

    @Override
    public Optional<MetodoPago> buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT * FROM public.metodo_pago WHERE id_metodo_pago = ? ORDER BY id_metodo_pago";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,id);
            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    int idMetodo= rs.getInt("id_metodo_pago");
                    String descMetodo = rs.getString("desc_metodo_pago");
                    MetodoPago metodo = new MetodoPago(idMetodo,descMetodo);
                    return Optional.of(metodo);
                }
            }

        }
        return Optional.empty();
    }
}

