package com.ufcg.psoft.commerce.model.observers;

import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;

public interface EnvioPedidoListener {

    public void notificarPedidoEmRota(PedidoEvent evento);
    
    public void notificarPedidoNaoPodeSerEnviado(PedidoEvent evento);
}
