package com.ufcg.psoft.commerce.model;

import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

public interface MetodoPagamento {
    double getDesconto(double valor);

    MetodoPagamentoEnum toEnum();
}
