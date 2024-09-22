package com.ufcg.psoft.commerce.model.command;

import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

@Component
public class AprovarCommand implements StatusAssociacaoCommand {

    @Override
    public void decidir(Estabelecimento estabelecimento, Entregador entregador, Associacao associacao) {
        associacao.setStatus(AssociacaoStatusEnum.APROVADO);
        estabelecimento.addEntregador(entregador);
    }

    @Override
    public AssociacaoStatusEnum toAssociacaoStatusEnum() {
        return AssociacaoStatusEnum.APROVADO;
    }

}
