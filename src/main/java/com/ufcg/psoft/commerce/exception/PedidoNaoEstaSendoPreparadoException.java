package com.ufcg.psoft.commerce.exception;

public class PedidoNaoEstaSendoPreparadoException extends CommerceException {
    public PedidoNaoEstaSendoPreparadoException() {
        super("O pedido nao esta sendo preparado!");
    }
}
