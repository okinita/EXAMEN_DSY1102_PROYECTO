package com.commission.cl.commission.model.comision;

import com.commission.cl.commission.model.tipo.Clasificacion;

import java.util.Date;


public class Ilustracion extends Comision{

    private int resolucionDpi;
    private String formatoArchivo;



    public Ilustracion(String descPedido, String tamanoLienzo, int cantPersonajes, Date fechaInicio, Date fechaEntregaEstimada, String urlReferencias, double precioHistorico, double montoAbonado, int resolucionDpi, String formatoArchivo) {
        super(descPedido, tamanoLienzo, cantPersonajes, fechaInicio, fechaEntregaEstimada, urlReferencias, precioHistorico, montoAbonado);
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
        return "Ilustración";
    }

    @Override
    public double costoComision(int cantPersonajes) {
        double costo = 0;
        for (Clasificacion clasificacione : clasificaciones) {
            costo += clasificacione.getPrecio();
        }
        if (cantPersonajes > 1){
            costo = costo + tarifaPersonajeExtra.getPrecio();
        }

        return costo;
    }
}
