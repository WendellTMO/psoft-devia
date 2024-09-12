package com.ufcg.psoft.commerce.model.states;

import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import lombok.Builder;

@Builder
public class PedidoEmPreparo implements PedidoState {

    private Pedido pedido;

    public PedidoEmPreparo(Pedido pedido) {
        this.pedido = pedido;
    }

    public void mudarStatus() {
        PedidoPronto pedidoPronto = PedidoPronto.builder().pedido(pedido).build();

        this.pedido.setState(pedidoPronto);
        this.pedido.setStatus(PedidoStatusEnum.PRONTO);
    }
}
