package com.commission.cl.commission.model.detalle;

public class OpcionClasificacion {
    private int idOpcion;
    protected String descOpcion;
    private double precioFijo;
    private double multiplicador;
    private boolean activo;
    private CategoriaClasificacion categoria;

    public OpcionClasificacion(String descOpcion, double precioFijo, double multiplicador, CategoriaClasificacion categoria) {
        this.descOpcion = descOpcion;
        this.precioFijo = precioFijo;
        this.multiplicador = multiplicador;
        this.categoria = categoria;
    }

    public OpcionClasificacion(int idOpcion, String descOpcion, double precioFijo, double multiplicador, CategoriaClasificacion categoria) {
        this.idOpcion = idOpcion;
        this.descOpcion = descOpcion;
        this.precioFijo = precioFijo;
        this.multiplicador = multiplicador;
        this.categoria = categoria;
    }


    public int getIdOpcion() {
        return idOpcion;
    }

    public void setIdOpcion(int idOpcion) {
        this.idOpcion = idOpcion;
    }

    public String getDescOpcion() {
        return descOpcion;
    }

    public void setDescOpcion(String descOpcion) {
        this.descOpcion = descOpcion;
    }

    public double getPrecioFijo() {
        return precioFijo;
    }

    public void setPrecioFijo(double precioFijo) {
        this.precioFijo = precioFijo;
    }

    public double getMultiplicador() {
        return multiplicador;
    }

    public void setMultiplicador(double multiplicador) {
        if (multiplicador <= 0){
            throw new IllegalArgumentException("No puedes colocar un multiplicador negativo o igual a 0");
        }
        this.multiplicador = multiplicador;
    }

    public CategoriaClasificacion getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaClasificacion categoria) {
        this.categoria = categoria;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return descOpcion;
    }


}
