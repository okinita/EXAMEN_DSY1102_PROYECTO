package com.commission.cl.commission.dao;

import com.commission.cl.commission.connection.ConexionDB;
import com.commission.cl.commission.login.SesionUsuario;
import com.commission.cl.commission.model.detalle.CategoriaClasificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CatalogoDAO implements DAOInterface<CategoriaClasificacion, Integer>{
    @Override
    public void guardar(CategoriaClasificacion categoria) throws SQLException {
        String sql = "INSERT INTO public.categoria_clasificacion(nombre_categoria,es_sistema,id_usuario) VALUES(?,?,?)";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql))
        {
            ps.setString(1,categoria.getNombreCategoria());
            ps.setBoolean(2,categoria.isEsSistema());
            ps.setInt(3, SesionUsuario.getIdUsuarioActual());
            ps.executeUpdate();

        }

    }

    @Override
    public void actualizar(CategoriaClasificacion categoria) throws SQLException {
        String sql = "UPDATE public.categoria_clasificacion SET nombre_categoria = ?, es_sistema = ? WHERE id_categoria = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql))
        {
            ps.setString(1,categoria.getNombreCategoria());
            ps.setBoolean(2,categoria.isEsSistema());
            ps.setInt(3,categoria.getIdCategoria());
            ps.executeUpdate();

        }

    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "DELETE FROM public.categoria_clasificacion WHERE id_categoria = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,id);
            ps.executeUpdate();

        }

    }

    @Override
    public Optional<CategoriaClasificacion> buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT * FROM public.categoria_clasificacion WHERE id_categoria = ?";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql);
        ){
            ps.setInt(1,id);
            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    int idCat = rs.getInt("id_categoria");
                    String nombreCat = rs.getString("nombre_categoria");
                    boolean esSistema = rs.getBoolean("es_sistema");
                    CategoriaClasificacion cat = new CategoriaClasificacion(idCat,nombreCat,esSistema);
                    return Optional.of(cat);

                }
            }

        }
        return  Optional.empty();
    }

    @Override
    public List obtenerTodos() throws SQLException {
        List<CategoriaClasificacion> categorias = new ArrayList<>();
        String sql = "SELECT * FROM public.categoria_clasificacion WHERE id_usuario = ? ORDER BY id_categoria";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1, SesionUsuario.getIdUsuarioActual());
            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    int idCat = rs.getInt("id_categoria");
                    String nombreCat = rs.getString("nombre_categoria");
                    boolean esSistema = rs.getBoolean("es_sistema");
                    CategoriaClasificacion cat = new CategoriaClasificacion(idCat,nombreCat,esSistema);
                    categorias.add(cat);
                }
        }

        }
        return categorias;
    }
}
