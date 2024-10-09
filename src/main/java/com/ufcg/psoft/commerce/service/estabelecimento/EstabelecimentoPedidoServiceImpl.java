package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.Comparator;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorPedidoService;
import com.ufcg.psoft.commerce.service.pedido.PedidoCRUDService;
import com.ufcg.psoft.commerce.service.pedido.PedidoProcessamentoService;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;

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
    private AssociacaoService associacaoService;

    @Override
    public PedidoResponseDTO processarPedido(Long id, Cliente cliente, PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        return pedidoCRUDService.criar(estabelecimento, cliente, pedidoPostPutRequestDTO);
    }

    public PedidoResponseDTO finalizarPreparo(Long id, Long pedidoId, String codigoAcesso) {
        estabelecimentoValidacaoService.validarEstabelecimentoAutenticado(id, codigoAcesso);

        Optional<EntregadorResponseDTO> entregadorDTO = associacaoService.listarAssociacoesEstabelecimento(id, EntregadorStatusEnum.ATIVO)
            .stream()
            .min(Comparator.comparing(AssociacaoResponseDTO::getEntregadorAtivoDesde))
            .map(AssociacaoResponseDTO::getEntregador);

        if (!entregadorDTO.isPresent()) {
            pedidoProcessamentoService.notificarPedidoNaoPodeSerEntregue(pedidoId);
            return pedidoProcessamentoService.deixarPedidoPronto(pedidoId);
        }

        pedidoProcessamentoService.deixarPedidoPronto(pedidoId);
        
        return entregadorPedidoService.iniciarEntrega(entregadorDTO.get().getId(), pedidoId);
    }

}
