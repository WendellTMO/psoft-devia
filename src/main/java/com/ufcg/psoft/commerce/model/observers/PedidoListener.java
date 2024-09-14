package com.ufcg.psoft.commerce.model.observers;

import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;
public abstract class PedidoListener {

    public void notificarPedidoEmRota(PedidoEvent evento) {}
    
    public void notificarPedidoEntregue(PedidoEvent evento) {}
}
