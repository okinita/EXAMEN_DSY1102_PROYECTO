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
        setIdCliente(idCliente);
        setNombreCliente(nombreCliente);
        setMail(mail);
        setEsVip(esVip);
    }

    public Cliente(String nombreCliente, String mail, boolean esVip) {
        setNombreCliente(nombreCliente);
        setMail(mail);
        setEsVip(esVip);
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

        if(nombreCliente == null || nombreCliente.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre del cliente es obligatorio y no puede estar vació");
        }
                this.nombreCliente = nombreCliente;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        if (mail == null || mail.trim().isEmpty() || mail.equalsIgnoreCase("No entregado")) {
            this.mail = "No entregado";
            return;
        }
        String limpio = mail.trim();
        if (!limpio.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) { // FORMATO REGEX PARA QUE EL MAIL COINCIDA CON LA SINTAXIS DE UN CORREO ELECTRONICO
            throw new IllegalArgumentException("El formato del correo electrónico no es válido. Formato requerido: correo@example.com");
        }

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
