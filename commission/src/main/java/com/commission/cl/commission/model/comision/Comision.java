package com.commission.cl.commission.model.comision;

import com.commission.cl.commission.model.detalle.AltComision;
import com.commission.cl.commission.model.detalle.ReglaPrecio;
import com.commission.cl.commission.model.enums.EstadoComision;
import com.commission.cl.commission.model.detalle.OpcionClasificacion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public abstract class Comision {
    protected int idComision;
    protected String tituloComision;
    protected String descComision;
    protected int cantPersonajes;
    protected Date fechaInicio;
    protected Date fechaEntregaEstimada;
    protected Date fechaEntregaFinal;
    protected double precioHistorico;
    protected EstadoComision estado;

    protected List<OpcionClasificacion> clasificaciones = new ArrayList<>();
    protected List<AltComision> alts = new ArrayList<>();
    public Comision(String tituloComision, String descComision, int cantPersonajes, Date fechaInicio, Date fechaEntregaEstimada, Date fechaEntregaFinal, double precioHistorico, EstadoComision estado) {
        this.tituloComision = tituloComision;
        this.descComision = descComision;
        this.cantPersonajes = cantPersonajes;
        this.fechaInicio = fechaInicio;
        this.fechaEntregaEstimada = fechaEntregaEstimada;
        this.fechaEntregaFinal = fechaEntregaFinal;
        this.precioHistorico = precioHistorico;
        this.estado = estado;
    }

    public int getIdComision() {
        return idComision;
    }

    public void setIdComision(int idComision) {
        this.idComision = idComision;
    }

    public String getTituloComision() {
        return tituloComision;
    }

    public void setTituloComision(String tituloComision) {
        this.tituloComision = tituloComision;
    }

    public String getDescComision() {
        return descComision;
    }

    public void setDescComision(String descComision) {
        this.descComision = descComision;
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

    public Date getFechaEntregaFinal() {
        return fechaEntregaFinal;
    }

    public void setFechaEntregaFinal(Date fechaEntregaFinal) {
        this.fechaEntregaFinal = fechaEntregaFinal;
    }

    public double getPrecioHistorico() {
        return precioHistorico;
    }

    public void setPrecioHistorico(double precioHistorico) {
        this.precioHistorico = precioHistorico;
    }

    public EstadoComision getEstado() {
        return estado;
    }

    public void setEstado(EstadoComision estado) {
        this.estado = estado;
    }

    public List<OpcionClasificacion> getClasificaciones() {
        return clasificaciones;
    }

    public void setClasificaciones(List<OpcionClasificacion> clasificaciones) {
        this.clasificaciones = clasificaciones;
    }

    public List<AltComision> getAlts() {
        return alts;
    }

    public void setAlts(List<AltComision> alts) {
        this.alts = alts;
    }

    public abstract String getTipoComision();
    public abstract double costoComision(Map<String, ReglaPrecio> reglas);

    protected double calcularCostoBase(double precioInicial, Map<String, ReglaPrecio> reglas){
        double subtotal = precioInicial;

        for (OpcionClasificacion clasificacione : clasificaciones) {
            subtotal += clasificacione.getPrecioFijo();
        }

        for (OpcionClasificacion clasificacione : clasificaciones) {
            subtotal *= clasificacione.getMultiplicador();

        }

        if (this.cantPersonajes > 1 && reglas.containsKey("PERSONAJE_EXTRA")){
            int extras = this.cantPersonajes - 1;
            ReglaPrecio reglaPers = reglas.get("PERSONAJE EXTRA");
            subtotal += (subtotal * extras * reglaPers.getMultiplicador()) + (extras * reglaPers.getValorFijo());
        }
        for (AltComision alt : alts) {
            subtotal += alt.getPrecioAlt();

        }
        return subtotal;

    }
}
