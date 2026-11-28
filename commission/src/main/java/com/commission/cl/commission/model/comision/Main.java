package com.commission.cl.commission.model.comision;

import com.commission.cl.commission.model.tipo.Clasificacion;

import java.util.Date;

public class Main {
    public static void main(String[] args) {

        Ilustracion ilustracion = new Ilustracion("Pedido",
                "1950x1080",2,new Date(),null,"url",
                150000,0,300,"png");

        Clasificacion clasificacion = new Clasificacion("Lineart",20,true);
        Clasificacion clasificacion2= new Clasificacion("Color",20,true);
        Clasificacion clasificacion3 = new Clasificacion("Fondo complejo",20,true);
        Clasificacion personajes = new Clasificacion("Tarifa Personaje Extra",10,true);
        ilustracion.agregarClasificacion(clasificacion);
        ilustracion.agregarClasificacion(clasificacion2);
        ilustracion.setTarifaPersonajeExtra(personajes);

        System.out.println(ilustracion.costoComision(2));

    }

}
