package com.ufcg.psoft.commerce.model;

import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

@Component
public class MetodoPagamentoDebito implements MetodoPagamento {

    @Override
    public double getDesconto(double valor) {
        return valor * 0.975;
    }

    @Override
    public MetodoPagamentoEnum toEnum() {
        return MetodoPagamentoEnum.DEBITO;
    }
}
