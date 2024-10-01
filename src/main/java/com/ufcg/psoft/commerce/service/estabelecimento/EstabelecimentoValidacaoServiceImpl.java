package com.ufcg.psoft.commerce.service.estabelecimento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;

@Service
public class EstabelecimentoValidacaoServiceImpl implements EstabelecimentoValidacaoService {
    
    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Override
    public void validarExistenciaEstabelecimento(Long id) {
        if (!estabelecimentoRepository.existsById(id))
            throw new EstabelecimentoNaoExisteException();
    }

    @Override
    public void validarEstabelecimentoAutenticado(Long id, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
    }

    @Override
    public Estabelecimento recuperarEstabelecimentoValidado(Long id, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return estabelecimento;
    }
}
