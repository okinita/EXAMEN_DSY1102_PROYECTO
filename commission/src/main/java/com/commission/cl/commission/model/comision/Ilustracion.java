package com.commission.cl.commission.model.comision;

import com.commission.cl.commission.model.detalle.ReglaPrecio;
import com.commission.cl.commission.model.enums.EstadoComision;

import java.util.Date;
import java.util.Map;


public class Ilustracion extends Comision{

    private int resolucionDpi;

    public Ilustracion(String tituloComision, String descComision, int cantPersonajes, Date fechaInicio, Date fechaEntregaEstimada, Date fechaEntregaFinal, double precioHistorico, EstadoComision estado, int resolucionDpi) {
        super(tituloComision, descComision, cantPersonajes, fechaInicio, fechaEntregaEstimada, fechaEntregaFinal, precioHistorico, estado);
        this.resolucionDpi = resolucionDpi;
    }

    public int getResolucionDpi() {
        return resolucionDpi;
    }

    public void setResolucionDpi(int resolucionDpi) {
        this.resolucionDpi = resolucionDpi;
    }


    @Override
    public String getTipoComision() {
        return "Ilustración";
    }

    @Override
    public double costoComision(Map<String, ReglaPrecio> reglas) {
        double precioBase = reglas.containsKey("BASE_ILUSTRACION") ? reglas.get("BASE_ILUSTRACION").getValorFijo() : 0.0;

        return calcularCostoBase(precioBase, reglas);

    }
}
