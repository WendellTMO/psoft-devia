package com.ufcg.psoft.commerce.service.sabor;

import java.util.Set;
import java.util.List;
import java.util.Optional;

import com.ufcg.psoft.commerce.dto.sabor.SaborRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSabor;

public interface SaborService {
    SaborResponseDTO alterar(Long id, SaborRequestDTO saborRequestDTO);

    SaborResponseDTO mudarDisponibilidade(Long id);

    SaborResponseDTO criar(SaborRequestDTO entregadorPostPutRequestDTO);

    void remover(Long id);

    Set<SaborResponseDTO> getSaboresByEstabelecimento(Long estabelecimentoId);

    Set<SaborResponseDTO> getSaboresByEstabelecimentoAndSabor(Long estabelecimentoId, TipoSabor tipoSabor);

    Optional<SaborResponseDTO> getSaborByIdAndEstabelecimento(Long id, Long idEstabelecimento);
}
