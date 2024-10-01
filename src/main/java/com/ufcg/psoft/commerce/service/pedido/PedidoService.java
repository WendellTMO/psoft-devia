package com.ufcg.psoft.commerce.service.pedido;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

import java.util.List;

public interface PedidoService {

    PedidoResponseDTO alterar(Long id, PedidoPostPutRequestDTO pedidoPostPutRequestDTO);

    PedidoResponseDTO atribuirEntregador(Long id, Entregador entregador);

    List<PedidoResponseDTO> listar();

    List<PedidoResponseDTO> listar(Long clienteId, PedidoStatusEnum actualStatus);

    List<PedidoResponseDTO> listar(Long clienteId);

    PedidoResponseDTO recuperar(Long id);

    PedidoResponseDTO recuperar(Long id, Long clienteId);

    PedidoResponseDTO criar(Estabelecimento estabelecimento, Cliente cliente, PedidoPostPutRequestDTO pedidoPostPutRequestDTO);

    void remover(Long id);

    void removerTodosPorEstabelecimento(Long estabelecimentoId);

    void removerTodosPorCliente(Long clienteId);

    PedidoResponseDTO processarPagamento(Long clienteId, Long pedidoId, PagamentoPatchRequestDTO pagamentoPatchRequestDTO);

    void cancelarPedido(Long id);

    PedidoResponseDTO deixarPedidoPronto(Long id);

    PedidoResponseDTO confirmarRecebimento(Long id);

    PedidoResponseDTO enviarPedido(Long id);

    void notificarPedidoNaoPodeSerEntregue(Long pedidoId);
}
