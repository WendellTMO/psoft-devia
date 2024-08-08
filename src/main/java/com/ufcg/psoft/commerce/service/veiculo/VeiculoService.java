package com.ufcg.psoft.commerce.service.veiculo;

import com.ufcg.psoft.commerce.dto.veiculo.*;

public interface VeiculoService {
    
    VeiculoResponseDTO alterar(Long id, VeiculoPostPutRequestDTO VeiculoPostPutRequestDTO);

    VeiculoResponseDTO recuperar(Long id);

    VeiculoResponseDTO criar(VeiculoPostPutRequestDTO VeiculoPostPutRequestDTO);

    void remover(Long id);
}
