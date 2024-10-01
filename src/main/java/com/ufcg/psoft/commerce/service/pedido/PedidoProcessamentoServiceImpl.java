package com.ufcg.psoft.commerce.service.pedido;

import com.ufcg.psoft.commerce.exception.*;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Pagamento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.repository.PedidoRepository;

@Service
public class PedidoProcessamentoServiceImpl implements PedidoProcessamentoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public PedidoResponseDTO processarPagamento(Long pedidoId, Long clienteId,
            PagamentoPatchRequestDTO pagamentoPatchRequestDTO) {
        Pedido pedido = pedidoRepository.findByIdAndClienteId(pedidoId, clienteId)
                .orElseThrow(ClienteNaoCriouPedidoException::new);

        if (pedido.getPagamento() != null) {
            throw new PagamentoJaConfirmadoException();
        }

        Pagamento pagamento = modelMapper.map(pagamentoPatchRequestDTO, Pagamento.class);
        pedido.setPagamento(pagamento);
        pedido.finalizarEtapa();

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public void cancelarPedido(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        PedidoStatusEnum status = pedido.getStatus();

        if (status != PedidoStatusEnum.RECEBIDO && status != PedidoStatusEnum.EM_PREPARO) {
            throw new PedidoNaoPodeSerCanceladoException();
        }

        pedidoRepository.deleteById(id);
    }

    @Override
    public PedidoResponseDTO deixarPedidoPronto(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        PedidoStatusEnum status = pedido.getStatus();

        if (status != PedidoStatusEnum.EM_PREPARO) {
            throw new PedidoNaoEstaSendoPreparadoException();
        }

        pedido.finalizarEtapa();

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public PedidoResponseDTO enviarPedido(Long id, Entregador entregador) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        PedidoStatusEnum status = pedido.getStatus();

        if (status != PedidoStatusEnum.PRONTO) {
            throw new PedidoNaoEstaProntoException();
        }

        pedido.setEntregador(entregador);
        pedido.finalizarEtapa();

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public PedidoResponseDTO confirmarRecebimento(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        PedidoStatusEnum status = pedido.getStatus();

        if (status == PedidoStatusEnum.ENTREGUE) {
            throw new PedidoJaEntregueException();
        }

        if (status != PedidoStatusEnum.EM_ROTA) {
            throw new PedidoNaoEstaEmRotaException();
        }

        pedido.finalizarEtapa();

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public void notificarPedidoNaoPodeSerEntregue(Long pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(PedidoNaoExisteException::new);
        pedido.notificarPedidoNaoPodeSerEnviado();
    }

}
