package com.ufcg.psoft.commerce.model.enums;

public enum PedidoStatusEnum {
    RECEBIDO("Pedido Recebido"),
    EM_PREPARO("Pedido em preparo"),
    PRONTO("Pedido pronto"),
    EM_ROTA("Pedido em rota"),
    ENTREGUE("Pedido entregue");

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
}
