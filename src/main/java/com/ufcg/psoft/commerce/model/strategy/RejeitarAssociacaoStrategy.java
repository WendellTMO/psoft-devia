package com.ufcg.psoft.commerce.model.strategy;

import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

@Component
public class RejeitarAssociacaoStrategy implements DecisaoAssociacaoStrategy {

    @Override
    public void decidir(Associacao associacao) {
        associacao.setAssociacaoStatus(AssociacaoStatusEnum.REPROVADO);
        associacao.getEstabelecimento().removeEntregador(associacao.getEntregador());
    }

    @Override
    public AssociacaoStatusEnum toAssociacaoStatusEnum() {
        return AssociacaoStatusEnum.REPROVADO;
    }

}
