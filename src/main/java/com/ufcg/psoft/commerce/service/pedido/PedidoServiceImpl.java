package com.ufcg.psoft.commerce.service.pedido;

import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.exception.PedidoNaoExisteException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Endereco;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.repository.PedidoRepository;

@Service
public class PedidoServiceImpl implements PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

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

        Endereco enderecoEntrega = Optional.ofNullable(pedido.getEnderecoEntrega())
                .orElse(cliente.getEndereco());

        pedido.setEnderecoEntrega(enderecoEntrega);
        pedido.setEstabelecimento(estabelecimento);
        pedido.setCliente(cliente);

        return modelMapper.map(pedidoRepository.save(pedido), PedidoResponseDTO.class);
    }

    @Override
    public void remover(Long id) {
        pedidoRepository.deleteById(id);
    }

}
