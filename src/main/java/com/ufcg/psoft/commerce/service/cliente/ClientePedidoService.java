package com.ufcg.psoft.commerce.service.cliente;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;

import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import java.util.Optional;
import java.util.List;

public interface ClientePedidoService {

    PedidoResponseDTO fazerPedido(Long id, String codigoAcesso, Long estabelecimentoId,
            PedidoPostPutRequestDTO pedidoPostPutRequestDTO);

    PedidoResponseDTO confirmarPagamento(Long id, Long pedidoId, String codigoAcesso,
            PagamentoPatchRequestDTO pagamentoPatchRequestDTO);

    void cancelarPedido(Long id, Long pedidoId, String codigoAcesso);

    PedidoResponseDTO confirmarRecebimento(Long id, Long pedidoId, String codigoAcesso);

    PedidoResponseDTO visualizarPedido(Long id, Long pedidoId, String codigoAcesso);

    List<PedidoResponseDTO> visualizarHistoricoPedidos(Long id, String codigoAcesso,
            Optional<PedidoStatusEnum> status);
}
