package com.ufcg.psoft.commerce.model.strategy;

import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

public interface DecisaoAssociacaoStrategy {
    void decidir(Associacao associacao);

    AssociacaoStatusEnum toAssociacaoStatusEnum();
}
