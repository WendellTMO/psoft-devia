package com.ufcg.psoft.commerce.model.strategy;

import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;

@Component
public class AprovarAssociacaoStrategy implements DecisaoAssociacaoStrategy {

    @Override
    public void decidir(Estabelecimento estabelecimento, Entregador entregador, Associacao associacao) {
        associacao.setAssociacaoStatus(AssociacaoStatusEnum.APROVADO);
        estabelecimento.addEntregador(entregador);
        associacao.setEntregadorStatus(EntregadorStatusEnum.DESCANSO);
    }

    @Override
    public AssociacaoStatusEnum toAssociacaoStatusEnum() {
        return AssociacaoStatusEnum.APROVADO;
    }

}
