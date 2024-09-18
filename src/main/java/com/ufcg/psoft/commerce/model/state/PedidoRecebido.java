package com.ufcg.psoft.commerce.model.state;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Component
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoRecebido implements PedidoState {

    @JsonProperty("pedido")
    private transient Pedido pedido;

    @Override
    public void finalizarEtapa(Estabelecimento estabelecimento) {
        PedidoState state = PedidoEmPreparo.builder()
                .pedido(pedido)
                .build();
        pedido.setState(state);
    }

    @Override
    public void finalizarEtapa(Cliente cliente) {
    }

    @Override
    public PedidoStatusEnum toEnum() {
        return PedidoStatusEnum.RECEBIDO;
    }

    @Override
    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }
}
