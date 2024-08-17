package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostPutRequestDTO;

import java.util.List;

public interface EstabelecimentoService {
    
    EstabelecimentoResponseDTO adicionarSabor(Long id, String codigoAcesso, SaborPostPutRequestDTO saborPostPutRequestDTO);

    void removerSabor(Long id, String codigoAcesso, Long idSabor);

    EstabelecimentoResponseDTO alterarSabor(Long id, String codigoAcesso, Long idSabor, SaborPostPutRequestDTO saborPostPutRequestDTO);

    List<EstabelecimentoResponseDTO> listar();

    EstabelecimentoResponseDTO recuperar(Long id);

    EstabelecimentoResponseDTO criar(EstabelecimentoPostRequestDTO estabelecimentoPostPutRequestDTO);

    void remover(Long id, String codigoAcesso);
}
