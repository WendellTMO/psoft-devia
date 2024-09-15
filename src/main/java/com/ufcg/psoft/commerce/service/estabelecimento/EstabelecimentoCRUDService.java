package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoListResponseDTO;

import java.util.List;

public interface EstabelecimentoCRUDService {

    EstabelecimentoDetailResponseDTO alterar(Long id,
            EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);

    List<EstabelecimentoListResponseDTO> listar();

    EstabelecimentoDetailResponseDTO recuperar(Long id);

    EstabelecimentoDetailResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);

    void remover(Long id);
}
