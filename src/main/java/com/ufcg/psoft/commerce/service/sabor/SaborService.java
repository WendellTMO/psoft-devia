package com.ufcg.psoft.commerce.service.sabor;

import java.util.Set;

import org.springframework.stereotype.Service;

import java.util.Optional;

import com.ufcg.psoft.commerce.dto.sabor.SaborRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.TipoSabor;

@Service
public interface SaborService {
    SaborResponseDTO alterar(Long id, SaborRequestDTO saborRequestDTO);

    SaborResponseDTO criar(SaborRequestDTO entregadorPostPutRequestDTO);

    void remover(Long id);

    Set<SaborResponseDTO> getSaboresByEstabelecimentoId(Long estabelecimentoId);

    Set<SaborResponseDTO> getSaboresByEstabelecimentoIdAndTipo(Long estabelecimentoId, TipoSabor tipoSabor);

    Optional<SaborResponseDTO> getSaborByIdAndEstabelecimentoId(Long id, Long EstabelecimentoId);
}
