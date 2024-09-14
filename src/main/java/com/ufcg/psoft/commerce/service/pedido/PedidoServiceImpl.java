package com.ufcg.psoft.commerce.service.pedido;

import java.util.List;

import com.ufcg.psoft.commerce.exception.*;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Endereco;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.Pizza;
import com.ufcg.psoft.commerce.repository.PedidoRepository;
import com.ufcg.psoft.commerce.service.pagamento.PagamentoService;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

@Service
public class PedidoServiceImpl implements PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private SaborService saborService;

    @Autowired
    private PagamentoService pagamentoService;

    @Autowired
    ModelMapper modelMapper;

    @Override
    public PedidoResponseDTO alterar(Long id, PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        modelMapper.map(pedidoPostPutRequestDTO, pedido);
        pedido.setValorTotal(calcularValorTotalPedido(pedido.getPizzas()));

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

        if (pedidoPostPutRequestDTO.getEnderecoEntrega() == null) {
            setDefaultEnderecoEntrega(pedido, cliente.getEndereco());
        }

        pedido.setEstabelecimento(estabelecimento);
        pedido.setCliente(cliente);
        pedido.setValorTotal(calcularValorTotalPedido(pedido.getPizzas()));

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
    public void removerTodosPorEntregador(Long entregadorId) {
        pedidoRepository.deleteAllByClienteId(entregadorId);
    }

    @Override
    public PedidoResponseDTO processarPagamento(Long pedidoId, Long clienteId,
            PagamentoPatchRequestDTO pagamentoPatchRequestDTO) {
        Pedido pedido = pedidoRepository.findByIdAndClienteId(pedidoId, clienteId)
                .orElseThrow(ClienteNaoCriouPedidoException::new);

        if (pedido.getPagamento() != null) {
            throw new PagamentoJaConfirmadoException();
        }

        pagamentoService.pagar(pedido, pagamentoPatchRequestDTO);
        pedido.getState().mudarStatus();

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    private double calcularValorTotalPedido(List<Pizza> pizzas) {
        return pizzas.stream()
                .reduce(0.0, (subtotal, pizza) -> subtotal + pizza.calcularPrecoPizza(), Double::sum);
    }

    // Tem que criar um novo objeto endereço a partir do endereço informado
    private void setDefaultEnderecoEntrega(Pedido pedido, Endereco clienteEndereco) {
        Endereco endereco = Endereco.builder()
                .rua(clienteEndereco.getRua())
                .bairro(clienteEndereco.getBairro())
                .cep(clienteEndereco.getCep())
                .complemento(clienteEndereco.getComplemento())
                .numero(clienteEndereco.getNumero())
                .build();
        pedido.setEnderecoEntrega(endereco);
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

        pedido.getState().mudarStatus();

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
        System.out.println("AQUI4");
        pedido.getState().mudarStatus();

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }
}
