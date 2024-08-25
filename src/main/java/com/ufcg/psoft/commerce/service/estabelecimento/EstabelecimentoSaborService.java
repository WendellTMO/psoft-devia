package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import java.util.List;

public interface EstabelecimentoSaborService {

    SaborResponseDTO recuperarSabor(Long id, String codigoAcesso, Long saborId);

    List<SaborResponseDTO> listarSabores(Long id, String codigoAcesso);

    List<SaborResponseDTO> listarSaboresPorTipo(Long id, TipoSaborEnum tipo, String codigoAcesso);

    SaborResponseDTO adicionarSabor(Long id, String codigoAcesso, SaborPostRequestDTO saborPostRequestDTO);

    void removerSabor(Long id, String codigoAcesso, Long saborId);

    SaborResponseDTO alterarSabor(Long id, String codigoAcesso, Long saborId, SaborPutRequestDTO saborPutRequestDTO);
}
