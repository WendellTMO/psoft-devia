package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;

import java.util.List;

public interface EntregadorService {

    EntregadorResponseDTO alterar(Long id, EntregadorPostPutRequestDTO entregadorPostPutRequestDTO);

    List<EntregadorResponseDTO> listar();

    EntregadorResponseDTO recuperar(Long id);

    EntregadorResponseDTO recuperar(Long id, Long estabelecimentoId);

    EntregadorResponseDTO recuperar(Long id, String codigoAcesso);

    List<EntregadorResponseDTO> recuperarPorEstabelecimentoId(Long estabelecimentoId);

    EntregadorResponseDTO criar(EntregadorPostPutRequestDTO entregadorPostPutRequestDTO);

    void remover(Long id, String codigoAcesso);

    boolean entregadorValido(Long id, String codigoAcesso);
}
