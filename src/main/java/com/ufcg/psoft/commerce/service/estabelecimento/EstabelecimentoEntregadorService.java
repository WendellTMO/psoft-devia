package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.model.Entregador;

import java.util.List;

public interface EstabelecimentoEntregadorService {
        List<EntregadorResponseDTO> listarEntregadores(Long id, String codigoAcesso);

        void removerEntregador(Long id, String codigoAcesso, Entregador entregador);
}
