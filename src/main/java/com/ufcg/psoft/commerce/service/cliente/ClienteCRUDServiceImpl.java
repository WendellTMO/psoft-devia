package com.ufcg.psoft.commerce.service.cliente;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.cliente.ClienteDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteListResponseDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.exception.ClienteNaoExisteException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.service.pedido.PedidoCRUDService;

import jakarta.transaction.Transactional;

@Service
public class ClienteCRUDServiceImpl implements ClienteCRUDService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ClienteValidacaoService clienteValidacaoService;

    @Autowired
    private PedidoCRUDService pedidoCRUDService;

    @Override
    public ClienteDetailResponseDTO alterar(Long id, String codigoAcesso,
            ClientePostPutRequestDTO clientePostPutRequestDTO) {
        Cliente cliente = clienteValidacaoService.recuperarClienteValidado(id, codigoAcesso);

        modelMapper.map(clientePostPutRequestDTO, cliente);

        return modelMapper.map(clienteRepository.save(cliente), ClienteDetailResponseDTO.class);
    }

    @Override
    public ClienteDetailResponseDTO criar(ClientePostPutRequestDTO clientePostPutRequestDTO) {
        Cliente cliente = modelMapper.map(clientePostPutRequestDTO, Cliente.class);

        return modelMapper.map(clienteRepository.save(cliente), ClienteDetailResponseDTO.class);
    }

    @Override
    @Transactional
    public void remover(Long id, String codigoAcesso) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        pedidoCRUDService.removerTodosPorCliente(id);
        clienteRepository.deleteById(id);
    }

    @Override
    public List<ClienteListResponseDTO> listar() {
        List<Cliente> clientes = clienteRepository.findAll();
        return clientes.stream()
                .map((cliente) -> modelMapper.map(cliente, ClienteListResponseDTO.class))
                .toList();
    }

    @Override
    public ClienteDetailResponseDTO recuperar(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(ClienteNaoExisteException::new);
        return modelMapper.map(cliente, ClienteDetailResponseDTO.class);
    }
}
