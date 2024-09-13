package com.ufcg.psoft.commerce.model.observers;

import com.ufcg.psoft.commerce.dto.pedido.PedidoClienteEventDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoEstabelecimentoEventDTO;

public abstract class PedidoListener {
    public void notificar(PedidoClienteEventDTO evento) {};

    public void notificar(PedidoEstabelecimentoEventDTO evento) {};
}
