package com.ufcg.psoft.commerce.model;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

@Component
public class MetodoPagamentoFactory {

    private final Map<MetodoPagamentoEnum, MetodoPagamento> metodosPagamento = new HashMap<>();

    public void register(MetodoPagamentoEnum metodoPagamentoEnum, MetodoPagamento metodoPagamento){
        metodosPagamento.put(metodoPagamentoEnum, metodoPagamento);
    }

    public MetodoPagamento get(MetodoPagamentoEnum metodo) {
        return metodosPagamento.get(metodo);
    }
}