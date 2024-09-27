package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;

public interface EstabelecimentoPedidoService {

    PedidoResponseDTO processarPedido(Long id, Cliente cliente, PedidoPostPutRequestDTO pedidoPostPutRequestDTO);

    PedidoResponseDTO finalizarPreparo(Long id, Long pedidoId, String codigoAcesso);

    PedidoResponseDTO colocarEmRota(Long entregadorId, Long pedidoId, Estabelecimento estabelecimento);
}