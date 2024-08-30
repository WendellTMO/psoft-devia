package com.ufcg.psoft.commerce.model;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

@Component
public class MetodoPagamentoFactory {

    private final Map<MetodoPagamentoEnum, MetodoPagamento> metodosPagamento = new HashMap<>();

    @Autowired
    public MetodoPagamentoFactory() {
        metodosPagamento.put(MetodoPagamentoEnum.CREDITO, new MetodoPagamentoCredito());
        metodosPagamento.put(MetodoPagamentoEnum.DEBITO, new MetodoPagamentoDebito());
        metodosPagamento.put(MetodoPagamentoEnum.PIX, new MetodoPagamentoPix());
    }

    public MetodoPagamento getMetodoPagamento(MetodoPagamentoEnum metodo) {
        return metodosPagamento.get(metodo);
    }
}