package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

import java.util.List;

public interface EstabelecimentoCRUDService {

    EstabelecimentoResponseDTO alterar(Long id, String codigoAcesso, EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);

    List<EstabelecimentoResponseDTO> listar();

    EstabelecimentoResponseDTO recuperar(Long id);

    EstabelecimentoResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO);
    
    void remover(Long id, String codigoAcesso);
    
    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, String codigoAcesso);

    List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, AssociacaoStatusEnum status, String codigoAcesso);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId);

    List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status);

    AssociacaoResponseDTO decidirStatusAssociacao(Long id, String codigoAcesso, Long associacaoId, AssociacaoPatchRequestDTO associacaoPutRequestDTO);

    AssociacaoResponseDTO criarAssociacao(AssociacaoPostRequestDTO associacaoPostPutRequestDTO, Entregador entregador);


}
