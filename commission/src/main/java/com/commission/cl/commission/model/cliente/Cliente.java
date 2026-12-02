package com.commission.cl.commission.model.cliente;

import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private String idCliente;
    private String nombreCliente;
    private String mail;
    private boolean esVip;
    private int cantidadComisiones;
    private List<ClienteRedSocial> redes = new ArrayList<>();

    public Cliente(String idCliente, String nombreCliente, String mail, boolean esVip) {
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.mail = mail;
        this.esVip = esVip;
    }

    public Cliente(String nombreCliente, String mail, boolean esVip) {
        this.nombreCliente = nombreCliente;
        this.mail = mail;
        this.esVip = esVip;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public List<ClienteRedSocial> getRedes() {
        return redes;
    }

    public void setRedes(List<ClienteRedSocial> redes) {
        this.redes = redes;
    }

    public boolean isEsVip() {
        return esVip;
    }

    public void setEsVip(boolean esVip) {
        this.esVip = esVip;
    }

    public int getCantidadComisiones() {
        return cantidadComisiones;
    }

    public void setCantidadComisiones(int cantidadComisiones) {
        this.cantidadComisiones = cantidadComisiones;
    }

    @Override
    public String toString() {
        return nombreCliente;
    }
}
