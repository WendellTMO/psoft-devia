package com.ufcg.psoft.commerce.model;

import com.ufcg.psoft.commerce.dto.sabor.SaborDisponivelEventDTO;


public class SaborDisponivelListener extends Listener{

    public void notificar(SaborDisponivelEventDTO evento) {
        String mensagem = "[Notificacao enviada para cliente '" + evento.getClienteNome() + "' (id: " + evento.getClienteId() + ")]" 
        +": O sabor '" + evento.getSaborNome() + "'' esta disponivel no estabelecimento '" +evento.getEstabelecimentoNome()+ "'!";
        
        System.out.println(mensagem);
    }
}
