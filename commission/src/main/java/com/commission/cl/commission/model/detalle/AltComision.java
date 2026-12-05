package com.commission.cl.commission.model.detalle;

import java.util.ArrayList;
import java.util.List;

public class AltComision {

    private int idAlt;
    private String descAlt;
    private double precioAlt;
    private boolean estaTerminado;

    private List<OpcionClasificacion> clasificacionesAlt = new ArrayList<>();


    public AltComision(int idAlt, String descAlt, double precioAlt, boolean estaTerminado) {
        setIdAlt(idAlt);
        setDescAlt(descAlt);
        setPrecioAlt(precioAlt);
        setEstaTerminado(estaTerminado);
    }

    public AltComision(String descAlt, double precioAlt, boolean estaTerminado) {
        setDescAlt(descAlt);
        setPrecioAlt(precioAlt);
        setEstaTerminado(estaTerminado);
    }

    public int getIdAlt() {
        return idAlt;
    }

    public void setIdAlt(int idAlt) {
        this.idAlt = idAlt;
    }

    public String getDescAlt() {
        return descAlt;
    }

    public void setDescAlt(String descAlt) {
        this.descAlt = descAlt;
    }

    public double getPrecioAlt() {
        return precioAlt;
    }

    public void setPrecioAlt(double precioAlt) {
        if (precioAlt < 0){
            throw new IllegalArgumentException("No puedes colocar precios de Alts negativos");
        }
        this.precioAlt = precioAlt;
    }

    public boolean isEstaTerminado() {
        return estaTerminado;
    }

    public void setEstaTerminado(boolean estaTerminado) {
        this.estaTerminado = estaTerminado;
    }

    public List<OpcionClasificacion> getClasificacionesAlt() {
        return clasificacionesAlt;
    }

    public void setClasificacionesAlt(List<OpcionClasificacion> clasificacionesAlt) {
        this.clasificacionesAlt = clasificacionesAlt;
    }

    public double calcularPrecioSugerido(double baseAlt){
        double subtotal = baseAlt;

        for (OpcionClasificacion opcion : clasificacionesAlt) {
            subtotal += opcion.getMultiplicador();

        }

        for (OpcionClasificacion opcion : clasificacionesAlt) {
            subtotal *= opcion.getMultiplicador();

        }
        return subtotal;
    }

    @Override
    public String toString() {
        return this.descAlt + ": "+  this.precioAlt + " USD";
    }
}
