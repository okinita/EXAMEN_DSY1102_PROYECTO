package com.commission.cl.commission.model.enums;

public enum EstadoComision {
    NO_INICIADO(1, "No iniciado"),
    EN_PROCESO_DE_PAGO(2, "En proceso de pagarse"),
    EN_PRODUCCION(3, "En produccion"),
    TERMINADO(4, "Terminado"),
    CANCELADA(5, "Anulado");

    private final int idEstado;
    private final String descripcion;


    EstadoComision(int idEstado, String descripcion) {
        this.idEstado = idEstado;
        this.descripcion = descripcion;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static EstadoComision fromId(int id) {
        for (EstadoComision estado : values()) {
            if (estado.idEstado == id) {
                return estado;
            }

        }
        return  NO_INICIADO;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
