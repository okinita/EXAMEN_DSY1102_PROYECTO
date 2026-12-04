package com.commission.cl.commission.model.detalle;

public class ReferenciaComm {
    private int idRef;
    private String urlRef;
    private String descRef;


    public ReferenciaComm(int idRef, String urlRef, String descRef) {
        setIdRef(idRef);
        setUrlRef(urlRef);
        setDescRef(descRef);

    }

    public ReferenciaComm(String urlRef, String descRef) {
        setUrlRef(urlRef);
        setDescRef(descRef);
    }

    public int getIdRef() {
        return idRef;
    }

    public void setIdRef(int idRef) {
        this.idRef = idRef;
    }

    public String getUrlRef() {
        return urlRef;
    }

    public void setUrlRef(String urlRef) {
        this.urlRef = urlRef;
    }

    public String getDescRef() {
        return descRef;
    }

    public void setDescRef(String descRef) {
        this.descRef = descRef;
    }

    @Override
    public String toString() {
        return descRef;
    }
}
