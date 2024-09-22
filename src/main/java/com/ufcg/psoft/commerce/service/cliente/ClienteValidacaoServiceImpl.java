package com.ufcg.psoft.commerce.service.cliente;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.exception.ClienteNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.repository.ClienteRepository;

@Service
public class ClienteValidacaoServiceImpl implements ClienteValidacaoService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Override
    public void validarExistenciaCliente(Long id) {
        if (!clienteRepository.existsById(id))
            throw new ClienteNaoExisteException();
    }

    @Override
    public void validarClienteAutenticado(Long id, String codigoAcesso) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(ClienteNaoExisteException::new);

        if (!cliente.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
    }

    @Override
    public Cliente recuperarClienteValidado(Long id, String codigoAcesso){
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(ClienteNaoExisteException::new);
        
        if (!cliente.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return cliente;
    }
    
}
