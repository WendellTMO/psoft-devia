package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;

public interface AssociacaoService {
    AssociacaoResponseDTO createAssociacao(AssociacaoPostRequestDTO associacaoPostPutRequestDTO, String codigoAcesso);
}
