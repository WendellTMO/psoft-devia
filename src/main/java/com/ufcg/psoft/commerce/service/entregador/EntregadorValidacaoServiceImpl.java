package com.ufcg.psoft.commerce.service.entregador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;
import com.ufcg.psoft.commerce.service.ValidacaoAcessoService;

@Service
public class EntregadorValidacaoServiceImpl
        extends ValidacaoAcessoService<Entregador>
        implements EntregadorValidacaoService {

    @Autowired
    public EntregadorValidacaoServiceImpl(EntregadorRepository entregadorRepository) {
        super(entregadorRepository, Entregador::getCodigoAcesso, EntregadorNaoExisteException::new);
    }

    @Override
    public void validarExistenciaEntregador(Long id) {
        validarExistencia(id);
    }

    @Override
    public void validarEntregadorAutenticado(Long id, String codigoAcesso) {
        validarAutenticado(id, codigoAcesso);
    }

    @Override
    public Entregador recuperarEntregadorValidado(Long id, String codigoAcesso) {
        return recuperarAutenticado(id, codigoAcesso);
    }

}
