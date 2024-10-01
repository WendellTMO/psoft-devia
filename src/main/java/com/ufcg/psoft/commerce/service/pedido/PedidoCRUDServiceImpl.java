package com.ufcg.psoft.commerce.service.pedido;

import java.util.List;
import java.util.Comparator;

import com.ufcg.psoft.commerce.exception.*;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.repository.PedidoRepository;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

@Service
public class PedidoCRUDServiceImpl implements PedidoCRUDService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private SaborService saborService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Comparator<Pedido> pedidoComparator;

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
    public PedidoResponseDTO recuperar(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        return modelMapper.map(pedido, PedidoResponseDTO.class);
    }

    @Override
    public PedidoResponseDTO recuperar(Long id, Long clienteId) {
        Pedido pedido = pedidoRepository.findByIdAndClienteId(id, clienteId)
                .orElseThrow(ClienteNaoCriouPedidoException::new);

        return modelMapper.map(pedido, PedidoResponseDTO.class);
    }

    @Override
    public List<PedidoResponseDTO> listar() {
        List<Pedido> pedidos = pedidoRepository.findAll();

        return pedidos
                .stream()
                .map(PedidoResponseDTO::new)
                .toList();
    }

    @Override
    public List<PedidoResponseDTO> listar(Long clienteId, PedidoStatusEnum status) {
        List<Pedido> pedidos = pedidoRepository.findAllByClienteIdOrderByDataPedidoDesc(clienteId);

        return pedidos
                .stream()
                .filter((pedido) -> pedido.getStatus().equals(status))
                .map(PedidoResponseDTO::new)
                .toList();
    }

    @Override
    public List<PedidoResponseDTO> listar(Long clienteId) {
        List<Pedido> pedidos = pedidoRepository.findAllByClienteId(clienteId);

        return pedidos
                .stream()
                .sorted(pedidoComparator)
                .map(PedidoResponseDTO::new)
                .toList();
    }

    @Override
    public PedidoResponseDTO alterar(Long id, PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(PedidoNaoExisteException::new);

        modelMapper.map(pedidoPostPutRequestDTO, pedido);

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

}
