package com.ufcg.psoft.commerce.service.cliente;

import com.ufcg.psoft.commerce.exception.ClienteNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoPedidoService;
import com.ufcg.psoft.commerce.service.pedido.PedidoService;

import jakarta.transaction.Transactional;

import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoSaborService;
import com.ufcg.psoft.commerce.dto.cliente.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteListResponseDTO;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private SaborService saborService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EstabelecimentoSaborService estabelecimentoSaborService;
    
    @Autowired
    private EstabelecimentoPedidoService estabelecimentoPedidoService;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private ClienteValidacaoService clienteValidacaoService;

    @Override
    public ClienteDetailResponseDTO alterar(Long id, String codigoAcesso, ClientePostPutRequestDTO clientePostPutRequestDTO) {
        Cliente cliente = recuperarClienteValidado(id, codigoAcesso);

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

        pedidoService.removerTodosPorCliente(id);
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

    @Override
    public PedidoResponseDTO fazerPedido(Long id, String codigoAcesso, Long estabelecimentoId,
            PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Cliente cliente = recuperarClienteValidado(id, codigoAcesso);

        return estabelecimentoPedidoService.processarPedido(estabelecimentoId, cliente, pedidoPostPutRequestDTO);
    }

    @Override
    public PedidoResponseDTO confirmarPagamento(Long id, Long pedidoId, String codigoAcesso,
            PagamentoPatchRequestDTO pagamentoPatchRequestDTO) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        return pedidoService.processarPagamento(id, pedidoId, pagamentoPatchRequestDTO);
    }

    public SaborResponseDTO demonstrarInteresseSabor(Long id, Long saborId, String codigoAcesso) {
        Cliente cliente = recuperarClienteValidado(id, codigoAcesso);

        return saborService.inscreverClienteInteressado(saborId, cliente);
    }
    
    @Override
    public List<SaborResponseDTO> visualizarCardapio(Long idEstabecimento,
            Optional<TipoSaborEnum> tipo) {
        return tipo.map(actualTipo -> estabelecimentoSaborService.listarSabores(idEstabecimento, actualTipo))
                .orElseGet(() -> estabelecimentoSaborService.listarSabores(idEstabecimento));
    }

    @Override
    public List<SaborResponseDTO> visualizarInteressesSabor(Long id, String codigoAcesso) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        return saborService.recuperarInteressesCliente(id);
    }

    private Cliente recuperarClienteValidado(Long id, String codigoAcesso){
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(ClienteNaoExisteException::new);
        
        if (!cliente.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return cliente;
    }

    @Override
    public void cancelarPedido(Long id, Long pedidoId, String codigoAcesso) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);

        if (!cliente.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        pedidoService.cancelarPedido(pedidoId);
    }

    @Override
    public PedidoResponseDTO confirmarRecebimento(Long id, Long pedidoId, String codigoAcesso) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);

        if (!cliente.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return pedidoService.confirmarRecebimento(pedidoId);
    }

    @Override
    public PedidoResponseDTO visualizarPedido(Long id, Long pedidoId, String codigoAcesso) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        return pedidoService.recuperar(pedidoId, id);
    }

    @Override
    public List<PedidoResponseDTO> visualizarHistoricoPedidos(Long id, String codigoAcesso,
            Optional<PedidoStatusEnum> status) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);
        
        return status.map(actualStatus -> pedidoService.listar(id, actualStatus))
                .orElseGet(() -> pedidoService.listar(id));
    }

}