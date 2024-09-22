package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.exception.EntregadorNaoRegistradoException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.pedido.PedidoService;

@Service
public class EstabelecimentoPedidoServiceImpl implements EstabelecimentoPedidoService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private EstabelecimentoValidacaoService estabelecimentoValidacaoService;

    @Override
    public PedidoResponseDTO processarPedido(Long id, Cliente cliente, PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        return pedidoService.criar(estabelecimento, cliente, pedidoPostPutRequestDTO);
    }

    @Override
    public PedidoResponseDTO deixarPedidoPronto(Long id, Long pedidoId, String codigoAcesso) {
        estabelecimentoValidacaoService.validarEstabelecimentoAutenticado(id, codigoAcesso);

        return pedidoService.deixarPedidoPronto(pedidoId);
    }

    @Override
    public PedidoResponseDTO enviarPedido(Long id, Long pedidoId, Long entregadorId, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoValidacaoService.recuperarEstabelecimentoValidado(id, codigoAcesso);

        Entregador entregador = estabelecimento.getEntregadores().stream()
                .filter(e -> e.getId().equals(entregadorId))
                .findFirst()
                .orElseThrow(EntregadorNaoRegistradoException::new);
    
        pedidoService.atribuirEntregador(pedidoId, entregador);
        return pedidoService.enviarPedido(pedidoId);
    }    
}
