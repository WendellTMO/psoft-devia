package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;

public interface EntregadorPedidoService {
    PedidoResponseDTO iniciarEntrega(Long entregadorId, Long pedidoId);
}
