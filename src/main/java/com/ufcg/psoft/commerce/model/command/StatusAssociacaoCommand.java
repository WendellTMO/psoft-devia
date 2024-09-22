package com.ufcg.psoft.commerce.model.command;

import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

public interface StatusAssociacaoCommand {
    void decidir(Estabelecimento estabelecimento, Entregador entregador, Associacao associacao);

    AssociacaoStatusEnum toAssociacaoStatusEnum();
}
