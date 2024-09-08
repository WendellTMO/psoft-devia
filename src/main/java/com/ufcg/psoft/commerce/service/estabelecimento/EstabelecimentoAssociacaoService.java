package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

import java.util.List;
import java.util.Optional;

public interface EstabelecimentoAssociacaoService {

    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso,
            Optional<AssociacaoStatusEnum> status);

    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso);

    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso,
            AssociacaoStatusEnum status);

    AssociacaoResponseDTO alterarStatusAssociacao(Long id, String codigoAcesso, Long associacaoId,
            AssociacaoPatchRequestDTO associacaoPutRequestDTO);

    AssociacaoResponseDTO criarAssociacao(AssociacaoPostRequestDTO associacaoPostPutRequestDTO, Entregador entregador);
}