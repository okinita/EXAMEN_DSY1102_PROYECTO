package com.commission.cl.commission.dao;

import com.commission.cl.commission.connection.ConexionDB;
import com.commission.cl.commission.login.SesionUsuario;
import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.comision.Animacion;
import com.commission.cl.commission.model.comision.Comision;
import com.commission.cl.commission.model.comision.Ilustracion;
import com.commission.cl.commission.model.detalle.*;
import com.commission.cl.commission.model.enums.EstadoComision;
import com.commission.cl.commission.model.pago.AbonoComm;
import com.commission.cl.commission.model.pago.MetodoPago;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

public class ComisionDAO implements DAOInterface<Comision, String>{

    // CARGA TODO EN MENOS VIAJES HACIENDO PS PARA CADA SENTENCIA SELECT =  LA TABLA CARGA MAS RAPIDO
    @Override
    public List<Comision> obtenerTodos() throws SQLException {

        List<Comision> comisiones = new ArrayList<>();
        int idUsuario = SesionUsuario.getIdUsuarioActual();

        java.util.Map<String, List<AbonoComm>> mapaAbonos = new java.util.HashMap<>();
        java.util.Map<String, List<OpcionClasificacion>> mapaClasif = new java.util.HashMap<>();
        java.util.Map<String, List<FormatoArchivo>> mapaFormatos = new java.util.HashMap<>();
        java.util.Map<String, List<AltComision>> mapaAlts = new java.util.HashMap<>();
        java.util.Map<String, List<ReferenciaComm>> mapaRefs = new java.util.HashMap<>();

        String sql = "SELECT c.*, cli.nombre_cliente, cli.es_vip, cli.mail, " +
                "fl.desc_formato_lienzo, " +
                "ilu.resolucion_dpi, " +
                "ani.duracion_animacion, ani.fps, ani.es_loop, ani.es_clean_up " +
                "FROM public.comision c " +
                "JOIN public.cliente cli ON c.id_cliente = cli.id_cliente " +
                "JOIN public.formato_lienzo fl ON c.id_formato_lienzo = fl.id_formato_lienzo " +
                "LEFT JOIN public.ilustracion ilu ON c.id_comision = ilu.id_comision " +
                "LEFT JOIN public.animacion ani ON c.id_comision = ani.id_comision " +
                "WHERE c.id_usuario = ? " +
                "ORDER BY c.id_comision DESC";

        String sqlAbonos = "SELECT a.*, m.desc_metodo_pago FROM public.abono_comision a JOIN " +
                "public.metodo_pago m ON a.id_metodo_pago = m.id_metodo_pago " +
                "JOIN public.comision c ON a.id_comision = c.id_comision " +
                "WHERE c.id_usuario= ?";

        String sqlRef = "SELECT r.* FROM public.referencia_comision r JOIN public.comision c " +
                "ON r.id_comision = c.id_comision WHERE id_usuario = ?";

        String sqlAlts = "SELECT alt.* FROM public.alt_comision alt JOIN " +
                "public.comision c ON  alt.id_comision = c.id_comision WHERE c.id_usuario = ?";

        String sqlFormatos = "SELECT cf.id_comision, f.* FROM public.comision_formato cf " +
                "JOIN public.formato_archivo f ON cf.id_formato_archivo = f.id_formato_archivo " +
                "JOIN public.comision c ON cf.id_comision = c.id_comision WHERE c.id_usuario = ?";

        String sqlClasif = "SELECT cc.id_comision,o.*, cat.nombre_categoria,cat.es_sistema FROM public.comision_clasificacion cc " +
                "JOIN public.opcion_clasificacion o ON cc.id_opcion = o.id_opcion " +
                "JOIN public.categoria_clasificacion cat ON o.id_categoria = cat.id_categoria " +
                "JOIN public.comision c ON cc.id_comision = c.id_comision WHERE c.id_usuario = ?";

        try (Connection cnx = ConexionDB.getConnection()){
            try(PreparedStatement ps = cnx.prepareStatement(sqlAbonos)){
                ps.setInt(1,idUsuario);
                try(ResultSet rs = ps.executeQuery()){
                    while(rs.next()){
                        MetodoPago mp = new MetodoPago(rs.getInt("id_metodo_pago"),rs.getString("desc_metodo_pago"));
                        AbonoComm abono = new AbonoComm(rs.getInt("id_abono"),mp,rs.getDouble("monto"),rs.getDate("fec_abono").toLocalDate());
                        mapaAbonos.computeIfAbsent(rs.getString("id_comision"),k->new ArrayList<>()).add(abono);
                    }
                }
            }
            try(PreparedStatement ps = cnx.prepareStatement(sqlClasif)){
                ps.setInt(1,idUsuario);
                try(ResultSet rs = ps.executeQuery()){
                    while (rs.next()){
                        CategoriaClasificacion cat = new CategoriaClasificacion(rs.getString("nombre_categoria"),rs.getBoolean("es_sistema"));
                        OpcionClasificacion op = new OpcionClasificacion(rs.getInt("id_opcion"),
                                rs.getString("desc_opcion"),
                                rs.getDouble("precio_fijo"),
                                rs.getDouble("multiplicador"),cat);

                        mapaClasif.computeIfAbsent(rs.getString("id_comision"), k-> new ArrayList<>()).add(op);
                    }
                }
            }

            try(PreparedStatement ps = cnx.prepareStatement(sqlFormatos)){
                ps.setInt(1,idUsuario);
                try(ResultSet rs = ps.executeQuery()){
                    while (rs.next()){
                        FormatoArchivo fa = new FormatoArchivo(rs.getInt("id_formato_archivo"),rs.getString("desc_formato_archivo"));
                        mapaFormatos.computeIfAbsent(rs.getString("id_comision"),k-> new ArrayList<>()).add(fa);
                    }
                }
            }
            try(PreparedStatement ps = cnx.prepareStatement(sqlAlts)){
                ps.setInt(1,idUsuario);
                try(ResultSet rs = ps.executeQuery()){
                    while (rs.next()){
                        AltComision alt = new AltComision(rs.getInt("id_alt"),rs.getString("desc_alt"),rs.getDouble("precio_alt"),rs.getBoolean("esta_terminado"));
                        mapaAlts.computeIfAbsent(rs.getString("id_comision"),k-> new ArrayList<>()).add(alt);
                    }
                }
            }
            try(PreparedStatement ps = cnx.prepareStatement(sqlRef)){
                ps.setInt(1,idUsuario);
                try(ResultSet rs = ps.executeQuery()){
                    while (rs.next()){
                        ReferenciaComm ref = new ReferenciaComm(rs.getInt("id_referencia"),rs.getString("url_referencia"),rs.getString("desc_referencia"));
                        mapaRefs.computeIfAbsent(rs.getString("id_comision"),k-> new ArrayList<>()).add(ref);
                    }
                }
            }
            try(PreparedStatement ps = cnx.prepareStatement(sql)){
                ps.setInt(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Comision comision = mapearComision(rs);
                        String idCom = comision.getIdComision();
                        comision.setAbonos(mapaAbonos.getOrDefault(idCom,new ArrayList<>()));
                        comision.setClasificaciones(mapaClasif.getOrDefault(idCom,new ArrayList<>()));
                        comision.setFormatoArchivos(mapaFormatos.getOrDefault(idCom,new ArrayList<>()));
                        comision.setAlts(mapaAlts.getOrDefault(idCom,new ArrayList<>()));
                        comision.setReferencias(mapaRefs.getOrDefault(idCom,new ArrayList<>()));
                        comisiones.add(comision);

                    }
                }
            }


        }

