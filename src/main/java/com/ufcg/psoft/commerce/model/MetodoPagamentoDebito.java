package com.ufcg.psoft.commerce.model;

import org.springframework.stereotype.Component;

@Component
public class MetodoPagamentoDebito implements MetodoPagamento {

    @Override
    public double getDesconto(double valor) {
        return valor * 0.975;
    }
}
