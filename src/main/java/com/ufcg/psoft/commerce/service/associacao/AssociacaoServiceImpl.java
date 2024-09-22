package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPatchRequestDTO;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoExistenteException;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoInvalidaException;
import com.ufcg.psoft.commerce.exception.AssociacaoJaExisteException;
import com.ufcg.psoft.commerce.exception.AssociacaoNaoExisteException;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;

import com.ufcg.psoft.commerce.service.entregador.EntregadorService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssociacaoServiceImpl implements AssociacaoService {

    @Autowired
    private AssociacaoRepository associacaoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    @Lazy
    private EntregadorService entregadorService;

    @Override
    public AssociacaoResponseDTO criar(Entregador entregador, Estabelecimento estabelecimento) {
        if (associacaoRepository.existsByEstabelecimentoIdAndEntregadorId(estabelecimento.getId(), entregador.getId())) {
            throw new AssociacaoJaExisteException();
        }

        Associacao associacao = Associacao.builder()
                .entregador(entregador)
                .estabelecimento(estabelecimento)
                .build();

        return modelMapper.map(associacaoRepository.save(associacao), AssociacaoResponseDTO.class);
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

        if (AssociacaoStatusEnum.EM_ANALISE.equals(associacaoPatchRequestDTO.getStatus())) {
            throw new AssociacaoDecisaoInvalidaException();
        }

        if(!associacao.getStatus().equals(AssociacaoStatusEnum.EM_ANALISE)){
            throw new AssociacaoDecisaoExistenteException();
        }

        Entregador entregador = associacao.getEntregador();

        if (AssociacaoStatusEnum.APROVADO.equals(associacaoPatchRequestDTO.getStatus())) {
            estabelecimento.addEntregador(entregador);
            associacao.setStatus(AssociacaoStatusEnum.APROVADO);
            entregadorService.alterarDisponibilidade(entregador.getId(), entregador.getCodigoAcesso(), EntregadorPatchRequestDTO.builder().status(EntregadorStatusEnum.DESCANSO).build());
        }
        else if (AssociacaoStatusEnum.REPROVADO.equals(associacaoPatchRequestDTO.getStatus())) {
            estabelecimento.removeEntregador(entregador);
            associacao.setStatus(AssociacaoStatusEnum.REPROVADO);
        }

        return modelMapper.map(associacaoRepository.save(associacao), AssociacaoResponseDTO.class);
    }

    @Override
    public void remover(Long estabelecimentoId) {
        associacaoRepository.deleteAllByEstabelecimentoId(estabelecimentoId);
    }
}
