package com.ufcg.psoft.commerce.exception;

public class PedidoJaEntregueException extends CommerceException {
    public PedidoJaEntregueException() { super("Pedido ja esta entregue!"); }
}