package com.ufcg.psoft.commerce.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ufcg.psoft.commerce.model.command.StatusAssociacaoCommand;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

@Component
public class StatusAssociacaoCommandFactory {
    private static final Map<AssociacaoStatusEnum, StatusAssociacaoCommand> decisaoAssociacaoCommands = new HashMap<>();

    @Autowired
    private StatusAssociacaoCommandFactory(List<StatusAssociacaoCommand> decisaoAssociacaoCommandsList) {
        decisaoAssociacaoCommandsList
                .forEach((decisaoAssociacaoCommand) -> decisaoAssociacaoCommands
                        .put(decisaoAssociacaoCommand.toAssociacaoStatusEnum(), decisaoAssociacaoCommand));
    }

    public static StatusAssociacaoCommand getCommand(AssociacaoStatusEnum associacaoStatus) {
        return decisaoAssociacaoCommands.get(associacaoStatus);
    }
}
