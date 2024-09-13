package com.ufcg.psoft.commerce.model.states;

import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import lombok.Builder;

@Builder
public class PedidoPronto implements PedidoState {

    private Pedido pedido;

    public PedidoPronto(Pedido pedido) {
        this.pedido = pedido;
    }

    public void mudarStatus() {
        PedidoEmRota pedidoEmRota = PedidoEmRota.builder().pedido(pedido).build();
        
        this.pedido.setState(pedidoEmRota);
        this.pedido.setStatus(PedidoStatusEnum.EM_ROTA);
        this.pedido.notificarCliente();
    }
}
