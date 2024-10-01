package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;

import java.util.List;

public interface AssociacaoService {
    AssociacaoResponseDTO criar(Entregador entregador, Estabelecimento estabelecimento);

    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId);

    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, AssociacaoStatusEnum status);

    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, EntregadorStatusEnum status);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status);

    AssociacaoResponseDTO decidirStatusAssociacao(Long associacaoId, AssociacaoPatchRequestDTO associacaoPutRequestDTO);

    void removerTodosPorEstabelecimento(Long estabelecimentoId);

    AssociacaoResponseDTO alterarDisponibilidadeEntregador(Long entregadorId, Long estabelecimentoId, EntregadorStatusEnum status);
}
