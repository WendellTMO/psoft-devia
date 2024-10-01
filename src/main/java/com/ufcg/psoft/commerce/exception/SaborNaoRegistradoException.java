package com.ufcg.psoft.commerce.exception;

public class SaborNaoRegistradoException extends CommerceException {
    public SaborNaoRegistradoException() {
        super("O sabor consultado nao esta registrado nesse estabelecimento!");
    }
}
