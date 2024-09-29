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
    private static final Map<AssociacaoStatusEnum, DecisaoAssociacaoStrategy> decisaoAssociacaoStrategies = new HashMap<>();

    @Autowired
    private DecisaoAssociacaoFactory(List<DecisaoAssociacaoStrategy> decisaoAssociacaoStrategiesList) {
        decisaoAssociacaoStrategiesList
                .forEach((decisaoAssociacaoStrategy) -> decisaoAssociacaoStrategies
                        .put(decisaoAssociacaoStrategy.toAssociacaoStatusEnum(), decisaoAssociacaoStrategy));
    }

    public static DecisaoAssociacaoStrategy getDecisao(AssociacaoStatusEnum associacaoStatus) {
        return decisaoAssociacaoStrategies.get(associacaoStatus);
    }
}
