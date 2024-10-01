package com.ufcg.psoft.commerce.service.pedido;

import java.util.List;
import java.time.LocalDateTime;
import java.util.Comparator;

import com.ufcg.psoft.commerce.exception.*;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pagamento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.repository.PedidoRepository;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

@Service
public class PedidoServiceImpl implements PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private SaborService saborService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Comparator<Pedido> pedidoComparator;

    @Override
    public PedidoResponseDTO alterar(Long id, PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        modelMapper.map(pedidoPostPutRequestDTO, pedido);

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public PedidoResponseDTO atribuirEntregador(Long id, Entregador entregador) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        pedido.setEntregador(entregador);

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public List<PedidoResponseDTO> listar() {
        List<Pedido> pedidos = pedidoRepository.findAll();

        return pedidos
                .stream()
                .map((pedido) -> modelMapper.map(pedido, PedidoResponseDTO.class))
                .toList();
    }

    @Override
    public List<PedidoResponseDTO> listar(Long clienteId, PedidoStatusEnum actualStatus) {
        List<Pedido> pedidos = pedidoRepository.findAllByClienteIdOrderByDataPedidoDesc(clienteId);

        return pedidos
                .stream()
                .filter((pedido) -> pedido.getStatus().toString().equals(actualStatus.toString()))
                .map((pedido) -> modelMapper.map(pedido, PedidoResponseDTO.class))
                .toList();
    }

    @Override
    public List<PedidoResponseDTO> listar(Long clienteId) {
        List<Pedido> pedidos = pedidoRepository.findAllByClienteId(clienteId);

        return pedidos
                .stream()
                .sorted(pedidoComparator)
                .map((pedido) -> modelMapper.map(pedido, PedidoResponseDTO.class))
                .toList();
    }

    @Override
    public PedidoResponseDTO recuperar(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        return modelMapper.map(pedido, PedidoResponseDTO.class);
    }

    @Override
    public PedidoResponseDTO criar(Estabelecimento estabelecimento, Cliente cliente,
            PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {

        Pedido pedido = modelMapper.map(pedidoPostPutRequestDTO, Pedido.class);

        saborService.validarExistenciaSaboresPizzas(pedido.getPizzas(), estabelecimento.getId());

        pedido.setEstabelecimento(estabelecimento);
        pedido.setCliente(cliente);

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public void remover(Long id) {
        pedidoRepository.deleteById(id);
    }

    @Override
    public void removerTodosPorEstabelecimento(Long estabelecimentoId) {
        pedidoRepository.deleteAllByEstabelecimentoId(estabelecimentoId);
    }

    @Override
    public void removerTodosPorCliente(Long clienteId) {
        pedidoRepository.deleteAllByClienteId(clienteId);
    }

    @Override
    public PedidoResponseDTO processarPagamento(Long clienteId, Long pedidoId,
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

        pedido.setPedidoProntoDesde(LocalDateTime.now());
        pedido.finalizarEtapa();

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public PedidoResponseDTO enviarPedido(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        PedidoStatusEnum status = pedido.getStatus();

        if (status != PedidoStatusEnum.PRONTO) {
            throw new PedidoNaoEstaProntoException();
        }
        pedido.finalizarEtapa();

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public PedidoResponseDTO confirmarRecebimento(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        PedidoStatusEnum status = pedido.getStatus();
        System.out.println(status);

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
    public PedidoResponseDTO recuperar(Long id, Long clienteId) {
        Pedido pedido = pedidoRepository.findByIdAndClienteId(id, clienteId)
                .orElseThrow(ClienteNaoCriouPedidoException::new);

        return modelMapper.map(pedido, PedidoResponseDTO.class);
    }

    @Override
    public void notificarPedidoNaoPodeSerEntregue(Long pedidoId) {
        Pedido pedido = this.pedidoRepository.findById(pedidoId)
            .orElseThrow(PedidoNaoExisteException::new);
        pedido.notificarPedidoNaoPodeSerEnviado();
    }
}
