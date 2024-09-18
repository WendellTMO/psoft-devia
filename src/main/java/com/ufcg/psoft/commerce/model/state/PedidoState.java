package com.ufcg.psoft.commerce.model.state;

import java.io.Serializable;

import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

public interface PedidoState extends Serializable {
    void finalizarEtapa(Estabelecimento estabelecimento);

    void finalizarEtapa(Cliente cliente);

    PedidoStatusEnum toEnum();

    void setPedido(Pedido pedido);
}
