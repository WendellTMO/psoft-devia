package com.ufcg.psoft.commerce.model.observers;

import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;

public interface EmRotaStateListener {

    public void notificarPedidoEmRota(PedidoEvent evento);
    
}
