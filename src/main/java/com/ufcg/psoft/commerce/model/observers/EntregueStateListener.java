package com.ufcg.psoft.commerce.model.observers;

import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;

public interface EntregueStateListener {

    void notificarPedidoEntregue(PedidoEvent evento);

}
