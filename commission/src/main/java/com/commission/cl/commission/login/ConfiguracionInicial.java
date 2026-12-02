package com.commission.cl.commission.login;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConfiguracionInicial {


    public static void generarPorDefecto(Connection cnx, int idUsuario) throws SQLException {
        String sqlCat = "INSERT INTO public.categoria_clasificacion(nombre_categoria,es_sistema,id_usuario) VALUES(?,?,?) RETURNING id_categoria";
        int idCategoriaSistema;

        try(PreparedStatement ps = cnx.prepareStatement(sqlCat)){
            ps.setString(1,"Reglas Globales del Sistema");
            ps.setBoolean(2,true);
            ps.setInt(3,idUsuario);
            try(ResultSet rs = ps.executeQuery()){
                rs.next();
                idCategoriaSistema = rs.getInt("id_categoria");
            }
        }
        String sqlOpciones = "INSERT INTO public.opcion_clasificacion(desc_opcion,precio_fijo,multiplicador,id_categoria) VALUES (?,?,?,?)";
        Object[][] reglas = {

                {"PRECIO_BASE_ILUSTRACION",15,1},
                {"PRECIO_BASE_ANIMACION",80,1},
                {"PERSONAJE_EXTRA",5,1},
                {"SEGUNDO_ANIMACION",30,1},
                {"ANIMACION_LOOP",45,1},
                {"ANIMACION_CLEAN_UP",50,1},
                {"DESCUENTO_VIP",0,0.50},

        };
        try(PreparedStatement ps = cnx.prepareStatement(sqlOpciones)){
            for (Object[] r : reglas) {
                ps.setString(1,(String) r[0]);
                ps.setDouble(2,((Number) r[1]).doubleValue());
                ps.setDouble(3, ((Number) r[2]).doubleValue());
                ps.setInt(4,idCategoriaSistema);
                ps.addBatch();

            }
            ps.executeBatch();
        }
        insertarCatalogoSimple(cnx, "INSERT INTO public.formato_lienzo (desc_formato_lienzo, id_usuario) VALUES (?, ?)", idUsuario, "1920x1080 (Full HD)", "A4 (2480x3508)");
        insertarCatalogoSimple(cnx, "INSERT INTO public.formato_archivo (desc_formato_archivo, id_usuario) VALUES (?, ?)", idUsuario, "PNG", "PSD", "MP4");
        insertarCatalogoSimple(cnx, "INSERT INTO public.metodo_pago (desc_metodo_pago, id_usuario) VALUES (?, ?)", idUsuario, "Transferencia", "PayPal");

    }

    private static void insertarCatalogoSimple(Connection cnx,String sql, int idUsuario,String... valores) throws SQLException{
        try(PreparedStatement ps = cnx.prepareStatement(sql)){
            for (String val : valores) {
                ps.setString(1,val);
                ps.setInt(2,idUsuario);
                ps.addBatch();

            }
            ps.executeBatch();
        }
    }
}
