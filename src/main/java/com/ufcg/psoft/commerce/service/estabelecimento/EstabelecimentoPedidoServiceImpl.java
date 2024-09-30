package com.ufcg.psoft.commerce.service.estabelecimento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.exception.EntregadorNaoRegistradoException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorAssociacaoService;
import com.ufcg.psoft.commerce.service.entregador.EntregadorPedidoService;
import com.ufcg.psoft.commerce.service.pedido.PedidoCRUDService;
import com.ufcg.psoft.commerce.service.pedido.PedidoProcessamentoService;

@Service
public class EstabelecimentoPedidoServiceImpl implements EstabelecimentoPedidoService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    private PedidoCRUDService pedidoCRUDService;

    @Autowired
    private PedidoProcessamentoService pedidoProcessamentoService;

    @Autowired
    private EstabelecimentoValidacaoService estabelecimentoValidacaoService;

    @Autowired
    private EntregadorPedidoService entregadorPedidoService;

    @Autowired
    private EntregadorAssociacaoService entregadorAssociacaoService;

    @Override
    public PedidoResponseDTO processarPedido(Long id, Cliente cliente, PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        return pedidoCRUDService.criar(estabelecimento, cliente, pedidoPostPutRequestDTO);
    }

    @Override
    public PedidoResponseDTO deixarPedidoPronto(Long id, Long pedidoId, String codigoAcesso) {
        estabelecimentoValidacaoService.validarEstabelecimentoAutenticado(id, codigoAcesso);

        return pedidoProcessamentoService.deixarPedidoPronto(pedidoId);
    }

    @Override
    public PedidoResponseDTO enviarPedido(Long id, Long pedidoId, Long entregadorId, String codigoAcesso) {
        estabelecimentoValidacaoService.validarEstabelecimentoAutenticado(id, codigoAcesso);

        if(!entregadorAssociacaoService.existeAssociacao(entregadorId, id))
            throw new EntregadorNaoRegistradoException();

        return entregadorPedidoService.iniciarEntrega(entregadorId, pedidoId);
    }    
}
