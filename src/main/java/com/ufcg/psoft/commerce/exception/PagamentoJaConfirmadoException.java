package com.ufcg.psoft.commerce.exception;

public class PagamentoJaConfirmadoException extends CommerceException {
    public PagamentoJaConfirmadoException() {
        super("Pagamento ja confirmado!");
    }
}
