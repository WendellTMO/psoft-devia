package com.ufcg.psoft.commerce.model.strategy;

import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

@Component
public class RejeitarAssociacaoStrategy implements DecisaoAssociacaoStrategy {

    @Override
    public void decidir(Estabelecimento estabelecimento, Entregador entregador, Associacao associacao) {
        associacao.setAssociacaoStatus(AssociacaoStatusEnum.REPROVADO);
        estabelecimento.removeEntregador(entregador);
    }

    @Override
    public AssociacaoStatusEnum toAssociacaoStatusEnum() {
        return AssociacaoStatusEnum.REPROVADO;
    }

}
