package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPatchRequestDTO;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

import java.util.List;
import java.util.Optional;

public interface EntregadorAssociacaoService {

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso,
            Optional<AssociacaoStatusEnum> status);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso,
            AssociacaoStatusEnum status);

    AssociacaoResponseDTO requisitarAssociacao(String codigoAcesso,
            AssociacaoPostRequestDTO associacaoPostPutRequestDTO);

    AssociacaoResponseDTO alterarDisponibilidade(Long id, Long estabelecimentoId, String codigoAcesso,
            EntregadorPatchRequestDTO entregadorPatchRequestDTO);

    boolean existeAssociacao(Long id, Long estabelecimentoId);
}
