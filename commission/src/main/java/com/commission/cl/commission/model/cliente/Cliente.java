package com.commission.cl.commission.model.cliente;

public class Cliente {
    private int idCliente;
    private String nombreCliente;
    private String mail;
    private ClienteRedSocial redContacto;


    public Cliente(int idCliente, String nombreCliente, String mail, ClienteRedSocial redContacto) {
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.mail = mail;
        this.redContacto = redContacto;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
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

    public ClienteRedSocial getRedContacto() {
        return redContacto;
    }

    public void setRedContacto(ClienteRedSocial redContacto) {
        this.redContacto = redContacto;
    }
}
