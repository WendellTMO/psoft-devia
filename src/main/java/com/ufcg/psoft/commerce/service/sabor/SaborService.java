package com.ufcg.psoft.commerce.service.sabor;

import java.util.Set;

import org.springframework.stereotype.Service;

import java.util.Optional;

import com.ufcg.psoft.commerce.dto.sabor.SaborPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

@Service
public interface SaborService {
    SaborResponseDTO alterar(Long id, SaborPostPutRequestDTO saborRequestDTO);

    SaborResponseDTO criar(SaborPostPutRequestDTO entregadorPostPutRequestDTO);

    void remover(Long id);

    Set<SaborResponseDTO> getSabores(Long estabelecimentoId);

    Set<SaborResponseDTO> getSabores(Long estabelecimentoId, TipoSaborEnum tipoSabor);

    Set<SaborResponseDTO> getSabores(Long estabelecimentoId, Boolean disponivel);

    Optional<SaborResponseDTO> getSabor(Long id, Long EstabelecimentoId);
}
