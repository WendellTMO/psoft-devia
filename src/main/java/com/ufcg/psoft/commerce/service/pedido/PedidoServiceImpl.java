package com.ufcg.psoft.commerce.service.pedido;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.exception.PedidoNaoExisteException;
import com.ufcg.psoft.commerce.exception.SaborNaoExisteException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.Pizza;
import com.ufcg.psoft.commerce.repository.PedidoRepository;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

@Service
public class PedidoServiceImpl implements PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private SaborService saborService;

    @Autowired
    ModelMapper modelMapper;

    @Override
    public PedidoResponseDTO alterar(Long id, PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        modelMapper.map(pedidoPostPutRequestDTO, pedido);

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

        validarExistenciaSaboresPizzas(pedido.getPizzas(), estabelecimento.getId());

        pedido.setEstabelecimento(estabelecimento);
        pedido.setCliente(cliente);

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    private void validarExistenciaSaboresPizzas(List<Pizza> pizzas, Long estabelecimentoId) {
        pizzas.forEach(pizza -> {
            Stream.of(pizza.getSaborUm(), pizza.getSaborDois())
                    .filter(Objects::nonNull)
                    .filter(sabor -> !saborService.existe(sabor.getId(), estabelecimentoId))
                    .findAny()
                    .ifPresent(s -> {
                        throw new SaborNaoExisteException();
                    });
        });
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

}
