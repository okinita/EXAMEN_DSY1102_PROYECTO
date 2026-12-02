package com.commission.cl.commission.DAO;


import com.commission.cl.commission.connection.ConexionDB;
import com.commission.cl.commission.login.SesionUsuario;
import com.commission.cl.commission.model.detalle.CategoriaClasificacion;
import com.commission.cl.commission.model.detalle.OpcionClasificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OpcionClasificacionDAO implements DAOInterface<OpcionClasificacion, Integer>{
    @Override
    public void guardar(OpcionClasificacion opcion) throws SQLException {
        String sql = "INSERT INTO public.opcion_clasificacion(desc_opcion,precio_fijo,multiplicador,id_categoria) VALUES(?,?,?,?)";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql))
        {
            ps.setString(1,opcion.getDescOpcion());
            ps.setDouble(2,opcion.getPrecioFijo());
            ps.setDouble(3,opcion.getMultiplicador());
            ps.setInt(4,opcion.getCategoria().getIdCategoria());
            ps.executeUpdate();

        }

    }

    @Override
    public void actualizar(OpcionClasificacion opcion) throws SQLException {
        String sql = "UPDATE public.opcion_clasificacion SET desc_opcion = ?, precio_fijo = ?, multiplicador = ? WHERE id_opcion = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql))
        {
            ps.setString(1,opcion.getDescOpcion());
            ps.setDouble(2,opcion.getPrecioFijo());
            ps.setDouble(3,opcion.getMultiplicador());
            ps.setInt(4,opcion.getIdOpcion());
            ps.executeUpdate();

        }

    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "DELETE FROM public.opcion_clasificacion WHERE id_opcion = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,id);
            ps.executeUpdate();

        }

    }

    @Override
    public Optional<OpcionClasificacion> buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT * FROM public.opcion_clasificacion o JOIN public.categoria_clasificacion c ON o.id_categoria = c.id_categoria WHERE id_opcion = ?";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,id);
            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    CategoriaClasificacion cat = new CategoriaClasificacion(rs.getInt("id_categoria"),rs.getString("nombre_categoria"),rs.getBoolean("es_sistema"));

                    int idOpcion = rs.getInt("id_opcion");
                    String descOpcion = rs.getString("desc_opcion");
                    double precioFijo = rs.getDouble("precio_fijo");
                    double multiplicador = rs.getDouble("multiplicador");
                    OpcionClasificacion op = new OpcionClasificacion(idOpcion,descOpcion,precioFijo,multiplicador,cat);
                    return Optional.of(op);


                }
            }
        }
        return Optional.empty();

    }


    public List<OpcionClasificacion> obtenerPorCategoria(CategoriaClasificacion categoria) throws SQLException {
        List<OpcionClasificacion> opciones = new ArrayList<>();
        String sql = "SELECT * FROM public.opcion_clasificacion o JOIN public.categoria_clasificacion c ON o.id_categoria = c.id_categoria WHERE o.id_categoria = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql);
        ){
            ps.setInt(1,categoria.getIdCategoria());
            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    int idOpcion = rs.getInt("id_opcion");
                    String descOpcion = rs.getString("desc_opcion");
                    double precioFijo = rs.getDouble("precio_fijo");
                    double multiplicador = rs.getDouble("multiplicador");
                    OpcionClasificacion op = new OpcionClasificacion(idOpcion,descOpcion,precioFijo,multiplicador,categoria);
                    opciones.add(op);


                }
            }

        }
        return  opciones;
    }

    @Override
    public List<OpcionClasificacion> obtenerTodos() throws SQLException {
        List<OpcionClasificacion> opciones = new ArrayList<>();
        String sql = "SELECT * FROM public.opcion_clasificacion o JOIN public.categoria_clasificacion c ON o.id_categoria = c.id_categoria WHERE c.id_usuario = ? ORDER BY id_opcion";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1, SesionUsuario.getIdUsuarioActual());
            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    CategoriaClasificacion cat = new CategoriaClasificacion(rs.getInt("id_categoria"),rs.getString("nombre_categoria"),rs.getBoolean("es_sistema"));

                    int idOpcion = rs.getInt("id_opcion");
                    String descOpcion = rs.getString("desc_opcion");
                    double precioFijo = rs.getDouble("precio_fijo");
                    double multiplicador = rs.getDouble("multiplicador");
                    OpcionClasificacion op = new OpcionClasificacion(idOpcion,descOpcion,precioFijo,multiplicador,cat);
                    opciones.add(op);
                }
        }

        }
        return opciones;
    }
}

