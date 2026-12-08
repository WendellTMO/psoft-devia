package com.ufcg.psoft.commerce.service.estabelecimento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.ValidacaoAcessoService;

@Service
public class EstabelecimentoValidacaoServiceImpl
        extends ValidacaoAcessoService<Estabelecimento>
        implements EstabelecimentoValidacaoService {

    @Autowired
    public EstabelecimentoValidacaoServiceImpl(EstabelecimentoRepository estabelecimentoRepository) {
        super(estabelecimentoRepository, Estabelecimento::getCodigoAcesso, EstabelecimentoNaoExisteException::new);
    }

    @Override
    public void validarExistenciaEstabelecimento(Long id) {
        validarExistencia(id);
    }

    @Override
    public void validarEstabelecimentoAutenticado(Long id, String codigoAcesso) {
        validarAutenticado(id, codigoAcesso);
    }

    @Override
    public Estabelecimento recuperarEstabelecimentoValidado(Long id, String codigoAcesso) {
        return recuperarAutenticado(id, codigoAcesso);
    }
}
