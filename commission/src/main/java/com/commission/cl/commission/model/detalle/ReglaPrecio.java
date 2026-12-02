package com.commission.cl.commission.model.detalle;

public class ReglaPrecio {
    private int idRegla;
    private String codigoRegla;
    private double valorFijo;
    private double multiplicador;


    public ReglaPrecio(int idRegla, String codigoRegla, double valorFijo, double multiplicador) {
        this.idRegla = idRegla;
        this.codigoRegla = codigoRegla;
        this.valorFijo = valorFijo;
        this.multiplicador = multiplicador;
    }

    public ReglaPrecio(double valorFijo, double multiplicador) {
        this.valorFijo = valorFijo;
        this.multiplicador = multiplicador;
    }

    public int getIdRegla() {
        return idRegla;
    }

    public void setIdRegla(int idRegla) {
        this.idRegla = idRegla;
    }

    public String getCodigoRegla() {
        return codigoRegla;
    }

    public void setCodigoRegla(String codigoRegla) {
        this.codigoRegla = codigoRegla;
    }

    public double getValorFijo() {
        return valorFijo;
    }

    public void setValorFijo(double valorFijo) {
        this.valorFijo = valorFijo;
    }

    public double getMultiplicador() {
        return multiplicador;
    }

    public void setMultiplicador(double multiplicador) {
        this.multiplicador = multiplicador;
    }
}
