package com.ufcg.psoft.commerce.service.cliente;

import com.ufcg.psoft.commerce.exception.ClienteNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoPedidoService;
import com.ufcg.psoft.commerce.service.pedido.PedidoService;

import jakarta.transaction.Transactional;

import com.ufcg.psoft.commerce.dto.cliente.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoSaborService;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteServiceImpl implements ClienteService {

    @Autowired
    ClienteRepository clienteRepository;

    @Autowired
    SaborService saborService;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private EstabelecimentoSaborService estabelecimentoSaborService;
    
    @Autowired
    private EstabelecimentoPedidoService estabelecimentoPedidoService;

    @Autowired
    private PedidoService pedidoService;

    @Override
    public ClienteDetailResponseDTO alterar(Long id, String codigoAcesso, ClientePostPutRequestDTO clientePostPutRequestDTO) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);
        if (!cliente.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
        modelMapper.map(clientePostPutRequestDTO, cliente);
        clienteRepository.save(cliente);
        return modelMapper.map(cliente, ClienteDetailResponseDTO.class);
    }

    @Override
    public ClienteDetailResponseDTO criar(ClientePostPutRequestDTO clientePostPutRequestDTO) {
        Cliente cliente = modelMapper.map(clientePostPutRequestDTO, Cliente.class);
        clienteRepository.save(cliente);
        return modelMapper.map(cliente, ClienteDetailResponseDTO.class);
    }

    @Override
    @Transactional
    public void remover(Long id, String codigoAcesso) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);
        if (!cliente.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        pedidoService.removerTodosPorCliente(id);
        clienteRepository.delete(cliente);
    }

    @Override
    public List<ClienteDetailResponseDTO> listar() {
        List<Cliente> clientes = clienteRepository.findAll();
        return clientes.stream()
                .map((cliente) -> modelMapper.map(cliente, ClienteDetailResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public ClienteDetailResponseDTO recuperar(Long id) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);
        return modelMapper.map(cliente, ClienteDetailResponseDTO.class);
    }

    @Override
    public PedidoResponseDTO fazerPedido(Long id, String codigoAcesso, Long estabelecimentoId,
            PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);

        if (!cliente.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return estabelecimentoPedidoService.processarPedido(estabelecimentoId, cliente, pedidoPostPutRequestDTO);
    }

    @Override
    public PedidoResponseDTO confirmarPagamento(Long id, Long pedidoId, String codigoAcesso,
            PagamentoPatchRequestDTO pagamentoPatchRequestDTO) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);

        if (!cliente.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return pedidoService.processarPagamento(pedidoId, id, pagamentoPatchRequestDTO);
    }

    public SaborResponseDTO demonstrarInteresseSabor(Long id, Long saborId, String codigoAcesso) {
        Cliente cliente = clienteRepository.findById(id)
            .orElseThrow(ClienteNaoExisteException::new);

        if (cliente.getCodigoAcesso() != codigoAcesso){
            throw new CodigoDeAcessoInvalidoException();
        }

        return saborService.adicionarClienteInteressado(saborId, cliente);
    }
    
    @Override
    public List<SaborResponseDTO> visualizarCardapio(Long idEstabecimento,
            Optional<TipoSaborEnum> tipo) {
        return tipo.map(actualTipo -> estabelecimentoSaborService.listarSabores(idEstabecimento, actualTipo))
                .orElseGet(() -> estabelecimentoSaborService.listarSabores(idEstabecimento));
    }

    @Override
    public List<SaborResponseDTO> visualizarInteressesSabor(Long id, String codigoAcesso) {
        Cliente cliente = clienteRepository.findById(id)
            .orElseThrow(ClienteNaoExisteException::new);
        
        if(cliente.getCodigoAcesso() != codigoAcesso){
            throw new CodigoDeAcessoInvalidoException();
        }

        return saborService.recuperarInteressesCliente(id);
    }

}