package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoDetailResponseDTO;

import java.util.List;

public interface EstabelecimentoCRUDService {

    EstabelecimentoDetailResponseDTO alterar(Long id, String codigoAcesso,
            EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);

    List<EstabelecimentoDetailResponseDTO> listar();

    EstabelecimentoDetailResponseDTO recuperar(Long id);

    EstabelecimentoDetailResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);

    void remover(Long id, String codigoAcesso);
}
