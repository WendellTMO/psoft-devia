package com.ufcg.psoft.commerce.service.cliente;

import com.ufcg.psoft.commerce.dto.cliente.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteListResponseDTO;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;

import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import java.util.Optional;
import java.util.List;

public interface ClienteService {

    ClienteDetailResponseDTO alterar(Long id, String codigoAcesso, ClientePostPutRequestDTO clientePostPutRequestDTO);

    List<ClienteListResponseDTO> listar();

    ClienteDetailResponseDTO recuperar(Long id);

    ClienteDetailResponseDTO criar(ClientePostPutRequestDTO clientePostPutRequestDTO);

    void remover(Long id, String codigoAcesso);

    PedidoResponseDTO fazerPedido(Long id, String codigoAcesso, Long estabelecimentoId,
            PedidoPostPutRequestDTO pedidoPostPutRequestDTO);

    PedidoResponseDTO confirmarPagamento(Long id, Long pedidoId, String codigoAcesso,
            PagamentoPatchRequestDTO pagamentoPatchRequestDTO);

    SaborResponseDTO demonstrarInteresseSabor(Long id, Long saborId, String codigoAcesso);

    List<SaborResponseDTO> visualizarCardapio(Long idEstabelecimento, Optional<TipoSaborEnum> tipo);

    List<SaborResponseDTO> visualizarInteressesSabor(Long id, String codigoAcesso);

    void cancelarPedido(Long id, Long pedidoId, String codigoAcesso);

    PedidoResponseDTO confirmarRecebimento(Long id, Long pedidoId, String codigoAcesso);

    PedidoResponseDTO visualizarPedido(Long id, Long pedidoId, String codigoAcesso);

    List<PedidoResponseDTO> visualizarHistoricoPedidos(Long id, String codigoAcesso,
            Optional<PedidoStatusEnum> status);
}
