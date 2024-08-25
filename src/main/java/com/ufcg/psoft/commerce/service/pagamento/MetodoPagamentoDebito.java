package com.ufcg.psoft.commerce.service.pagamento;

public class MetodoPagamentoDebito implements MetodoPagamento {

    @Override
    public double getDesconto(double valor) {
        return valor * 0.975;
    }
}
