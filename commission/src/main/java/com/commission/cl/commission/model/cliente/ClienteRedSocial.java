package com.commission.cl.commission.model.cliente;

public class ClienteRedSocial {
    private int idRedSocial;
    private String descripcionRedSocial;
    private String usernameRedSocial;


    public ClienteRedSocial(int idRedSocial, String descripcionRedSocial, String usernameRedSocial) {
        this.idRedSocial = idRedSocial;
        this.descripcionRedSocial = descripcionRedSocial;
        this.usernameRedSocial = usernameRedSocial;
    }

    public int getIdRedSocial() {
        return idRedSocial;
    }

    public void setIdRedSocial(int idRedSocial) {
        this.idRedSocial = idRedSocial;
    }

    public String getDescripcionRedSocial() {
        return descripcionRedSocial;
    }

    public void setDescripcionRedSocial(String descripcionRedSocial) {
        this.descripcionRedSocial = descripcionRedSocial;
    }

    public String getUsernameRedSocial() {
        return usernameRedSocial;
    }

    public void setUsernameRedSocial(String usernameRedSocial) {
        this.usernameRedSocial = usernameRedSocial;
    }

    @Override
    public String toString() {
        return descripcionRedSocial;
    }
}
