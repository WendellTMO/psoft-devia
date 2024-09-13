package com.ufcg.psoft.commerce.model.states;

import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import lombok.Builder;

@Builder
public class PedidoEmRota implements PedidoState {

    private Pedido pedido;

    public PedidoEmRota(Pedido pedido) {
        this.pedido = pedido;
    }

    public void mudarStatus() {
        PedidoEntregue pedidoEntregue = PedidoEntregue.builder().pedido(pedido).build();

        this.pedido.setState(pedidoEntregue);
        this.pedido.setStatus(PedidoStatusEnum.ENTREGUE);
        this.pedido.notificarEstabelecimento();
    }
}
