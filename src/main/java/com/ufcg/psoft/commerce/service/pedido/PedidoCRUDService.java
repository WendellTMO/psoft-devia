package com.ufcg.psoft.commerce.service.pedido;

import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

import java.util.List;

public interface PedidoCRUDService {

    PedidoResponseDTO criar(Estabelecimento estabelecimento, Cliente cliente, PedidoPostPutRequestDTO pedidoPostPutRequestDTO);

    PedidoResponseDTO recuperar(Long id);

    PedidoResponseDTO recuperar(Long id, Long clienteId);

    List<PedidoResponseDTO> listar();

    List<PedidoResponseDTO> listar(Long clienteId);

    List<PedidoResponseDTO> listar(Long clienteId, PedidoStatusEnum status);

    PedidoResponseDTO alterar(Long id, PedidoPostPutRequestDTO pedidoPostPutRequestDTO);

    void remover(Long id);

    void removerTodosPorEstabelecimento(Long estabelecimentoId);

    void removerTodosPorCliente(Long clienteId);
}
