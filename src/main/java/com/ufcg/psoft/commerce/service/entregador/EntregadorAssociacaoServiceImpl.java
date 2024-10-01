package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPatchRequestDTO;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoAssociacaoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EntregadorAssociacaoServiceImpl implements EntregadorAssociacaoService {

    @Autowired
    private EntregadorRepository entregadorRepository;

    @Autowired
    private EstabelecimentoAssociacaoService estabelecimentoService;

    @Autowired
    private AssociacaoService associacaoService;

    @Autowired
    private EntregadorValidacaoService entregadorValidacaoService;

    @Override
    public AssociacaoResponseDTO requisitarAssociacao(String codigoAcesso,
            AssociacaoPostRequestDTO associacaoPostRequestDTO) {
        Long entregadorId = associacaoPostRequestDTO.getEntregadorId();

        Entregador entregador = entregadorValidacaoService.recuperarEntregadorValidado(entregadorId, codigoAcesso);

        return estabelecimentoService.criarAssociacao(associacaoPostRequestDTO, entregador);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso) {
        entregadorValidacaoService.validarEntregadorAutenticado(entregadorId, codigoAcesso);

        return associacaoService.listarAssociacoesEntregador(entregadorId);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso,
            AssociacaoStatusEnum status) {
        entregadorValidacaoService.validarEntregadorAutenticado(entregadorId, codigoAcesso);

        return associacaoService.listarAssociacoesEntregador(entregadorId, status);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso,
            Optional<AssociacaoStatusEnum> status) {
        return status.map(actualStatus -> listarAssociacoesEntregador(entregadorId, codigoAcesso, actualStatus))
                .orElseGet(() -> listarAssociacoesEntregador(entregadorId, codigoAcesso));
    }

    @Override
    public AssociacaoResponseDTO alterarDisponibilidade(Long id, Long estabelecimentoId, String codigoAcesso,
            EntregadorPatchRequestDTO entregadorPatchRequestDTO) {
        entregadorValidacaoService.validarEntregadorAutenticado(id, codigoAcesso);

        return associacaoService.alterarDisponibilidadeEntregador(id, estabelecimentoId, entregadorPatchRequestDTO.getEntregadorStatus());
    }

    @Override
    public boolean existeAssociacao(Long id, Long estabelecimentoId) {
        return entregadorRepository.existsByIdAndEstabelecimentosId(id, estabelecimentoId);
    }

}
