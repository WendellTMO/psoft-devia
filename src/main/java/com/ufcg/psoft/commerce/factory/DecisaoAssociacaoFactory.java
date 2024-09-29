package com.ufcg.psoft.commerce.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.strategy.DecisaoAssociacaoStrategy;

@Component
public class DecisaoAssociacaoFactory {
    private static final Map<AssociacaoStatusEnum, DecisaoAssociacaoStrategy> decisaoAssociacaoCommands = new HashMap<>();

    @Autowired
    private DecisaoAssociacaoFactory(List<DecisaoAssociacaoStrategy> decisaoAssociacaoCommandsList) {
        decisaoAssociacaoCommandsList
                .forEach((decisaoAssociacaoCommand) -> decisaoAssociacaoCommands
                        .put(decisaoAssociacaoCommand.toAssociacaoStatusEnum(), decisaoAssociacaoCommand));
    }

    public static DecisaoAssociacaoStrategy getDecisao(AssociacaoStatusEnum associacaoStatus) {
        return decisaoAssociacaoCommands.get(associacaoStatus);
    }
}
