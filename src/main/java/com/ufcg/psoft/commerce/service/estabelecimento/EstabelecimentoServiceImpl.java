package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoInvalida;
import com.ufcg.psoft.commerce.exception.AssociacaoJaExisteException;
import com.ufcg.psoft.commerce.exception.AssociacaoNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

import jakarta.transaction.Transactional;

@Service
public class EstabelecimentoServiceImpl implements EstabelecimentoCRUDService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private AssociacaoService associacaoService;

    @Autowired
    private SaborService saborService;

    @Override
    public EstabelecimentoResponseDTO alterar(Long id, String codigoAcesso,
            EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso))
            throw new CodigoDeAcessoInvalidoException();

        modelMapper.map(estabelecimentoPostPutRequestDTO, estabelecimento);
        estabelecimentoRepository.save(estabelecimento);

        return new EstabelecimentoResponseDTO(estabelecimento, saborService.getSabores(estabelecimento.getId()));
    }

    @Override
    public EstabelecimentoResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        Estabelecimento estabelecimento = modelMapper.map(estabelecimentoPostPutRequestDTO, Estabelecimento.class);

        estabelecimento = estabelecimentoRepository.save(estabelecimento);

        return new EstabelecimentoResponseDTO(estabelecimento, saborService.getSabores(estabelecimento.getId()));
    }

    @Override
    @Transactional
    public void remover(Long id, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
        .orElseThrow(EstabelecimentoNaoExisteException::new);
        
        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        saborService.removerPorEstabelecimento(estabelecimento.getId());
        
        associacaoService.remover(estabelecimento.getId());

        estabelecimentoRepository.delete(estabelecimento);
    }

    @Override
    public List<EstabelecimentoResponseDTO> listar() {
        List<Estabelecimento> estabelecimentos = estabelecimentoRepository.findAll();

        List<EstabelecimentoResponseDTO> estabelecimentosDTO = estabelecimentos.stream()
                .map(estabelecimento -> new EstabelecimentoResponseDTO(estabelecimento,
                        saborService.getSabores(estabelecimento.getId())))
                .collect(Collectors.toList());
        return estabelecimentosDTO;
    }

    @Override
    public EstabelecimentoResponseDTO recuperar(Long id) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        return new EstabelecimentoResponseDTO(estabelecimento, saborService.getSabores(id));
    }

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
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, AssociacaoStatusEnum status, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(EstabelecimentoNaoExisteException::new);
        
        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }    

        return associacaoService.listarAssociacoesEntregador(estabelecimentoId, status);
    }

    @Override
    public AssociacaoResponseDTO criarAssociacao(AssociacaoPostRequestDTO associacaoPostPutRequestDTO, Entregador entregador) {
        Long estabelecimentoId = associacaoPostPutRequestDTO.getEstabelecimentoId();
        
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
            .orElseThrow(EstabelecimentoNaoExisteException::new);
        
        return associacaoService.criarAssociacao(associacaoPostPutRequestDTO, entregador, estabelecimento);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId) {
        return associacaoService.listarAssociacoesEntregador(entregadorId);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status) {
        return associacaoService.listarAssociacoesEntregador(entregadorId);
    }

    @Override
    public AssociacaoResponseDTO decidirStatusAssociacao(AssociacaoPatchRequestDTO associacaoPatchRequestDTO, AssociacaoStatusEnum decisao){
        return associacaoService.decidirStatusAssociacao(associacaoPatchRequestDTO, decisao);
    }

}