        return comisiones;
    }

    @Override
    public void guardar(Comision comision) throws SQLException {
        String sqlComision = "INSERT INTO public.comision (titulo_comision, desc_comision, cant_personaje, " +
                "fec_inic_comision, fec_entrega_estimada, fec_entrega_final, precio_historico, " +
                "id_usuario, id_cliente, id_formato_lienzo, id_estado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_comision";

        try(Connection cnx = ConexionDB.getConnection()){
            cnx.setAutoCommit(false);
            try(PreparedStatement ps = cnx.prepareStatement(sqlComision)){
                ps.setString(1,comision.getTituloComision());
                ps.setString(2,comision.getDescComision());
                ps.setInt(3,comision.getCantPersonajes());
                ps.setDate(4,Date.valueOf(comision.getFechaInicio()));
                ps.setDate(5, comision.getFechaEntregaEstimada() != null ? Date.valueOf(comision.getFechaEntregaEstimada()) : null);
                ps.setDate(6, comision.getFechaEntregaFinal() != null ? Date.valueOf(comision.getFechaEntregaFinal()) : null);
                ps.setDouble(7,comision.getPrecioHistorico());
                ps.setInt(8,comision.getIdUsuario());
                ps.setString(9,comision.getCliente().getIdCliente());
                ps.setInt(10,comision.getFormatoLienzo().getIdLienzo());
                ps.setInt(11,comision.getEstado().getIdEstado());

                try(ResultSet rs = ps.executeQuery()){
                    if(rs.next()){
                        comision.setIdComision(rs.getString("id_comision"));
                    }
                }
            }
            guardarSubtipo(cnx, comision);
            guardarDetalles(cnx,comision);
            cnx.commit();
            cnx.setAutoCommit(true);
        }
    }

    @Override
    public void actualizar(Comision comision) throws SQLException {
        String sqlUpdate = "UPDATE public.comision SET titulo_comision = ?, desc_comision = ?, cant_personaje = ?, " +
                "fec_inic_comision = ?, fec_entrega_estimada = ?, fec_entrega_final = ?, precio_historico = ?, " +
                "id_cliente = ?, id_formato_lienzo = ?, id_estado = ? WHERE id_comision = ?";

        try(Connection cnx = ConexionDB.getConnection()){
            cnx.setAutoCommit(false);
            try(PreparedStatement ps = cnx.prepareStatement(sqlUpdate)){
                ps.setString(1,comision.getTituloComision());
                ps.setString(2,comision.getDescComision());
                ps.setInt(3,comision.getCantPersonajes());
                ps.setDate(4,Date.valueOf(comision.getFechaInicio()));
                ps.setDate(5, comision.getFechaEntregaEstimada() != null ? Date.valueOf(comision.getFechaEntregaEstimada()) : null);
                ps.setDate(6, comision.getFechaEntregaFinal() != null ? Date.valueOf(comision.getFechaEntregaFinal()) : null);
                ps.setDouble(7,comision.getPrecioHistorico());
                ps.setString(8,comision.getCliente().getIdCliente());
                ps.setInt(9,comision.getFormatoLienzo().getIdLienzo());
                ps.setInt(10,comision.getEstado().getIdEstado());
                ps.setString(11,comision.getIdComision());
                ps.executeUpdate();
            }
            limpiarDetallesYSubtipos(cnx,comision.getIdComision());
            guardarSubtipo(cnx, comision);
            guardarDetalles(cnx,comision);
            cnx.commit();
            cnx.setAutoCommit(true);
        }

    }

    @Override
    public void eliminar(String id) throws SQLException {
        String sql= "DELETE FROM public.comision WHERE id_comision = ?";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,id);
            ps.executeUpdate();
        }

    }

    @Override
    public Optional<Comision> buscarPorId(String id) throws SQLException {
        String sql = "SELECT c.*, cli.nombre_cliente, cli.es_vip, cli.mail, " +
                "fl.desc_formato_lienzo, " +
                "ilu.resolucion_dpi, " +
                "ani.duracion_animacion, ani.fps, ani.es_loop, ani.es_clean_up " +
                "FROM public.comision c " +
                "JOIN public.cliente cli ON c.id_cliente = cli.id_cliente " +
                "JOIN public.formato_lienzo fl ON c.id_formato_lienzo = fl.id_formato_lienzo " +
                "LEFT JOIN public.ilustracion ilu ON c.id_comision = ilu.id_comision " +
                "LEFT JOIN public.animacion ani ON c.id_comision = ani.id_comision " +
                "WHERE c.id_comision = ?";

        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,id);
            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    Comision comision = mapearComision(rs);
                    comision.setAbonos(cargarAbonos(cnx,id));
                    comision.setClasificaciones(cargarClasificaciones(cnx,id));
                    comision.setFormatoArchivos(cargarFormatoArchivo(cnx,id));
                    comision.setAlts(cargarAlts(cnx,id));
                    comision.setReferencias(cargarReferencias(cnx,id));
                    return Optional.of(comision);
                }
            }
        }
        return Optional.empty();
    }

    //Metodo para cambiar rapido de estado desde COMBO BOX del TABLE VIEW

    public void actualizarEstado(String idComision,EstadoComision nuevoEstado) throws SQLException{
        String sql = "UPDATE public.comision SET id_estado = ?, fec_entrega_final = ? WHERE id_comision = ?";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,nuevoEstado.getIdEstado());
            ps.setDate(2,nuevoEstado == EstadoComision.TERMINADO ? Date.valueOf(LocalDate.now()) : null);
            ps.setString(3,idComision);
            ps.executeUpdate();

        }
    }

    //Metodo AGREGAR ABONO INDIVIDUAL en Modal

    public void registrarAbono(String idComision,AbonoComm abono) throws SQLException{
        String sql = "INSERT INTO public.abono_comision(id_comision,id_metodo_pago,monto,fec_abono) VALUES(?,?,?,?)";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,idComision);
            ps.setInt(2,abono.getMetodoPago().getIdMetodoPago());
            ps.setDouble(3,abono.getMonto());
            ps.setDate(4,Date.valueOf(abono.getFechaAbono()));
            ps.executeUpdate();
        }
    }

    //Metodo auxiliar constructor de comisiones
    private Comision mapearComision(ResultSet rs) throws SQLException {
        String idCom = rs.getString("id_comision");
        String titulo = rs.getString("titulo_comision");
        String desc = rs.getString("desc_comision");
        int cantPers = rs.getInt("cant_personaje");

        Date sqlIni = rs.getDate("fec_inic_comision");
        Date sqlEst = rs.getDate("fec_entrega_estimada");
        Date sqlFin = rs.getDate("fec_entrega_final");

        LocalDate fecIni = sqlIni != null ? sqlIni.toLocalDate() : null;
        LocalDate fecEst = sqlEst != null ? sqlEst.toLocalDate() : null;
        LocalDate fecTer = sqlFin != null ? sqlFin.toLocalDate() : null;

        double precio = rs.getDouble("precio_historico");
        int idUsuario = rs.getInt("id_usuario");
        EstadoComision estado = EstadoComision.fromId(rs.getInt("id_estado"));
        Cliente cliente = new Cliente(rs.getString("id_cliente"),
                rs.getString("nombre_cliente"),
                rs.getString("mail"),
                rs.getBoolean("es_vip"));
        FormatoLienzo lienzo = new FormatoLienzo(rs.getInt("id_formato_lienzo"),
                rs.getString("desc_formato_lienzo"));
        int dpi = rs.getInt("resolucion_dpi");
        if(!rs.wasNull()){
            return new Ilustracion(idCom,titulo,desc,cantPers,fecIni,fecEst,fecTer,precio,cliente,lienzo,idUsuario,estado,dpi);
        }
        else{
            int duracion = rs.getInt("duracion_animacion");
            double fps = rs.getDouble("fps");
            boolean loop = rs.getBoolean("es_loop");
            boolean cleanUp = rs.getBoolean("es_clean_up");
            return new Animacion(idCom,titulo,desc,cantPers,fecIni,fecEst,fecTer,precio,cliente,lienzo,idUsuario,estado,duracion,fps,loop,cleanUp);
        }

    }

    // GUARDAR SUBTIPO INSTANCE OF
    private void guardarSubtipo(Connection cnx,Comision comision) throws SQLException{
        if (comision instanceof Ilustracion ilu){
            String sql = "INSERT INTO public.ilustracion (id_comision,resolucion_dpi) VALUES (?,?)";
            try(PreparedStatement ps= cnx.prepareStatement(sql)){
                ps.setString(1, comision.getIdComision());
                ps.setInt(2,ilu.getResolucionDpi());
                ps.executeUpdate();
            }
        } else if (comision instanceof Animacion ani) {
            String sql = "INSERT INTO public.animacion (id_comision,duracion_animacion,fps,es_loop,es_clean_up) VALUES (?,?,?,?,?)";
            try(PreparedStatement ps = cnx.prepareStatement(sql)){
                ps.setString(1,comision.getIdComision());
                ps.setInt(2,ani.getDuracionAnimacion());
                ps.setDouble(3,ani.getFps());
                ps.setBoolean(4,ani.esLoop());
                ps.setBoolean(5,ani.esCleanUp());
                ps.executeUpdate();
            }

        }
    }

    //GUARDAR CADA DETALLE DE COMISION  SI ES QUE EXISTEN
    private void guardarDetalles(Connection cnx,Comision c) throws SQLException{
        String id = c.getIdComision();
        if (c.getClasificaciones() != null && !c.getClasificaciones().isEmpty()){
            String sql = "INSERT INTO public.comision_clasificacion(id_comision,id_opcion) VALUES (?,?)";
            try(PreparedStatement ps = cnx.prepareStatement(sql)){
                for (OpcionClasificacion op : c.getClasificaciones() ) {
                    ps.setString(1,id);
                    ps.setInt(2,op.getIdOpcion());
                    ps.addBatch();

                }
                ps.executeBatch();
            }
        }
        if (c.getFormatoArchivos() != null && !c.getFormatoArchivos().isEmpty()){
            String sql = "INSERT INTO public.comision_formato (id_comision,id_formato_archivo) VALUES(?,?)";
            try(PreparedStatement ps = cnx.prepareStatement(sql)){
                for (FormatoArchivo fa : c.getFormatoArchivos()) {
                    ps.setString(1,id);
                    ps.setInt(2,fa.getIdFormatoArchivo());
                    ps.addBatch();

                }
                ps.executeBatch();
            }

        }
        if (c.getAlts() != null && !c.getAlts().isEmpty()){
            String sql = "INSERT INTO public.alt_comision (desc_alt,precio_alt,esta_terminado,id_comision) VALUES(?,?,?,?)";
            try(PreparedStatement ps = cnx.prepareStatement(sql)){
                for (AltComision alt : c.getAlts()) {
                    ps.setString(1,alt.getDescAlt());
                    ps.setDouble(2,alt.getPrecioAlt());
                    ps.setBoolean(3,alt.isEstaTerminado());
                    ps.setString(4,id);
                    ps.addBatch();

                }
                ps.executeBatch();
            }

        }

        if (c.getReferencias() != null && !c.getReferencias().isEmpty()){
            String sql = "INSERT INTO public.referencia_comision (id_comision,url_referencia,desc_referencia) VALUES(?,?,?)";
            try(PreparedStatement ps = cnx.prepareStatement(sql)){
                for (ReferenciaComm ref : c.getReferencias()) {
                    ps.setString(1,id);
                    ps.setString(2,ref.getUrlRef());
                    ps.setString(3,ref.getDescRef());
                    ps.addBatch();

                }
                ps.executeBatch();
            }

        }


        if (c.getAbonos() != null && !c.getAbonos().isEmpty()){
            String sql = "INSERT INTO public.abono_comision (id_comision,id_metodo_pago,monto,fec_abono) VALUES(?,?,?,?)";
            try(PreparedStatement ps = cnx.prepareStatement(sql)){
                for (AbonoComm ab : c.getAbonos()) {
                    ps.setString(1,id);
                    ps.setInt(2,ab.getMetodoPago().getIdMetodoPago());
                    ps.setDouble(3,ab.getMonto());
                    ps.setDate(4,Date.valueOf(ab.getFechaAbono()));
                    ps.addBatch();

                }
                ps.executeBatch();
            }

        }

    }

    private void limpiarDetallesYSubtipos(Connection cnx, String idComision) throws SQLException{
        String[] tablas = {"ilustracion","animacion","comision_clasificacion","comision_formato","alt_comision","referencia_comision","abono_comision"};
        for (String tabla : tablas) {
            try(PreparedStatement ps = cnx.prepareStatement("DELETE FROM public."+ tabla +" WHERE id_comision = ?")){
                ps.setString(1,idComision);
                ps.executeUpdate();

            }

        }
    }
    // METODOS AUXILIAR DE CARGA DE LISTAS

    private List cargarAbonos(Connection cnx, String idComision) throws SQLException{
        List lista = new ArrayList<>();
        String sql = "SELECT a.*, m.desc_metodo_pago FROM public.abono_comision a JOIN " +
                "public.metodo_pago m ON a.id_metodo_pago = m.id_metodo_pago " +
                "WHERE a.id_comision = ?";
        try(PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,idComision);
            try(ResultSet rs = ps.executeQuery()){
                while (rs.next()){
                    MetodoPago mp = new MetodoPago(rs.getInt("id_metodo_pago"),
                            rs.getString("desc_metodo_pago"));
                    lista.add(new AbonoComm(rs.getInt("id_abono"),mp,rs.getDouble("monto"),rs.getDate("fec_abono").toLocalDate()));
                }
            }
        }
        return  lista;
    }

    private List cargarClasificaciones(Connection cnx,String idComision) throws SQLException{
        List lista = new ArrayList<>();
        String sql = "SELECT o.*,c.nombre_categoria, c.es_sistema FROM public.comision_clasificacion cc " +
                "JOIN public.opcion_clasificacion o ON cc.id_opcion = o.id_opcion " +
                "JOIN public.categoria_clasificacion c ON o.id_categoria = c.id_categoria " +
                "WHERE cc.id_comision = ?";
        try(PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,idComision);
            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    CategoriaClasificacion cat = new CategoriaClasificacion(
                            rs.getString("nombre_categoria"),
                            rs.getBoolean("es_sistema"));
                    lista.add(new OpcionClasificacion(rs.getInt("id_opcion"),rs.getString("desc_opcion"),
                            rs.getDouble("precio_fijo"),rs.getDouble("multiplicador"),cat));
                }
            }
        }
        return  lista;
    }

    private List cargarFormatoArchivo(Connection cnx,String idComision) throws SQLException {
        List lista = new ArrayList<>();
        String sql = "SELECT f.* FROM public.comision_formato cf JOIN " +
                "public.formato_archivo f ON cf.id_formato_archivo = f.id_formato_archivo " +
                "WHERE cf.id_comision = ?";
        try(PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,idComision);
            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()){
                    lista.add(new FormatoArchivo(rs.getInt("id_formato_archivo"),rs.getString("desc_formato_archivo")));
                }

            }
        }
        return lista;
    }

    private List cargarReferencias(Connection cnx,String idComision) throws SQLException {
        List lista = new ArrayList<>();
        String sql = "SELECT * FROM public.referencia_comision WHERE id_comision = ?";
        try(PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,idComision);
            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()){
                    lista.add(new ReferenciaComm(rs.getInt("id_referencia"),rs.getString("url_referencia"), rs.getString("desc_referencia")));
                }

            }
        }
        return lista;
    }

    private List cargarAlts(Connection cnx,String idComision) throws SQLException {
        List lista = new ArrayList<>();
        String sql = "SELECT * FROM public.alt_comision WHERE id_comision = ?";
        try(PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,idComision);
            try(ResultSet rs = ps.executeQuery()) {
                while (rs.next()){
                    lista.add(new AltComision(rs.getInt("id_alt"),rs.getString("desc_alt"), rs.getDouble("precio_alt"),rs.getBoolean("esta_terminado")));
                }

            }
        }
        return lista;
    }

    public void eliminarAbono(int idAbono) throws SQLException{
        String sql = "DELETE FROM public.abono_comision WHERE id_abono = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,idAbono);
            ps.executeUpdate();

        }
    }

    public void actualizarEstadoAlt(int idAlt,boolean terminado) throws SQLException{
        String sql = "UPDATE public.alt_comision SET esta_terminado = ? WHERE id_alt = ?";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setBoolean(1,terminado);
            ps.setInt(2,idAlt);
            ps.executeUpdate();
        }
    }

    public void agregarReferencia(String idComision,ReferenciaComm ref) throws SQLException{
        String sql = "INSERT INTO public.referencia_comision(id_comision,url_referencia,desc_referencia) VALUES (?,?,?)";
        try(Connection cnx = ConexionDB.getConnection();
        PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setString(1,idComision);
            ps.setString(2,ref.getUrlRef());
            ps.setString(3,ref.getDescRef());
            ps.executeUpdate();
        }
    }

    public void eliminarReferencia(int idReferencia) throws SQLException{
        String sql = "DELETE FROM public.referencia_comision WHERE id_referencia = ?";
        try(Connection cnx = ConexionDB.getConnection();
            PreparedStatement ps = cnx.prepareStatement(sql)){
            ps.setInt(1,idReferencia);
            ps.executeUpdate();

        }
    }


}
