package com.ufcg.psoft.commerce.service.entregador;

public interface EntregadorValidacaoService {
    
    void validarExistenciaEntregador(Long id);

    void validarEntregadorAutenticado(Long id, String codigoAcesso);
}
