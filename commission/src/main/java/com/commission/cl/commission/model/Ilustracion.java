package com.commission.cl.commission.model;

import java.util.Date;

public class Ilustracion extends Comision{

    private int resolucionDpi;
    private String formatoArchivo;


    public Ilustracion(int idComision, String descPedido, String tamanoLienzo, int cantPersonajes, Date fechaInicio, Date fechaEntregaEstimada, String urlReferencias, double precioHistorico, double montoAbonado, int resolucionDpi, String formatoArchivo) {
        super(idComision, descPedido, tamanoLienzo, cantPersonajes, fechaInicio, fechaEntregaEstimada, urlReferencias, precioHistorico, montoAbonado);
        this.resolucionDpi = resolucionDpi;
        this.formatoArchivo = formatoArchivo;
    }

    public int getResolucionDpi() {
        return resolucionDpi;
    }

    public void setResolucionDpi(int resolucionDpi) {
        this.resolucionDpi = resolucionDpi;
    }

    public String getFormatoArchivo() {
        return formatoArchivo;
    }

    public void setFormatoArchivo(String formatoArchivo) {
        this.formatoArchivo = formatoArchivo;
    }

    @Override
    public String getTipoComision() {
        return "";
    }

    @Override
    public double costoComision() {
        return 0;
    }
}
