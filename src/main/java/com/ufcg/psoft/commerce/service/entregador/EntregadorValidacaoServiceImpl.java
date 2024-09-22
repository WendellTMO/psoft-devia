package com.ufcg.psoft.commerce.service.entregador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;

@Service
public class EntregadorValidacaoServiceImpl implements EntregadorValidacaoService {
    
    @Autowired
    private EntregadorRepository entregadorRepository;

    @Override
    public void validarExistenciaEntregador(Long id) {
        if (!entregadorRepository.existsById(id))
            throw new EntregadorNaoExisteException();
    }

    @Override
    public void validarEntregadorAutenticado(Long id, String codigoAcesso) {
        Entregador entregador = entregadorRepository.findById(id)
                .orElseThrow(EntregadorNaoExisteException::new);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
    }

    @Override
    public Entregador recuperarEntregadorValidado(Long id, String codigoAcesso) {
        Entregador entregador = entregadorRepository.findById(id)
                .orElseThrow(EntregadorNaoExisteException::new);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return entregador;
    }
    
}
