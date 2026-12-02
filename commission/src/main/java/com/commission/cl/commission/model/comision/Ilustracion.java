package com.commission.cl.commission.model.comision;

import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.detalle.FormatoLienzo;
import com.commission.cl.commission.model.detalle.ReglaPrecio;
import com.commission.cl.commission.model.enums.EstadoComision;

import java.time.LocalDate;
import java.util.Date;
import java.util.Map;


public class Ilustracion extends Comision{

    private int resolucionDpi;

    public Ilustracion(String idComision, String tituloComision, String descComision, int cantPersonajes, LocalDate fechaInicio, LocalDate fechaEntregaEstimada, LocalDate fechaEntregaFinal, double precioHistorico, Cliente cliente, FormatoLienzo formatoLienzo, int idUsuario, EstadoComision estado, int resolucionDpi) {
        super(idComision, tituloComision, descComision, cantPersonajes, fechaInicio, fechaEntregaEstimada, fechaEntregaFinal, precioHistorico, cliente, formatoLienzo, idUsuario, estado);
        this.resolucionDpi = resolucionDpi;
    }

    public Ilustracion(String tituloComision, String descComision, int cantPersonajes, LocalDate fechaInicio, LocalDate fechaEntregaEstimada, LocalDate fechaEntregaFinal, double precioHistorico, Cliente cliente, FormatoLienzo formatoLienzo, int idUsuario, EstadoComision estado, int resolucionDpi) {
        super(tituloComision, descComision, cantPersonajes, fechaInicio, fechaEntregaEstimada, fechaEntregaFinal, precioHistorico, cliente, formatoLienzo, idUsuario, estado);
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
        double precioBase = reglas.containsKey("PRECIO_BASE_ILUSTRACION") ? reglas.get("PRECIO_BASE_ILUSTRACION").getValorFijo() : 0.0;

        return calcularCostoBase(precioBase, reglas);

    }
}
