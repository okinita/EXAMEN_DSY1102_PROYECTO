package com.commission.cl.commission.model.record;

import com.commission.cl.commission.model.cliente.Cliente;
import com.commission.cl.commission.model.comision.Comision;

import java.util.List;

public record DatosComisiones(List<Cliente> clientes, List<Comision> comisiones) {
}
