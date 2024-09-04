package com.ufcg.psoft.commerce.model;

import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

@Component
public class MetodoPagamentoCredito implements MetodoPagamento {

    @Override
    public double getDesconto(double valor) {
        return valor * 1;
    }

    @Override
    public MetodoPagamentoEnum toEnum() {
        return MetodoPagamentoEnum.CREDITO;
    }
}
