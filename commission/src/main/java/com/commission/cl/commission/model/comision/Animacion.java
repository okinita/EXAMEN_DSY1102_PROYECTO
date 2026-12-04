package com.commission.cl.commission.model.comision;

import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.detalle.AltComision;
import com.commission.cl.commission.model.detalle.FormatoLienzo;
import com.commission.cl.commission.model.detalle.OpcionClasificacion;
import com.commission.cl.commission.model.detalle.ReglaPrecio;
import com.commission.cl.commission.model.enums.EstadoComision;
import com.commission.cl.commission.model.interfaces.InterfaceAnimacion;
import java.time.LocalDate;
import java.util.Map;

public class Animacion extends Comision implements InterfaceAnimacion {

    private int duracionAnimacion;
    private double fps;
    private boolean esLoop;
    private boolean esCleanUp;

    public Animacion(String idComision, String tituloComision, String descComision, int cantPersonajes, LocalDate fechaInicio, LocalDate fechaEntregaEstimada, LocalDate fechaEntregaFinal, double precioHistorico, Cliente cliente, FormatoLienzo formatoLienzo, int idUsuario, EstadoComision estado, int duracionAnimacion, double fps, boolean esLoop, boolean esCleanUp) {
        super(idComision, tituloComision, descComision, cantPersonajes, fechaInicio, fechaEntregaEstimada, fechaEntregaFinal, precioHistorico, cliente, formatoLienzo, idUsuario, estado);
        setDuracionAnimacion(duracionAnimacion);
        setFps(fps);
        setEsLoop(esLoop);
        setEsCleanUp(esCleanUp);
    }

    public Animacion(String tituloComision, String descComision, int cantPersonajes, LocalDate fechaInicio, LocalDate fechaEntregaEstimada, LocalDate fechaEntregaFinal, double precioHistorico, Cliente cliente, FormatoLienzo formatoLienzo, int idUsuario, EstadoComision estado, int duracionAnimacion, double fps, boolean esLoop, boolean esCleanUp) {
        super(tituloComision, descComision, cantPersonajes, fechaInicio, fechaEntregaEstimada, fechaEntregaFinal, precioHistorico, cliente, formatoLienzo, idUsuario, estado);
        setDuracionAnimacion(duracionAnimacion);
        setFps(fps);
        setEsLoop(esLoop);
        setEsCleanUp(esCleanUp);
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
        if (fps < 1){
            throw new IllegalArgumentException("Los Frames por segundo no puede ser inferior a 1");
        }
        this.fps = fps;
    }

    public boolean isEsLoop() {
        return esLoop;
    }

    public void setEsLoop(boolean esLoop) {
        this.esLoop = esLoop;
    }

    public boolean isEsCleanUp() {
        return esCleanUp;
    }

    public void setEsCleanUp(boolean esCleanUp) {
        this.esCleanUp = esCleanUp;
    }

    @Override
    public String getTipoComision() {
        if (esCleanUp() && esLoop()) return "Animación Loop + Clean-Up";
        else if (esCleanUp()){
            return "Animación Clean-Up";
        }
        else if (esLoop()){
            return "Animación Loop";
        }
        else{
            return "Animación";
        }

    }

    @Override
    public double costoComision(Map<String, ReglaPrecio> reglas) {
        double precioBase = reglas.containsKey("PRECIO_BASE_ANIMACION") ? reglas.get("PRECIO_BASE_ANIMACION").getValorFijo() : 0.0;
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
        return this.esCleanUp;
    }

    @Override
    public boolean esLoop() {
        return this.esLoop;
    }
}
