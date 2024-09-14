package com.ufcg.psoft.commerce.model.observers;

import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;

public abstract class EmRotaStateListener extends PedidoListener {
    @Override
    public void notificarPedidoEmRota(PedidoEvent evento) {}
    
}
