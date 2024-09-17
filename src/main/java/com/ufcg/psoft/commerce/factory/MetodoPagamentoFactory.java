package com.ufcg.psoft.commerce.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.MetodoPagamento;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

@Component
public class MetodoPagamentoFactory {

    private static final Map<MetodoPagamentoEnum, MetodoPagamento> metodosPagamento = new HashMap<>();

    @Autowired
    private MetodoPagamentoFactory(List<MetodoPagamento> metodosPagamentoList) {
        metodosPagamentoList
                .forEach((metodoPagamento) -> metodosPagamento.put(metodoPagamento.toEnum(), metodoPagamento));
    }

    public static MetodoPagamento getMetodoPagamento(MetodoPagamentoEnum metodo) {
        return metodosPagamento.get(metodo);
    }
}