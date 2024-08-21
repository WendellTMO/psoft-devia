package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;
import java.util.Set;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorService;

import jakarta.transaction.Transactional;

@Service
public class EstabelecimentoEntregadorServiceImpl implements EstabelecimentoEntregadorService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private EntregadorService entregadorService;

    @Override
    public EntregadorResponseDTO recuperarEntregador(Long id, String codigoAcesso, Long entregadorId) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return entregadorService.recuperar(entregadorId, id);
    }

    @Override
    public List<EntregadorResponseDTO> listarEntregadores(Long id, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return entregadorService.recuperarPorEstabelecimentoId(id);
    }

    @Override
    @Transactional
    public List<EntregadorResponseDTO> adicionarEntregador(Long id, String codigoAcesso, Entregador entregador) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        estabelecimento.addEntregador(entregador);
        estabelecimentoRepository.save(estabelecimento);

        return entregadorService.recuperarPorEstabelecimentoId(id);
    }

    @Override
    // TODO: Should return a List?
    public void removerEntregador(Long id, String codigoAcesso, Entregador entregador) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        estabelecimento.removeEntregador(entregador);
        estabelecimentoRepository.save(estabelecimento);
    }

    @Override
    public EntregadorResponseDTO alterarEntregador(Long id, String codigoAcesso, Long entregadorId,
            EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return entregadorService.alterar(entregadorId, entregadorPostPutRequestDTO);
    }

}
