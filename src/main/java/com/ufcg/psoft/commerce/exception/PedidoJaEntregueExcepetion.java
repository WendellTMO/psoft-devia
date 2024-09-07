package com.ufcg.psoft.commerce.exception;

public class PedidoJaEntregueExcepetion extends CommerceException {
    public PedidoJaEntregueExcepetion() {
        super("Pedido ja está entregue!");
    }
}
