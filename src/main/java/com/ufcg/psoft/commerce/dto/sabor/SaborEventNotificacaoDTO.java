package com.ufcg.psoft.commerce.dto.sabor;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import lombok.Builder;

@Builder
public class SaborEventNotificacaoDTO {
    @JsonProperty("mensagem")
    @NotNull(message = "Mensagem obrigatoria")
    private String mensagem;

    public String getMensagem(){
        return this.mensagem;
    }
}
