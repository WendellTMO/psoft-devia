package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoInvalida;
import com.ufcg.psoft.commerce.exception.AssociacaoJaExisteException;
import com.ufcg.psoft.commerce.exception.AssociacaoNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorService;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoCRUDService;

import jakarta.transaction.Transactional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AssociacaoServiceImpl implements AssociacaoService {

    @Autowired
    AssociacaoRepository associacaoRepository;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    private EntregadorService entregadorService;
    @Autowired
    private EstabelecimentoCRUDService estabelecimentoService;

    @Override
    @Transactional
    public AssociacaoResponseDTO criar(AssociacaoPostRequestDTO associacaoPostRequestDTO) {
        Long entregadorId = associacaoPostRequestDTO.getEntregadorId();
        Long estabelecimentoId = associacaoPostRequestDTO.getEstabelecimentoId();
        Entregador entregador = modelMapper.map(entregadorService.recuperar(entregadorId, associacaoPostRequestDTO.getCodigoAcesso()), Entregador.class);
        Estabelecimento estabelecimento = modelMapper.map(estabelecimentoService.recuperar(estabelecimentoId), Estabelecimento.class);

        if (associacaoRepository.findByEstabelecimentoIdAndEntregadorId(entregadorId, estabelecimentoId).isPresent()) {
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
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso) {
        estabelecimentoService.estabelecimentoValido(estabelecimentoId, codigoAcesso);

        List<Associacao> associacoes = associacaoRepository.findByEstabelecimentoId(estabelecimentoId);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .collect(Collectors.toList());
    }

    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, AssociacaoStatusEnum status, String codigoAcesso) {
        estabelecimentoService.estabelecimentoValido(estabelecimentoId, codigoAcesso);

        List<Associacao> associacoes = associacaoRepository.findByEstabelecimentoIdAndStatus(estabelecimentoId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso) {
        entregadorService.entregadorValido(entregadorId, codigoAcesso);

        List<Associacao> associacoes = associacaoRepository.findByEntregadorId(entregadorId);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status, String codigoAcesso) {
        entregadorService.entregadorValido(entregadorId, codigoAcesso);

        List<Associacao> associacoes = associacaoRepository.findByEntregadorIdAndStatus(entregadorId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AssociacaoResponseDTO decidirStatusAssociacao(AssociacaoPatchRequestDTO associacaoPatchRequestDTO, AssociacaoStatusEnum decisao){
        
        Associacao associacao = associacaoRepository.findById(associacaoPatchRequestDTO.getId())
            .orElseThrow(AssociacaoNaoExisteException::new);

        Estabelecimento estabelecimento = associacao.getEstabelecimento();
        
        if (AssociacaoStatusEnum.EM_ANALISE.equals(decisao)) {
            throw new AssociacaoDecisaoInvalida();
        }

        if(!(estabelecimento.getCodigoAcesso().equals(associacaoPatchRequestDTO.getCodigoAcesso()))){
            throw new CodigoDeAcessoInvalidoException();
        }

        Entregador entregador = associacao.getEntregador();

        if (AssociacaoStatusEnum.APROVADO.equals(decisao)) {
            estabelecimento.addEntregador(entregador);
            associacao.setStatus(AssociacaoStatusEnum.APROVADO);
        }
        else if (AssociacaoStatusEnum.REPROVADO.equals(decisao)) {
            estabelecimento.removeEntregador(entregador);
            associacao.setStatus(AssociacaoStatusEnum.REPROVADO);
        }

        associacaoRepository.save(associacao);

        return modelMapper.map(associacao, AssociacaoResponseDTO.class);
    }
}
