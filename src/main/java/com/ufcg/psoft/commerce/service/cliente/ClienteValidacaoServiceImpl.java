package com.ufcg.psoft.commerce.service.cliente;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.exception.ClienteNaoExisteException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.service.ValidacaoAcessoService;

@Service
public class ClienteValidacaoServiceImpl
        extends ValidacaoAcessoService<Cliente>
        implements ClienteValidacaoService {

    @Autowired
    public ClienteValidacaoServiceImpl(ClienteRepository clienteRepository) {
        super(clienteRepository, Cliente::getCodigoAcesso, ClienteNaoExisteException::new);
    }

    @Override
    public void validarExistenciaCliente(Long id) {
        validarExistencia(id);
    }

    @Override
    public void validarClienteAutenticado(Long id, String codigoAcesso) {
        validarAutenticado(id, codigoAcesso);
    }

    @Override
    public Cliente recuperarClienteValidado(Long id, String codigoAcesso) {
        return recuperarAutenticado(id, codigoAcesso);
    }

}
