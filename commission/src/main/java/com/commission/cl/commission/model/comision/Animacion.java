package com.commission.cl.commission.model.comision;

import com.commission.cl.commission.model.tipo.Clasificacion;

import java.util.Date;

public class Animacion extends Comision implements InterfaceAnimacion {

    private int duracionAnimacion;
    private double fps;
    private String formatoVideo;

    public Animacion(String descPedido, String tamanoLienzo, int cantPersonajes, Date fechaInicio, Date fechaEntregaEstimada, String urlReferencias, double precioHistorico, double montoAbonado, int duracionAnimacion, double fps, String formatoVideo) {
        super(descPedido, tamanoLienzo, cantPersonajes, fechaInicio, fechaEntregaEstimada, urlReferencias, precioHistorico, montoAbonado);
        this.duracionAnimacion = duracionAnimacion;
        this.fps = fps;
        this.formatoVideo = formatoVideo;
    }

    public int getDuracionAnimacion() {
        return duracionAnimacion;
    }

    public void setDuracionAnimacion(int duracionAnimacion) {
        this.duracionAnimacion = duracionAnimacion;
    }

    public double getFps() {
        return fps;
    }

    public void setFps(double fps) {
        this.fps = fps;
    }

    public String getFormatoVideo() {
        return formatoVideo;
    }

    public void setFormatoVideo(String formatoVideo) {
        this.formatoVideo = formatoVideo;
    }

    @Override
    public String getTipoComision() {
        if (esCleanUp()){
            return "Animación Clean-Up";
        }
        else{
            return "Animación Loop";
        }

    }

    @Override
    public double costoComision(int cantPersonajes) {
        double costo = 0;
        if (esCleanUp()){
            for (Clasificacion clasificacione : clasificaciones) {
                costo += clasificacione.getPrecio();
            }


        }
        else if (esLoop()) {


        }
        return costo;
    }

    @Override
    public boolean esCleanUp() {
        return true;
    }

    @Override
    public boolean esLoop() {
        return true;
    }
}
