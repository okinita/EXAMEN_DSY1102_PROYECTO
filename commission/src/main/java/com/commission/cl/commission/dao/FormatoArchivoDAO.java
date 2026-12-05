package com.commission.cl.commission.dao;


import com.commission.cl.commission.connection.ConexionDB;
import com.commission.cl.commission.login.SesionUsuario;
import com.commission.cl.commission.model.detalle.FormatoArchivo;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FormatoArchivoDAO implements DAOInterface<FormatoArchivo, Integer>{

    @Override
    public List<FormatoArchivo> obtenerTodos() throws SQLException {
        List<FormatoArchivo> archivos = new ArrayList<>();
        String sql = "SELECT * FROM public.formato_archivo WHERE id_usuario = ? ORDER BY id_formato_archivo";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1, SesionUsuario.getIdUsuarioActual());
            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    int idArchivo = rs.getInt("id_formato_archivo");
                    String descArchivo = rs.getString("desc_formato_archivo");
                    FormatoArchivo archivo = new FormatoArchivo(idArchivo,descArchivo);
                    archivos.add(archivo);
                }
        }

        }
        return archivos;
    }

    @Override
    public void guardar(FormatoArchivo archivo) throws SQLException {
        String sql = "INSERT INTO public.formato_archivo(desc_formato_archivo,id_usuario) VALUES(?,?)";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){

            ps.setString(1, archivo.getDescFormatoArchivo());
            ps.setInt(2,SesionUsuario.getIdUsuarioActual());
            ps.executeUpdate();
        }

    }

    @Override
    public void actualizar(FormatoArchivo archivo) throws SQLException {
        String sql = "UPDATE public.formato_archivo SET desc_formato_archivo = ? WHERE id_formato_archivo = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){

            ps.setString(1, archivo.getDescFormatoArchivo());
            ps.setInt(2,archivo.getIdFormatoArchivo());
            ps.executeUpdate();
        }

    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "DELETE FROM public.formato_archivo WHERE id_formato_archivo = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){

            ps.setInt(1, id);
            ps.executeUpdate();
        }

    }

    @Override
    public Optional<FormatoArchivo> buscarPorId(Integer id) throws SQLException {
        String sql = "SELECT * FROM public.formato_archivo WHERE id_formato_archivo = ? ORDER BY id_formato_archivo";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,id);
            try(ResultSet rs = ps.executeQuery()){
                if (rs.next()){
                    int idArchivo = rs.getInt("id_formato_archivo");
                    String descArchivo = rs.getString("desc_formato_archivo");
                    FormatoArchivo archivo = new FormatoArchivo(idArchivo,descArchivo);
                    return Optional.of(archivo);
                }
            }

        }
        return Optional.empty();
    }
}

