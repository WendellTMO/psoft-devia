package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.AssociacaoDecisaoEnum;

import java.util.List;

public interface EstabelecimentoService {

    EstabelecimentoResponseDTO alterar(Long id, String codigoAcesso, EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);

    List<EstabelecimentoResponseDTO> listar();

    EstabelecimentoResponseDTO recuperar(Long id);

    EstabelecimentoResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);

    void remover(Long id, String codigoAcesso);

    SaborResponseDTO recuperarSabor(Long id, String codigoAcesso, Long idSabor);

    List<SaborResponseDTO> listarSabores(Long id, String codigoAcesso);

    SaborResponseDTO adicionarSabor(Long id, String codigoAcesso, SaborPostRequestDTO saborPostRequestDTO);

    void removerSabor(Long id, String codigoAcesso, Long idSabor);

    SaborResponseDTO alterarSabor(Long id, String codigoAcesso, Long idSabor, SaborPutRequestDTO saborPutRequestDTO);
}
