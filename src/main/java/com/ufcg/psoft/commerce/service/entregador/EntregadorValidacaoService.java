package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.model.Entregador;

public interface EntregadorValidacaoService {
    
    void validarExistenciaEntregador(Long id);

    void validarEntregadorAutenticado(Long id, String codigoAcesso);

    Entregador recuperarEntregadorValidado(Long id, String codigoAcesso);
}
