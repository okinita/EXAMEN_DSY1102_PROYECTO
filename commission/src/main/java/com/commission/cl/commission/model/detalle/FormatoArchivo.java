package com.commission.cl.commission.model.detalle;

public class FormatoArchivo {
    private int idFormatoArchivo;
    private String descFormatoArchivo;


    public FormatoArchivo(int idFormatoArchivo, String descFormatoArchivo) {
        this.idFormatoArchivo = idFormatoArchivo;
        this.descFormatoArchivo = descFormatoArchivo;
    }

    public FormatoArchivo(String descFormatoArchivo) {
        this.descFormatoArchivo = descFormatoArchivo;
    }

    public int getIdFormatoArchivo() {
        return idFormatoArchivo;
    }

    public void setIdFormatoArchivo(int idFormatoArchivo) {
        this.idFormatoArchivo = idFormatoArchivo;
    }

    public String getDescFormatoArchivo() {
        return descFormatoArchivo;
    }

    public void setDescFormatoArchivo(String descFormatoArchivo) {
        this.descFormatoArchivo = descFormatoArchivo;
    }

    @Override
    public String toString() {
        return this.descFormatoArchivo;
    }
}
