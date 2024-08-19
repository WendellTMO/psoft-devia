package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;

import java.util.List;

public interface EstabelecimentoService {

    EstabelecimentoResponseDTO alterar(Long id, String codigoAcesso, EstabelecimentoPostPatchRequestDTO estabelecimentoPostPatchRequestDTO);

    List<EstabelecimentoResponseDTO> listar();

    EstabelecimentoResponseDTO recuperar(Long id);

    EstabelecimentoResponseDTO criar(EstabelecimentoPostPatchRequestDTO estabelecimentoPostPutRequestDTO);

    void remover(Long id, String codigoAcesso);

    SaborResponseDTO recuperarSabor(Long id, String codigoAcesso, Long idSabor);

    List<SaborResponseDTO> listarSabores(Long id, String codigoAcesso);

    EstabelecimentoResponseDTO adicionarSabor(Long id, String codigoAcesso, SaborPostPutRequestDTO saborPostPutRequestDTO);

    void removerSabor(Long id, String codigoAcesso, Long idSabor);

    EstabelecimentoResponseDTO alterarSabor(Long id, String codigoAcesso, Long idSabor, SaborPostPutRequestDTO saborPostPutRequestDTO);
}
