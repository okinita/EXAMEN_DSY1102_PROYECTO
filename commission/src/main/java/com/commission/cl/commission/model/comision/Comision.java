package com.commission.cl.commission.model.comision;

import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.detalle.*;
import com.commission.cl.commission.model.enums.EstadoComision;
import com.commission.cl.commission.model.pago.AbonoComm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class Comision {
    protected String idComision;
    protected String tituloComision;
    protected String descComision;
    protected int cantPersonajes;
    protected LocalDate fechaInicio;
    protected LocalDate fechaEntregaEstimada;
    protected LocalDate fechaEntregaFinal;
    protected double precioHistorico;

    protected Cliente cliente;
    protected FormatoLienzo formatoLienzo;
    protected int idUsuario;
    protected EstadoComision estado;

    protected List<OpcionClasificacion> clasificaciones = new ArrayList<>();
    protected List<AltComision> alts = new ArrayList<>();
    protected List<FormatoArchivo> formatoArchivos = new ArrayList<>();
    protected List<AbonoComm> abonos = new ArrayList<>();
    protected List<ReferenciaComm> referencias = new ArrayList<>();

    public Comision(String idComision, String tituloComision, String descComision, int cantPersonajes, LocalDate fechaInicio, LocalDate fechaEntregaEstimada, LocalDate fechaEntregaFinal, double precioHistorico, Cliente cliente, FormatoLienzo formatoLienzo, int idUsuario, EstadoComision estado) {
        setIdComision(idComision);
        setTituloComision(tituloComision);
        setDescComision(descComision);
        setCantPersonajes(cantPersonajes);
        setFechaInicio(fechaInicio);
        setFechaEntregaEstimada(fechaEntregaEstimada);
        setFechaEntregaFinal(fechaEntregaFinal);
        setPrecioHistorico(precioHistorico);
        setCliente(cliente);
        setFormatoLienzo(formatoLienzo);
        setIdUsuario(idUsuario);
        setEstado(estado);
    }

    public Comision(String tituloComision, String descComision, int cantPersonajes, LocalDate fechaInicio, LocalDate fechaEntregaEstimada, LocalDate fechaEntregaFinal, double precioHistorico, Cliente cliente, FormatoLienzo formatoLienzo, int idUsuario, EstadoComision estado) {
        setTituloComision(tituloComision);
        setDescComision(descComision);
        setCantPersonajes(cantPersonajes);
        setFechaInicio(fechaInicio);
        setFechaEntregaEstimada(fechaEntregaEstimada);
        setFechaEntregaFinal(fechaEntregaFinal);
        setPrecioHistorico(precioHistorico);
        setCliente(cliente);
        setFormatoLienzo(formatoLienzo);
        setIdUsuario(idUsuario);
        setEstado(estado);
    }

    public String getIdComision() {
        return idComision;
    }

    public void setIdComision(String idComision) {
        this.idComision = idComision;
    }

    public String getTituloComision() {
        return tituloComision;
    }

    public void setTituloComision(String tituloComision) {
        if (tituloComision == null || tituloComision.trim().isEmpty()){
            throw new IllegalArgumentException("El título de la comisión es obligatorio y no puede estar vacío");
        }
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
        if (cantPersonajes < 1){
            throw new IllegalArgumentException("La cantidad de personajes no puede ser menor a 1");
        }
        this.cantPersonajes = cantPersonajes;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = (fechaInicio != null) ? fechaInicio : LocalDate.now();
    }

    public LocalDate getFechaEntregaEstimada() {
        return fechaEntregaEstimada;
    }

    public void setFechaEntregaEstimada(LocalDate fechaEntregaEstimada) {
        if (fechaEntregaEstimada != null && this.fechaInicio != null && fechaEntregaEstimada.isBefore(this.fechaInicio)){
            throw new IllegalArgumentException("La fecha de entrega estimada no puede ser anterior a la fecha de inicio");
        }
        this.fechaEntregaEstimada = fechaEntregaEstimada;
    }

    public LocalDate getFechaEntregaFinal() {
        return fechaEntregaFinal;
    }

    public void setFechaEntregaFinal(LocalDate fechaEntregaFinal) {
        this.fechaEntregaFinal = fechaEntregaFinal;
    }

    public double getPrecioHistorico() {
        return precioHistorico;
    }

    public void setPrecioHistorico(double precioHistorico) {
        if (precioHistorico < 0) {
            throw new IllegalArgumentException("El precio de la comisión no puede ser un valor negativo");
        }
        this.precioHistorico = precioHistorico;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public FormatoLienzo getFormatoLienzo() {
        return formatoLienzo;
    }

    public void setFormatoLienzo(FormatoLienzo formatoLienzo) {
        this.formatoLienzo = formatoLienzo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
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

    public List<FormatoArchivo> getFormatoArchivos() {
        return formatoArchivos;
    }

    public void setFormatoArchivos(List<FormatoArchivo> formatoArchivos) {
        this.formatoArchivos = formatoArchivos;
    }

    public List<AbonoComm> getAbonos() {
        return abonos;
    }

    public void setAbonos(List<AbonoComm> abonos) {
        this.abonos = abonos;
    }

    public List<ReferenciaComm> getReferencias() {
        return referencias;
    }

    public void setReferencias(List<ReferenciaComm> referencias) {
        this.referencias = referencias;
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
            ReglaPrecio reglaPers = reglas.get("PERSONAJE_EXTRA");
            if(reglaPers.getMultiplicador() != 1.0){
                subtotal += subtotal * extras * reglaPers.getMultiplicador();
            }
            subtotal +=  extras * reglaPers.getValorFijo();
        }
        for (AltComision alt : alts) {
            subtotal += alt.getPrecioAlt();

        }
        if (this.cliente != null && this.cliente.isEsVip() && reglas.containsKey("DESCUENTO_VIP")) {
            ReglaPrecio reglaVip = reglas.get("DESCUENTO_VIP");
            subtotal = (subtotal + reglaVip.getValorFijo()) * reglaVip.getMultiplicador();
        }
        return Math.max(0, subtotal);

    }

    public double getTotalPagado(){
        double pagado = 0.0;
        if (abonos != null){
            for (AbonoComm abono : abonos) {
                pagado += abono.getMonto();
                
            }
        }
        return  pagado;
    }

}
