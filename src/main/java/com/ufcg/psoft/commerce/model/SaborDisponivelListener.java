package com.ufcg.psoft.commerce.model;

import com.ufcg.psoft.commerce.dto.sabor.SaborDisponivelEvent;

public interface SaborDisponivelListener{
    public void notificarSaborDisponivel(SaborDisponivelEvent evento);
}
