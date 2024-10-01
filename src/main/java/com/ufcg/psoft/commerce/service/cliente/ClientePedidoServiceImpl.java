package com.ufcg.psoft.commerce.service.cliente;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoPedidoService;
import com.ufcg.psoft.commerce.service.pedido.PedidoCRUDService;
import com.ufcg.psoft.commerce.service.pedido.PedidoProcessamentoService;

@Service
public class ClientePedidoServiceImpl implements ClientePedidoService {

    @Autowired
    private EstabelecimentoPedidoService estabelecimentoPedidoService;

    @Autowired
    private PedidoCRUDService pedidoCRUDService;

    @Autowired
    private PedidoProcessamentoService pedidoProcessamentoService;

    @Autowired
    private ClienteValidacaoService clienteValidacaoService;

    @Override
    public PedidoResponseDTO fazerPedido(Long id, String codigoAcesso, Long estabelecimentoId,
            PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Cliente cliente = clienteValidacaoService.recuperarClienteValidado(id, codigoAcesso);

        return estabelecimentoPedidoService.processarPedido(estabelecimentoId, cliente, pedidoPostPutRequestDTO);
    }

    @Override
    public PedidoResponseDTO confirmarPagamento(Long id, Long pedidoId, String codigoAcesso,
            PagamentoPatchRequestDTO pagamentoPatchRequestDTO) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        return pedidoProcessamentoService.processarPagamento(pedidoId, id, pagamentoPatchRequestDTO);
    }

    @Override
    public void cancelarPedido(Long id, Long pedidoId, String codigoAcesso) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        pedidoProcessamentoService.cancelarPedido(pedidoId);
    }

    @Override
    public PedidoResponseDTO confirmarRecebimento(Long id, Long pedidoId, String codigoAcesso) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        return pedidoProcessamentoService.confirmarRecebimento(pedidoId);
    }

    @Override
    public PedidoResponseDTO visualizarPedido(Long id, Long pedidoId, String codigoAcesso) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        return pedidoCRUDService.recuperar(pedidoId, id);
    }

    @Override
    public List<PedidoResponseDTO> visualizarHistoricoPedidos(Long id, String codigoAcesso,
            Optional<PedidoStatusEnum> status) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        return status.map(actualStatus -> pedidoCRUDService.listar(id, actualStatus))
                .orElseGet(() -> pedidoCRUDService.listar(id));
    }

}
