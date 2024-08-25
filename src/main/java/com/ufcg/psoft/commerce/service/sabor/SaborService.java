package com.ufcg.psoft.commerce.service.sabor;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

@Service
public interface SaborService {

    SaborResponseDTO criar(Estabelecimento estabelecimento, SaborPostRequestDTO saborPostRequestDTO);

    SaborResponseDTO alterar(Long id, SaborPutRequestDTO saborPutRequestDTO);

    void remover(Long id);

    void removerPorEstabelecimento(Long id);

    Set<SaborResponseDTO> getSabores(Long estabelecimentoId);

    Set<SaborResponseDTO> getSabores(Long estabelecimentoId, boolean disponivel);

    Set<SaborResponseDTO> getSabores(Long estabelecimentoId, TipoSaborEnum tipoSabor);

    Set<SaborResponseDTO> getSabores(Long estabelecimentoId, Boolean disponivel);

    SaborResponseDTO getSabor(Long id, Long EstabelecimentoId);
}
