package com.ufcg.psoft.commerce.exception;

public class EntregadorNaoRegistradoException extends CommerceException {
    public EntregadorNaoRegistradoException() {
        super("O entregador consultado nao esta registrado nesse estabelecimento!");
    }
}
