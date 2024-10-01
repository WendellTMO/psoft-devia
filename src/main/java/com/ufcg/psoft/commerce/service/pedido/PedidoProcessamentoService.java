package com.ufcg.psoft.commerce.service.pedido;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Entregador;

public interface PedidoProcessamentoService {

    PedidoResponseDTO processarPagamento(Long pedidoId, Long clienteId, PagamentoPatchRequestDTO pagamentoPatchRequestDTO);

    void cancelarPedido(Long id);

    PedidoResponseDTO deixarPedidoPronto(Long id);

    PedidoResponseDTO confirmarRecebimento(Long id);

    PedidoResponseDTO enviarPedido(Long id, Entregador entregador);

    void notificarPedidoNaoPodeSerEntregue(Long pedidoId);
}
