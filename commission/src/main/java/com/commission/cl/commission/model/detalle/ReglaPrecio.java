package com.commission.cl.commission.model.detalle;

public class ReglaPrecio {
    private int idRegla;
    private String codigoRegla;
    private double valorFijo;
    private double multiplicador;


    public ReglaPrecio(int idRegla, String codigoRegla, double valorFijo, double multiplicador) {
        setIdRegla(idRegla);
        setCodigoRegla(codigoRegla);
        setValorFijo(valorFijo);
        setMultiplicador(multiplicador);
    }

    public ReglaPrecio(double valorFijo, double multiplicador) {
        setValorFijo(valorFijo);
        setMultiplicador(multiplicador);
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
        if (valorFijo < 0){
            throw new IllegalArgumentException("No puedes colocar valores negativos como precio fijo de una regla");
        }
        this.valorFijo = valorFijo;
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
}
