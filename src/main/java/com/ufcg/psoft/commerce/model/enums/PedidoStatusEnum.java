package com.ufcg.psoft.commerce.model.enums;

import com.ufcg.psoft.commerce.exception.PedidoJaEntregueException;
import com.ufcg.psoft.commerce.model.Pedido;

public enum PedidoStatusEnum {
    RECEBIDO("Pedido Recebido") {
        @Override
        public void mudarStatus(Pedido pedido) {
            pedido.setStatus(PedidoStatusEnum.EM_PREPARO);
        }
    },

    EM_PREPARO("Pedido em preparo") {
        @Override
        public void mudarStatus(Pedido pedido) {
            pedido.setStatus(PedidoStatusEnum.PRONTO);
        }
    },

    PRONTO("Pedido pronto") {
        @Override
        public void mudarStatus(Pedido pedido) {
            pedido.setStatus(PedidoStatusEnum.EM_ROTA);
        }
    },

    EM_ROTA("Pedido em rota") {
        @Override
        public void mudarStatus(Pedido pedido) {
            pedido.setStatus(PedidoStatusEnum.ENTREGUE);
        }
    },

    ENTREGUE("Pedido entregue") {
        @Override
        public void mudarStatus(Pedido pedido) {
            throw new PedidoJaEntregueException();
        }
    };

    private final String nome;

    private PedidoStatusEnum(String nome) {
        this.nome = nome;
    }

    public boolean equalsByNome(String outroNome) {
        return nome.equals(outroNome);
    }

    @Override
    public String toString() {
        return this.nome;
    }

    public abstract void mudarStatus(Pedido pedido);
}