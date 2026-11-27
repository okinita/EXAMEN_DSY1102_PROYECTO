package com.commission.cl.commission.model;

import java.util.Date;

public abstract class Comision {
    protected int idComision;
    protected String descPedido;
    protected String tamanoLienzo;
    protected int cantPersonajes;
    protected Date fechaInicio;
    protected Date fechaEntregaEstimada;
    protected String urlReferencias;
    protected double precioHistorico;
    protected double montoAbonado;


    public Comision(int idComision, String descPedido, String tamanoLienzo, int cantPersonajes, Date fechaInicio, Date fechaEntregaEstimada, String urlReferencias, double precioHistorico, double montoAbonado) {
        this.idComision = idComision;
        this.descPedido = descPedido;
        this.tamanoLienzo = tamanoLienzo;
        this.cantPersonajes = cantPersonajes;
        this.fechaInicio = fechaInicio;
        this.fechaEntregaEstimada = fechaEntregaEstimada;
        this.urlReferencias = urlReferencias;
        this.precioHistorico = precioHistorico;
        this.montoAbonado = montoAbonado;
    }

    public int getIdComision() {
        return idComision;
    }

    public void setIdComision(int idComision) {
        this.idComision = idComision;
    }

    public String getDescPedido() {
        return descPedido;
    }

    public void setDescPedido(String descPedido) {
        this.descPedido = descPedido;
    }

    public String getTamanoLienzo() {
        return tamanoLienzo;
    }

    public void setTamanoLienzo(String tamanoLienzo) {
        this.tamanoLienzo = tamanoLienzo;
    }

    public int getCantPersonajes() {
        return cantPersonajes;
    }

    public void setCantPersonajes(int cantPersonajes) {
        this.cantPersonajes = cantPersonajes;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaEntregaEstimada() {
        return fechaEntregaEstimada;
    }

    public void setFechaEntregaEstimada(Date fechaEntregaEstimada) {
        this.fechaEntregaEstimada = fechaEntregaEstimada;
    }

    public String getUrlReferencias() {
        return urlReferencias;
    }

    public void setUrlReferencias(String urlReferencias) {
        this.urlReferencias = urlReferencias;
    }

    public double getPrecioHistorico() {
        return precioHistorico;
    }

    public void setPrecioHistorico(double precioHistorico) {
        this.precioHistorico = precioHistorico;
    }

    public double getMontoAbonado() {
        return montoAbonado;
    }

    public void setMontoAbonado(double montoAbonado) {
        this.montoAbonado = montoAbonado;
    }

    public abstract String getTipoComision();
    public abstract double costoComision();
}
