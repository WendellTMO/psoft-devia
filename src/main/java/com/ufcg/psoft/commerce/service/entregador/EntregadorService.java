package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

import java.util.List;

public interface EntregadorService {

    EntregadorResponseDTO alterar(Long id, EntregadorPostPutRequestDTO entregadorPostPutRequestDTO);

    List<EntregadorResponseDTO> listar();

    EntregadorResponseDTO recuperar(Long id);

    EntregadorResponseDTO recuperar(Long id, Long estabelecimentoId);

    List<EntregadorResponseDTO> recuperarPorEstabelecimentoId(Long estabelecimentoId);

    EntregadorResponseDTO criar(EntregadorPostPutRequestDTO entregadorPostPutRequestDTO);

    void remover(Long id, String codigoAcesso);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status, String codigoAcesso);

    AssociacaoResponseDTO requisitarAssociacao(AssociacaoPostRequestDTO associacaoPostPutRequestDTO);

}
