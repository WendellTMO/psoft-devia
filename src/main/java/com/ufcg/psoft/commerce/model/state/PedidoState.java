package com.ufcg.psoft.commerce.model.state;

import java.io.Serializable;

import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

public interface PedidoState extends Serializable {
    void finalizarEtapa();

    PedidoStatusEnum toEnum();

    void setPedido(Pedido pedido);
}
