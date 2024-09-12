package com.ufcg.psoft.commerce.model;

import com.ufcg.psoft.commerce.dto.sabor.SaborEventNotificacaoDTO;

import lombok.Builder;

@Builder
public class SaborNotificacaoDisponivel implements SaborNotificacao {
    private SaborEventNotificacaoDTO evento;

    @Override
    public void notificar() {
        System.out.println(evento.getMensagem());
    }
}
