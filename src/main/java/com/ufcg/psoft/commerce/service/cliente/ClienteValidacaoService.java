package com.ufcg.psoft.commerce.service.cliente;

import com.ufcg.psoft.commerce.model.Cliente;
public interface ClienteValidacaoService {

    void validarExistenciaCliente(Long id);

    void validarClienteAutenticado(Long id, String codigoAcesso);

    Cliente recuperarClienteValidado(Long id, String codigoAcesso);
}