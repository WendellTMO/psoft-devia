package com.ufcg.psoft.commerce.model.states;

import org.springframework.stereotype.Component;

public interface PedidoState {

    void mudarStatus() throws Exception;
}
