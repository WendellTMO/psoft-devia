package com.ufcg.psoft.commerce.service.cliente;

public interface ClienteValidacaoService {

    void validarExistenciaCliente(Long id);

    void validarClienteAutenticado(Long id, String codigoAcesso);

}
