package com.commission.cl.commission.model.pago;

public class MetodoPago {
    private int idMetodoPago;
    private String descMetodoPago;


    public MetodoPago(int idMetodoPago, String descMetodoPago) {
        this.idMetodoPago = idMetodoPago;
        this.descMetodoPago = descMetodoPago;
    }

    public MetodoPago(String descMetodoPago) {
        this.descMetodoPago = descMetodoPago;
    }

    public String getDescMetodoPago() {
        return descMetodoPago;
    }

    public void setDescMetodoPago(String descMetodoPago) {
        this.descMetodoPago = descMetodoPago;
    }

    public int getIdMetodoPago() {
        return idMetodoPago;
    }

    public void setIdMetodoPago(int idMetodoPago) {
        this.idMetodoPago = idMetodoPago;
    }

    @Override
    public String toString() {
        return this.descMetodoPago;
    }
}
