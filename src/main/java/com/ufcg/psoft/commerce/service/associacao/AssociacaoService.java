package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.model.enums.AssociacaoDecisaoEnum;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

import java.util.List;

public interface AssociacaoService {
    AssociacaoResponseDTO createAssociacao(AssociacaoPostRequestDTO associacaoPostPutRequestDTO);

    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso);

    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, AssociacaoStatusEnum status, String codigoAcesso);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status, String codigoAcesso);

    AssociacaoResponseDTO decidirStatusAssociacao(AssociacaoPatchRequestDTO associacaoPutRequestDTO, AssociacaoDecisaoEnum decisao);
}
