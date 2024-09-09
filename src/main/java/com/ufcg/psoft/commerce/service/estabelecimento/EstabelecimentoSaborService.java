package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import java.util.List;

public interface EstabelecimentoSaborService {

    SaborResponseDTO recuperarSabor(Long estabelecimentoId, String codigoAcesso, Long saborId);

    List<SaborResponseDTO> listarSabores(Long estabelecimentoId);

    List<SaborResponseDTO> listarSabores(Long estabelecimentoId, TipoSaborEnum tipo);

    SaborResponseDTO adicionarSabor(Long estabelecimentoId, String codigoAcesso,
            SaborPostRequestDTO saborPostRequestDTO);

    void removerSabor(Long estabelecimentoId, String codigoAcesso, Long saborId);

    SaborResponseDTO alterarSabor(Long estabelecimentoId, String codigoAcesso, Long saborId,
            SaborPutRequestDTO saborPutRequestDTO);
}
