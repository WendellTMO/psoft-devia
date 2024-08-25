package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoExistenteException;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoInvalidaException;
import com.ufcg.psoft.commerce.exception.AssociacaoJaExisteException;
import com.ufcg.psoft.commerce.exception.AssociacaoNaoExisteException;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssociacaoServiceImpl implements AssociacaoService {

    @Autowired
    private AssociacaoRepository associacaoRepository;
    
    @Autowired
    ModelMapper modelMapper;

    @Override
    public AssociacaoResponseDTO criar(Entregador entregador, Estabelecimento estabelecimento) {
        if (associacaoRepository.findByEstabelecimentoIdAndEntregadorId(entregador.getId(), estabelecimento.getId()).isPresent()) {
            throw new AssociacaoJaExisteException();
        }

        Associacao associacao = Associacao.builder()
                .entregador(entregador)
                .estabelecimento(estabelecimento)
                .build();

        associacaoRepository.save(associacao);

        return modelMapper.map(associacao, AssociacaoResponseDTO.class);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId) {

        List<Associacao> associacoes = associacaoRepository.findByEstabelecimentoId(estabelecimentoId);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, AssociacaoStatusEnum status) {

        List<Associacao> associacoes = associacaoRepository.findByEstabelecimentoIdAndStatus(estabelecimentoId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId) {

        List<Associacao> associacoes = associacaoRepository.findByEntregadorId(entregadorId);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status) {

        List<Associacao> associacoes = associacaoRepository.findByEntregadorIdAndStatus(entregadorId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    @Override
    public AssociacaoResponseDTO decidirStatusAssociacao(Long associacaoId, AssociacaoPatchRequestDTO associacaoPatchRequestDTO){
        
        Associacao associacao = associacaoRepository.findById(associacaoId)
            .orElseThrow(AssociacaoNaoExisteException::new);

        Estabelecimento estabelecimento = associacao.getEstabelecimento();
        
        if (AssociacaoStatusEnum.EM_ANALISE.equals(associacaoPatchRequestDTO.getDecisao())) {
            throw new AssociacaoDecisaoInvalidaException();
        }

        if(!associacao.getStatus().equals(AssociacaoStatusEnum.EM_ANALISE)){
            throw new AssociacaoDecisaoExistenteException();
        }

        Entregador entregador = associacao.getEntregador();

        if (AssociacaoStatusEnum.APROVADO.equals(associacaoPatchRequestDTO.getDecisao())) {
            estabelecimento.addEntregador(entregador);
            associacao.setStatus(AssociacaoStatusEnum.APROVADO);
        }
        else if (AssociacaoStatusEnum.REPROVADO.equals(associacaoPatchRequestDTO.getDecisao())) {
            estabelecimento.removeEntregador(entregador);
            associacao.setStatus(AssociacaoStatusEnum.REPROVADO);
        }

        associacao = associacaoRepository.save(associacao);

        return modelMapper.map(associacao, AssociacaoResponseDTO.class);
    }

    @Override
    public void remover(Long estabelecimentoId) {
        List<Associacao> deletar = associacaoRepository.findByEstabelecimentoId(estabelecimentoId);

        associacaoRepository.deleteAllByEstabelecimentoId(estabelecimentoId);
    }
}
