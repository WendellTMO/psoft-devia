package com.ufcg.psoft.commerce.model.strategy;

import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;

@Component
public class AprovarAssociacaoStrategy implements DecisaoAssociacaoStrategy {

    @Override
    public void decidir(Associacao associacao) {
        associacao.setAssociacaoStatus(AssociacaoStatusEnum.APROVADO);
        associacao.getEstabelecimento().addEntregador(associacao.getEntregador());
        associacao.setEntregadorStatus(EntregadorStatusEnum.DESCANSO);
    }

    @Override
    public AssociacaoStatusEnum toAssociacaoStatusEnum() {
        return AssociacaoStatusEnum.APROVADO;
    }

}
