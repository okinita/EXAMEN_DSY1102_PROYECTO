package com.commission.cl.commission.model.pago;

import java.time.LocalDate;

public class AbonoComm {
    private int idAbono;
    private MetodoPago metodoPago;
    private double monto;
    private LocalDate fechaAbono;


    public AbonoComm(int idAbono, MetodoPago metodoPago, double monto, LocalDate fechaAbono) {
        setIdAbono(idAbono);
        setMetodoPago(metodoPago);
        setMonto(monto);
        setFechaAbono(fechaAbono);
    }

    public AbonoComm(MetodoPago metodoPago, double monto, LocalDate fechaAbono) {
        setMetodoPago(metodoPago);
        setMonto(monto);
        setFechaAbono(fechaAbono);
    }

    public int getIdAbono() {
        return idAbono;
    }

    public void setIdAbono(int idAbono) {
        this.idAbono = idAbono;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        if (monto <= 0){
            throw new IllegalArgumentException("El monto del abono debe ser mayor a $0 USD");
        }
        this.monto = monto;
    }

    public LocalDate getFechaAbono() {
        return fechaAbono;
    }

    public void setFechaAbono(LocalDate fechaAbono) {
        if (fechaAbono == null){
            LocalDate.now();
        }
        else{
            this.fechaAbono = fechaAbono;
        }

    }
}
