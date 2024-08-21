package com.ufcg.psoft.commerce.exception;

public class AssociacaoJaExisteException extends CommerceException  {
    public AssociacaoJaExisteException() {
        super("A associacao ja existe!");
    }
}
