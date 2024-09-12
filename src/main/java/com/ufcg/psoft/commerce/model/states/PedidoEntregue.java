package com.ufcg.psoft.commerce.model.states;

import com.ufcg.psoft.commerce.exception.PedidoJaEntregueExcepetion;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import lombok.Builder;

@Builder
public class PedidoEntregue implements PedidoState {

    private Pedido pedido;

    public PedidoEntregue(Pedido pedido) {
        this.pedido = pedido;
    }

    public void mudarStatus() {
        throw new PedidoJaEntregueExcepetion();
    }
}
