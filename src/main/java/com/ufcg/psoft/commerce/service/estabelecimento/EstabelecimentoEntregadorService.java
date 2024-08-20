package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.model.Entregador;

import java.util.List;

public interface EstabelecimentoEntregadorService {

    EntregadorResponseDTO recuperarEntregador(Long id, String codigoAcesso, Long idEntregador);

    List<EntregadorResponseDTO> listarEntregadores(Long id, String codigoAcesso);

    List<EntregadorResponseDTO> adicionarEntregador(Long id, String codigoAcesso,
            Entregador entregador);

    void removerEntregador(Long id, String codigoAcesso, Entregador entregador);

    EntregadorResponseDTO alterarEntregador(Long id, String codigoAcesso, Long idEntregador,
            EntregadorPostPutRequestDTO entregadorPostPutRequestDTO);
}
