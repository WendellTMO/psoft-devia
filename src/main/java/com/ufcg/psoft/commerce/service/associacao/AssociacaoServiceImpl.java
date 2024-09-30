package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.comparator.StatusAndDatePedidoProntoComparator;
import com.ufcg.psoft.commerce.comparator.StatusAndDatePedidoComparator;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoExistenteException;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoInvalidaException;
import com.ufcg.psoft.commerce.exception.AssociacaoJaExisteException;
import com.ufcg.psoft.commerce.exception.AssociacaoNaoExisteException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoRegistradoException;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorService;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoPedidoService;
import com.ufcg.psoft.commerce.service.pedido.PedidoService;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class AssociacaoServiceImpl implements AssociacaoService {

    @Autowired
    private AssociacaoRepository associacaoRepository;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public AssociacaoResponseDTO criar(Entregador entregador, Estabelecimento estabelecimento) {
        if (associacaoRepository.existsByEstabelecimentoIdAndEntregadorId(estabelecimento.getId(), entregador.getId())) {
            throw new AssociacaoJaExisteException();
        }

        Associacao associacao = Associacao.builder()
                .entregador(entregador)
                .estabelecimento(estabelecimento)
                .build();

        return modelMapper.map(associacaoRepository.save(associacao), AssociacaoResponseDTO.class);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId) {

        List<Associacao> associacoes = associacaoRepository.findByEstabelecimentoId(estabelecimentoId);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, AssociacaoStatusEnum status) {

        List<Associacao> associacoes = associacaoRepository.findByEstabelecimentoIdAndAssociacaoStatus(estabelecimentoId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId) {

        List<Associacao> associacoes = associacaoRepository.findByEntregadorId(entregadorId);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status) {

        List<Associacao> associacoes = associacaoRepository.findByEntregadorIdAndAssociacaoStatus(entregadorId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();
    }

    @Override
    public AssociacaoResponseDTO decidirStatusAssociacao(Long associacaoId, AssociacaoPatchRequestDTO associacaoPatchRequestDTO){

        Associacao associacao = associacaoRepository.findById(associacaoId)
            .orElseThrow(AssociacaoNaoExisteException::new);

        Estabelecimento estabelecimento = associacao.getEstabelecimento();

        if (AssociacaoStatusEnum.EM_ANALISE.equals(associacaoPatchRequestDTO.getAssociacaoStatus())) {
            throw new AssociacaoDecisaoInvalidaException();
        }

        if(!associacao.getAssociacaoStatus().equals(AssociacaoStatusEnum.EM_ANALISE)){
            throw new AssociacaoDecisaoExistenteException();
        }

        Entregador entregador = associacao.getEntregador();

        if (AssociacaoStatusEnum.APROVADO.equals(associacaoPatchRequestDTO.getAssociacaoStatus())) {
            estabelecimento.addEntregador(entregador);
            associacao.setAssociacaoStatus(AssociacaoStatusEnum.APROVADO);
            associacao.setEntregadorStatus(EntregadorStatusEnum.DESCANSO);
            associacaoRepository.save(associacao);
        }
        else if (AssociacaoStatusEnum.REPROVADO.equals(associacaoPatchRequestDTO.getAssociacaoStatus())) {
            estabelecimento.removeEntregador(entregador);
            associacao.setAssociacaoStatus(AssociacaoStatusEnum.REPROVADO);
        }

        return modelMapper.map(associacaoRepository.save(associacao), AssociacaoResponseDTO.class);
    }

    public AssociacaoResponseDTO alterarDisponibilidadeEntregador(Long entregadorId, Long estabelecimentoId, EntregadorPatchRequestDTO entregadorPatchRequestDTO) {
        Associacao associacao = associacaoRepository.findByEstabelecimentoIdAndEntregadorId(estabelecimentoId, entregadorId)
                .orElseThrow(AssociacaoNaoExisteException::new);

        EntregadorStatusEnum entregadorStatus = entregadorPatchRequestDTO.getEntregadorStatus();
        associacao.setEntregadorStatus(entregadorStatus);

        if(entregadorStatus.equals(EntregadorStatusEnum.ATIVO)){
            Estabelecimento estabelecimento = associacao.getEstabelecimento();

            Optional<Pedido> oldestPedido = estabelecimento.getPedidos().stream()
                .min(new StatusAndDatePedidoProntoComparator());

            if(oldestPedido.isPresent()){
                this.colocarEmRota(entregadorId, oldestPedido.get().getId(), estabelecimento);

                EntregadorPatchRequestDTO entregadorPatchRequestDTODescanso = EntregadorPatchRequestDTO.builder()
                    .entregadorStatus(EntregadorStatusEnum.DESCANSO)
                    .build();
                this.alterarDisponibilidadeEntregador(entregadorId, estabelecimentoId, entregadorPatchRequestDTODescanso);
            }
        }
        return modelMapper.map(associacaoRepository.save(associacao), AssociacaoResponseDTO.class);
    }

    @Override
    public PedidoResponseDTO colocarEmRota(Long entregadorId, Long pedidoId, Estabelecimento estabelecimento){
        Entregador entregador = estabelecimento.getEntregadores().stream()
            .filter(e -> e.getId().equals(entregadorId))
            .findFirst()
            .orElseThrow(EntregadorNaoRegistradoException::new);

        pedidoService.atribuirEntregador(pedidoId, entregador);
        
        EntregadorPatchRequestDTO entregadorPatchRequestDTODescanso = EntregadorPatchRequestDTO.builder()
            .entregadorStatus(EntregadorStatusEnum.DESCANSO)
            .build();
        this.alterarDisponibilidadeEntregador(entregadorId, estabelecimento.getId(), entregadorPatchRequestDTODescanso);
        
        return pedidoService.enviarPedido(pedidoId);
    }

    @Override
    public void remover(Long estabelecimentoId) {
        associacaoRepository.deleteAllByEstabelecimentoId(estabelecimentoId);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId, EntregadorStatusEnum status){
        List<Associacao> associacoes = associacaoRepository.findByEstabelecimentoIdAndEntregadorStatus(estabelecimentoId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();

    }
}
