package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;

import java.util.List;

public interface EstabelecimentoCRUDService {

    EstabelecimentoResponseDTO alterar(Long id, String codigoAcesso, EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);

    List<EstabelecimentoResponseDTO> listar();

    EstabelecimentoResponseDTO recuperar(Long id);

    EstabelecimentoResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);
    
    void remover(Long id, String codigoAcesso);
    
    boolean estabelecimentoValido(Long id, String codigoAcesso);
}
