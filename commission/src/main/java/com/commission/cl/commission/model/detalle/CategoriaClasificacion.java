package com.commission.cl.commission.model.detalle;

public class CategoriaClasificacion {
    private int idCategoria;
    private String nombreCategoria;
    private boolean esSistema;


    public CategoriaClasificacion(int idCategoria, String nombreCategoria, boolean esSistema) {
        this.idCategoria = idCategoria;
        this.nombreCategoria = nombreCategoria;
        this.esSistema = esSistema;
    }

    public CategoriaClasificacion(String nombreCategoria, boolean esSistema) {
        this.nombreCategoria = nombreCategoria;
        this.esSistema = esSistema;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public boolean isEsSistema() {
        return esSistema;
    }

    public void setEsSistema(boolean esSistema) {
        this.esSistema = esSistema;
    }

    //SIN TO STRING LA LIST VIEW NO DISPLAYEA BIEN
    @Override
    public String toString() {
        return nombreCategoria;
    }
}
