package com.ufcg.psoft.commerce.exception;

public class EntregadorNaoDisponivelException extends CommerceException {
    public EntregadorNaoDisponivelException() {
        super("Nao tem entregador disponivel!");
    }
}
