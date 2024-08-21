package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoExistenteException;
import com.ufcg.psoft.commerce.exception.AssociacaoJaExisteException;
import com.ufcg.psoft.commerce.exception.AssociacaoNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoDecisaoEnum;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoCRUDService;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoEntregadorService;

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
    private EntregadorRepository entregadorRepository;
    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;
    @Autowired
    EstabelecimentoEntregadorService estabelecimentoEntregadorService;
    @Autowired
    EstabelecimentoCRUDService estabelecimentoCRUDService;

    @Override
    public AssociacaoResponseDTO criar(AssociacaoPostRequestDTO associacaoPostRequestDTO) {
        Long entregadorId = associacaoPostRequestDTO.getEntregadorId();
        Long estabelecimentoId = associacaoPostRequestDTO.getEstabelecimentoId();

        Entregador entregador = entregadorRepository.findById(entregadorId)
                .orElseThrow(EntregadorNaoExisteException::new);
        String codigoAcesso = associacaoPostRequestDTO.getCodigoAcesso();

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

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

    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        List<Associacao> associacoes = associacaoRepository.findByEstabelecimentoId(estabelecimentoId);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId,
            AssociacaoStatusEnum status, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        List<Associacao> associacoes = associacaoRepository.findByEstabelecimentoIdAndStatus(estabelecimentoId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso) {
        Entregador entregador = entregadorRepository.findById(entregadorId)
                .orElseThrow(EntregadorNaoExisteException::new);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        List<Associacao> associacoes = associacaoRepository.findByEntregadorId(entregadorId);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status,
            String codigoAcesso) {
        Entregador entregador = entregadorRepository.findById(entregadorId)
                .orElseThrow(EntregadorNaoExisteException::new);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        List<Associacao> associacoes = associacaoRepository.findByEntregadorIdAndStatus(entregadorId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    @Override
    @Transactional
    public AssociacaoResponseDTO decidirStatusAssociacao(Long idAssociacao, AssociacaoPatchRequestDTO associacaoPatchRequestDTO){
        
        Associacao associacao = associacaoRepository.findById(idAssociacao)
            .orElseThrow(AssociacaoNaoExisteException::new);

        Estabelecimento estabelecimento = associacao.getEstabelecimento();

        if(associacao.getStatus() != AssociacaoStatusEnum.EM_ANALISE){
            throw new AssociacaoDecisaoExistenteException();
        }

        if(!(estabelecimento.getCodigoAcesso().equals(associacaoPatchRequestDTO.getCodigoAcesso()))){
            throw new CodigoDeAcessoInvalidoException();
        }

        Entregador entregador = associacao.getEntregador();

        if (AssociacaoDecisaoEnum.APROVAR.equals(associacaoPatchRequestDTO.getDecisao())) {
            estabelecimento.addEntregador(entregador);
            associacao.setStatus(AssociacaoStatusEnum.APROVADO);
        }
        else if (AssociacaoDecisaoEnum.REPROVAR.equals(associacaoPatchRequestDTO.getDecisao())) {
            associacao.setStatus(AssociacaoStatusEnum.REPROVADO);
        }

        associacaoRepository.save(associacao);

        return modelMapper.map(associacao, AssociacaoResponseDTO.class);
    }
}
