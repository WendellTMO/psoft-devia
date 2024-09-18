package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;

public interface EstabelecimentoPedidoService {

    PedidoResponseDTO processarPedido(Long id, Cliente cliente, PedidoPostPutRequestDTO pedidoPostPutRequestDTO);

    PedidoResponseDTO deixarPedidoPronto(Long id, Long pedidoId, String codigoAcesso);

    PedidoResponseDTO enviarPedido(Long id, Long pedidoId, Long entregadorId, String codigoAcesso);
}