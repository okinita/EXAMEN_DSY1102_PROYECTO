package com.commission.cl.commission.model;

import java.util.Date;

public class Animacion extends Comision implements InterfaceAnimacion{

    private int duracionAnimacion;
    private double fps;
    private String formatoVideo;

    public Animacion(int idComision, String descPedido, String tamanoLienzo, int cantPersonajes, Date fechaInicio, Date fechaEntregaEstimada, String urlReferencias, double precioHistorico, double montoAbonado, int duracionAnimacion, double fps, String formatoVideo) {
        super(idComision, descPedido, tamanoLienzo, cantPersonajes, fechaInicio, fechaEntregaEstimada, urlReferencias, precioHistorico, montoAbonado);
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
        return "";
    }

    @Override
    public double costoComision() {
        return 0;
    }

    @Override
    public boolean esCleanUp() {
        return false;
    }

    @Override
    public boolean esLoop() {
        return false;
    }
}
