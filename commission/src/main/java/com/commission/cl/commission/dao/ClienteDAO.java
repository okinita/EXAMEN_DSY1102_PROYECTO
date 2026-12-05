package com.commission.cl.commission.dao;

import com.commission.cl.commission.connection.ConexionDB;
import com.commission.cl.commission.login.SesionUsuario;
import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.cliente.ClienteRedSocial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAO implements DAOInterface<Cliente, String>{

    @Override

    // SELECT QUE DEPENDE DE LA SESION INICIADA + OBTIENE LAS REDES DE MANERA SEPARADA PARA PODER HACER UNA EJECUCION MAS RAPIDA
    public List<Cliente> obtenerTodos() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        int idUsuario = SesionUsuario.getIdUsuarioActual();

        java.util.Map<String, List<ClienteRedSocial>> redesPorCliente = new java.util.HashMap<>();

        String sqlRedes = "SELECT crs.*,rs.desc_red_social FROM public.cliente_red_social crs " +
                "JOIN public.red_social rs ON crs.id_red_social = rs.id_red_social " +
                "JOIN public.cliente c ON crs.id_cliente = c.id_cliente " +
                "WHERE c.id_usuario = ?";

        String sqlCliente = "SELECT c.*, COUNT(com.id_comision) AS total_comisiones " +
                "FROM public.cliente c " +
                "LEFT JOIN public.comision com ON c.id_cliente = com.id_cliente " +
                "WHERE c.id_usuario = ? " +
                "GROUP BY c.id_cliente " +
                "ORDER BY c.nombre_cliente";

        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement psRedes = cnx.prepareStatement(sqlRedes)){
            psRedes.setInt(1,idUsuario);
            try(ResultSet rsRedes = psRedes.executeQuery()){
                while(rsRedes.next()){
                    String idCli = rsRedes.getString("id_cliente");
                    int idRedSocial = rsRedes.getInt("id_red_social");
                    String descRedSocial = rsRedes.getString("desc_red_social");
                    String userRed = rsRedes.getString("usuario_red_social");
                    ClienteRedSocial red = new ClienteRedSocial(idRedSocial,descRedSocial,userRed);
                    redesPorCliente.computeIfAbsent(idCli, k -> new ArrayList<>()).add(red);
                }
            }
        }

        try (Connection cnx = ConexionDB.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sqlCliente)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String idCliente = rs.getString("id_cliente");
                    String nombreCliente = rs.getString("nombre_cliente");
                    String mail = rs.getString("mail");
                    boolean vip = rs.getBoolean("es_vip");

                    Cliente cliente = new Cliente(idCliente, nombreCliente, mail, vip);
                    cliente.setCantidadComisiones(rs.getInt("total_comisiones"));
                    cliente.setRedes(redesPorCliente.getOrDefault(idCliente,new ArrayList<>()));
                    clientes.add(cliente);
                }
            }
        }
        return clientes;
    }


    @Override
    public void guardar(Cliente cliente) throws SQLException {
        String sqlCliente = "INSERT INTO public.cliente(nombre_cliente,es_vip,mail, id_usuario) VALUES (?,?,?,?) RETURNING id_cliente"; // PERMITE USAR EL RESULT SET PA AGARRAR RRSS
        String sqlRedes = "INSERT INTO public.cliente_red_social(id_cliente,id_red_social,usuario_red_social) VALUES (?,?,?)";

        try(Connection cnx = ConexionDB.getConnection())
        {
            cnx.setAutoCommit(false); // Commit -> Forma segura para tratar con doble Insert por si falla uno u otro

            try(PreparedStatement ps = cnx.prepareStatement(sqlCliente)){
                ps.setString(1,cliente.getNombreCliente());
                ps.setBoolean(2, cliente.isEsVip());
                String mail = (cliente.getMail() == null || cliente.getMail().isEmpty()) ? "No entregado": cliente.getMail().trim();
                ps.setString(3,mail);
                ps.setInt(4, SesionUsuario.getIdUsuarioActual());
                try(ResultSet rs = ps.executeQuery()){
                    if(rs.next()){
                        cliente.setIdCliente(rs.getString("id_cliente"));
                    }
                }

            }

            if(cliente.getRedes() != null && !cliente.getRedes().isEmpty()){
                try(PreparedStatement ps = cnx.prepareStatement(sqlRedes)){
                    for (ClienteRedSocial red : cliente.getRedes()) {
                        ps.setString(1,cliente.getIdCliente());
                        ps.setInt(2,red.getIdRedSocial());
                        ps.setString(3,red.getUsernameRedSocial());
                        ps.addBatch();
                        
                    }
                    ps.executeBatch();
                }
            }
            cnx.commit();
            cnx.setAutoCommit(true);
        }
        catch (SQLException e){
            throw e;
        }

    }

    @Override
    public void actualizar(Cliente cliente) throws SQLException {
        String sqlUpdate = "UPDATE public.cliente SET nombre_cliente = ?, es_vip = ?, mail = ? WHERE id_cliente = ?";
        String sqlDelete = "DELETE FROM public.cliente_red_social WHERE id_cliente = ?";
        String sqlInsert = "INSERT INTO public.cliente_red_social(id_cliente,id_red_social,usuario_red_social) VALUES (?,?,?)";

        try(Connection cnx = ConexionDB.getConnection())
        {
            cnx.setAutoCommit(false); // Commit -> Forma segura para tratar con doble Insert por si falla uno u otro

            try(PreparedStatement ps = cnx.prepareStatement(sqlUpdate)){ //UPDATEAR CLIENTE
                ps.setString(1,cliente.getNombreCliente());
                ps.setBoolean(2, cliente.isEsVip());
                String mail = (cliente.getMail() == null || cliente.getMail().isEmpty()) ? "No entregado": cliente.getMail().trim();
                ps.setString(3,mail);
                ps.setString(4, cliente.getIdCliente());
                ps.executeUpdate();

                try(PreparedStatement psDel = cnx.prepareStatement(sqlDelete)) { // BORRAS REDES LUEGO DE CAMBIAR AL CLIENTE
                    psDel.setString(1, cliente.getIdCliente());
                    psDel.executeUpdate();
                }


            }

            if(cliente.getRedes() != null && !cliente.getRedes().isEmpty()){ //INSERTAR LAS NUEVAS REDES DEL CLIENTE
                try(PreparedStatement ps = cnx.prepareStatement(sqlInsert)){
                    for (ClienteRedSocial red : cliente.getRedes()) {
                        ps.setString(1,cliente.getIdCliente());
                        ps.setInt(2,red.getIdRedSocial());
                        ps.setString(3,red.getUsernameRedSocial());
                        ps.addBatch();

                    }
                    ps.executeBatch();
                }
            }
            cnx.commit();
            cnx.setAutoCommit(true);
        }
        catch (SQLException e){
            throw e;
        }

    }



    @Override
    public void eliminar(String id) throws SQLException {
        String sql = "DELETE FROM public.cliente WHERE id_cliente = ?";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,id);
            ps.executeUpdate();
        }


    }

    @Override
    public Optional<Cliente> buscarPorId(String id) throws SQLException {
        String sqlCliente = "SELECT * FROM public.cliente WHERE id_cliente = ?";
        String sqlRedes = "SELECT * FROM public.red_social rs JOIN public.cliente_red_social crs ON rs.id_red_social = crs.id_red_social WHERE crs.id_cliente = ?";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sqlCliente)){
            ps.setString(1,id);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    String idCliente = rs.getString("id_cliente");
                    String nombreCliente = rs.getString("nombre_cliente");
                    Boolean vip = rs.getBoolean("es_vip");
                    String mail = rs.getString("mail");
                    Cliente cliente = new Cliente(idCliente,nombreCliente,mail,vip);

                    List<ClienteRedSocial> redes = new ArrayList<>();
                    try(PreparedStatement psRed = cnx.prepareStatement(sqlRedes)){
                        psRed.setString(1,id);
                        try(ResultSet rsRed = psRed.executeQuery()){
                            while(rsRed.next()){
                                redes.add(new ClienteRedSocial(rs.getInt("id_red_social"),
                                        rs.getString("desc_red_social"),
                                        rs.getString("usuario_red_social")));
                            }
                        }
                    }
                    cliente.setRedes(redes);
                    return Optional.of(cliente);


                }
            }
        }
        return Optional.empty();
    }

    public List<ClienteRedSocial> obtenerCatalogoRedes() throws SQLException{
        List<ClienteRedSocial> catalogo = new ArrayList<>();
        String sql = "SELECT * FROM public.red_social ORDER BY id_red_social";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                catalogo.add(new ClienteRedSocial(
                        rs.getInt("id_red_social"),
                        rs.getString("desc_red_social"),""));
            }
        }
        return catalogo;
    }
}
