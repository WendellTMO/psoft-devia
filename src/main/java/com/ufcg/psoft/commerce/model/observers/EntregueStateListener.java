package com.ufcg.psoft.commerce.model.observers;

import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;

public abstract class EntregueStateListener extends PedidoListener {

    public void notificar(PedidoEvent evento) {}

}
