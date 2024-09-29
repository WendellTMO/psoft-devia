package com.ufcg.psoft.commerce.model.state;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.exception.PedidoJaEntregueException;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Component
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoEntregue implements PedidoState {

    @JsonProperty("pedido")
    private transient Pedido pedido;

    @Override
    public void finalizarEtapa() {
        throw new PedidoJaEntregueException();
    }

    @Override
    public PedidoStatusEnum toEnum() {
        return PedidoStatusEnum.ENTREGUE;
    }

    @Override
    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }
}
