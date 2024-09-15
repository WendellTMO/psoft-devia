package com.ufcg.psoft.commerce.exception;

public class PedidoNaoEstaProntoException extends CommerceException {
    public PedidoNaoEstaProntoException() {
        super("O pedido ainda nao esta pronto!");
    }
}
