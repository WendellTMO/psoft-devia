package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;

@Service
public class EstabelecimentoAssociacaoServiceImpl implements EstabelecimentoAssociacaoService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private AssociacaoService associacaoService;

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return associacaoService.listarAssociacoesEstabelecimento(estabelecimentoId);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso,
            AssociacaoStatusEnum status) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return associacaoService.listarAssociacoesEstabelecimento(estabelecimentoId, status);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso,
            Optional<AssociacaoStatusEnum> status) {
        return status
                .map(actualStatus -> listarAssociacoesEstabelecimento(estabelecimentoId, codigoAcesso, actualStatus))
                .orElseGet(() -> listarAssociacoesEstabelecimento(estabelecimentoId, codigoAcesso));
    }

    @Override
    public AssociacaoResponseDTO criarAssociacao(AssociacaoPostRequestDTO associacaoPostPutRequestDTO,
            Entregador entregador) {
        Long estabelecimentoId = associacaoPostPutRequestDTO.getEstabelecimentoId();

        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        return associacaoService.criar(entregador, estabelecimento);
    }

    @Override
    public AssociacaoResponseDTO alterarStatusAssociacao(Long id, String codigoAcesso, Long associacaoId,
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return associacaoService.decidirStatusAssociacao(associacaoId, associacaoPatchRequestDTO);
    }

}
