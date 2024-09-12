package com.ufcg.psoft.commerce.model.states;

import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import lombok.Builder;

@Builder
public class PedidoRecebido implements PedidoState {

    private Pedido pedido;

    public PedidoRecebido(Pedido pedido) {
        this.pedido = pedido;
    }

    public void mudarStatus() {
        PedidoEmPreparo pedidoEmPreparo = PedidoEmPreparo.builder().pedido(pedido).build();

        this.pedido.setState(pedidoEmPreparo);
        this.pedido.setStatus(PedidoStatusEnum.EM_PREPARO);
    }
}
