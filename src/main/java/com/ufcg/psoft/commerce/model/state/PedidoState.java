package com.ufcg.psoft.commerce.model.state;

import java.io.Serializable;

import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

import jakarta.persistence.Embeddable;

public interface PedidoState extends Serializable {
    void mudarStatus();

    PedidoStatusEnum getStatus();
}
