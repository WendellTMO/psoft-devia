package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;

import java.util.List;

public interface EntregadorCRUDService {

    EntregadorResponseDTO criar(EntregadorPostPutRequestDTO entregadorPostPutRequestDTO);

    EntregadorResponseDTO recuperar(Long id);

    EntregadorResponseDTO recuperar(Long id, Long estabelecimentoId);

    List<EntregadorResponseDTO> listar();

    List<EntregadorResponseDTO> listarPorEstabelecimentoId(Long estabelecimentoId);

    EntregadorResponseDTO alterar(Long id, String codigoAcesso,
            EntregadorPostPutRequestDTO entregadorPostPutRequestDTO);

    void remover(Long id, String codigoAcesso);
}
