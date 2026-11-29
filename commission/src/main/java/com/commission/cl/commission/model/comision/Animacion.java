package com.commission.cl.commission.model.comision;

import com.commission.cl.commission.model.detalle.ReglaPrecio;
import com.commission.cl.commission.model.enums.EstadoComision;
import com.commission.cl.commission.model.interfaces.InterfaceAnimacion;

import java.util.Date;
import java.util.Map;

public class Animacion extends Comision implements InterfaceAnimacion {

    private int duracionAnimacion;
    private double fps;

    public Animacion(String tituloComision, String descComision, int cantPersonajes, Date fechaInicio, Date fechaEntregaEstimada, Date fechaEntregaFinal, double precioHistorico, EstadoComision estado, int duracionAnimacion, double fps) {
        super(tituloComision, descComision, cantPersonajes, fechaInicio, fechaEntregaEstimada, fechaEntregaFinal, precioHistorico, estado);
        this.duracionAnimacion = duracionAnimacion;
        this.fps = fps;
    }

    public int getDuracionAnimacion() {
        return duracionAnimacion;
    }

    public void setDuracionAnimacion(int duracionAnimacion) {
        if(duracionAnimacion < 0){
            throw new IllegalArgumentException("La duración de la animación no puede ser inferior a 0 segundos");
        }
        this.duracionAnimacion = duracionAnimacion;
    }

    public double getFps() {
        return fps;
    }

    public void setFps(double fps) {
        this.fps = fps;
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
    public double costoComision(Map<String, ReglaPrecio> reglas) {
        double precioBase = reglas.containsKey("BASE_ANIMACION") ? reglas.get("BASE_ANIMACION").getValorFijo() : 0.0;
        double total = calcularCostoBase(precioBase,reglas);
        if (this.duracionAnimacion > 0 && reglas.containsKey("SEGUNDO_ANIMACION")){
            double tarifaSegundo = reglas.get("SEGUNDO_ANIMACION").getValorFijo();
            total += tarifaSegundo * this.duracionAnimacion;

        }

        if (esLoop() && reglas.containsKey("ANIMACION_LOOP")){
            ReglaPrecio reglaLoop = reglas.get("ANIMACION_LOOP");
            total = (total + reglaLoop.getValorFijo()) * reglaLoop.getMultiplicador();

        }

        if (esCleanUp() && reglas.containsKey("ANIMACION_CLEAN_UP")){
            ReglaPrecio reglaClean = reglas.get("ANIMACION_CLEAN_UP");
            total = (total + reglaClean.getValorFijo()) * reglaClean.getMultiplicador();

        }
        return total;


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
