package com.ufcg.psoft.commerce.exception;

public class ClienteNaoCriouPedidoException extends CommerceException {
    public ClienteNaoCriouPedidoException() {
        super("Nao foi encontrado registro do pedido consultado para este cliente!");
    }
}
