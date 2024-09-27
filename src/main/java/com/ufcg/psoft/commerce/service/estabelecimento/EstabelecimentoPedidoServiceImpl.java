package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoDisponivelException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoRegistradoException;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;
import com.ufcg.psoft.commerce.service.pedido.PedidoService;

@Service
public class EstabelecimentoPedidoServiceImpl implements EstabelecimentoPedidoService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private AssociacaoService associacaoService;

    @Override
    public PedidoResponseDTO processarPedido(Long id, Cliente cliente, PedidoPostPutRequestDTO pedidoPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        return pedidoService.criar(estabelecimento, cliente, pedidoPostPutRequestDTO);
    }

    @Override
    public PedidoResponseDTO finalizarPreparo(Long id, Long pedidoId, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        Optional<EntregadorResponseDTO> entregadorDTO = associacaoService.listarAssociacoesEstabelecimento(id).stream()
            .filter(associacao -> associacao.getEntregadorStatus() == EntregadorStatusEnum.ATIVO)
            .min(Comparator.comparing(AssociacaoResponseDTO::getEntregadorAtivoDesde))
            .map(AssociacaoResponseDTO::getEntregador);


        if (!entregadorDTO.isPresent()) {
            // TODO notify Cliente
            return pedidoService.deixarPedidoPronto(pedidoId);
        } 

        EntregadorResponseDTO entregadorEncontrado = entregadorDTO.get();
        Long entregadorId = entregadorEncontrado.getId();

        pedidoService.deixarPedidoPronto(pedidoId);

        return this.colocarEmRota(entregadorId, pedidoId, estabelecimento);
    }
    
    @Override
    public PedidoResponseDTO colocarEmRota(Long entregadorId, Long pedidoId, Estabelecimento estabelecimento){
        Entregador entregador = estabelecimento.getEntregadores().stream()
            .filter(e -> e.getId().equals(entregadorId))
            .findFirst()
            .orElseThrow(EntregadorNaoRegistradoException::new);

        pedidoService.atribuirEntregador(pedidoId, entregador);
        
        EntregadorPatchRequestDTO entregadorPatchRequestDTOAtivo = EntregadorPatchRequestDTO.builder().entregadorStatus(EntregadorStatusEnum.ATIVO).build();
        associacaoService.alterarDisponibilidadeEntregador(entregadorId, estabelecimento.getId(), entregadorPatchRequestDTOAtivo);
        
        return pedidoService.enviarPedido(pedidoId);
    }
}
