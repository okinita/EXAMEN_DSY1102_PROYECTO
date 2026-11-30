package com.commission.cl.commission.model.detalle;

public class FormatoLienzo {

    private int idLienzo;
    private String descLienzo;

    public FormatoLienzo(int idLienzo, String descLienzo) {
        this.idLienzo = idLienzo;
        this.descLienzo = descLienzo;
    }

    public FormatoLienzo(String descLienzo) {
        this.descLienzo = descLienzo;
    }

    public int getIdLienzo() {
        return idLienzo;
    }

    public void setIdLienzo(int idLienzo) {
        this.idLienzo = idLienzo;
    }

    public String getDescLienzo() {
        return descLienzo;
    }

    public void setDescLienzo(String descLienzo) {
        this.descLienzo = descLienzo;
    }

    @Override
    public String toString() {
        return this.descLienzo;
    }
}
