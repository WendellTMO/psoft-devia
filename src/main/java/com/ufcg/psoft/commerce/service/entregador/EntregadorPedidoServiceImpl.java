package com.ufcg.psoft.commerce.service.entregador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;
import com.ufcg.psoft.commerce.service.pedido.PedidoProcessamentoService;

@Service
public class EntregadorPedidoServiceImpl implements EntregadorPedidoService {

    @Autowired
    private EntregadorRepository entregadorRepository;

    @Autowired
    private PedidoProcessamentoService pedidoProcessamentoService;

    @Override
    public PedidoResponseDTO iniciarEntrega(Long id, Long pedidoId) {
        Entregador entregador = entregadorRepository.findById(id)
                .orElseThrow(EntregadorNaoExisteException::new);
        
        return pedidoProcessamentoService.enviarPedido(pedidoId, entregador);
    }
    
}
