package com.ufcg.psoft.commerce.service.pagamento;

public class MetodoPagamentoCredito implements MetodoPagamento {

    @Override
    public double getDesconto(double valor) {
        return valor * 1;
    }
}
