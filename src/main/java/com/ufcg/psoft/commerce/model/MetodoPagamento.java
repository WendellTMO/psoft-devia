package com.ufcg.psoft.commerce.model;

import org.springframework.beans.factory.annotation.Autowired;

import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

public interface MetodoPagamento {
    double getDesconto(double valor);

    MetodoPagamentoEnum toEnum();

    @Autowired  
	default void register(MetodoPagamentoFactory metodoPagamentoFactory) {  
		metodoPagamentoFactory.register(toEnum(), this);
	}  
}
