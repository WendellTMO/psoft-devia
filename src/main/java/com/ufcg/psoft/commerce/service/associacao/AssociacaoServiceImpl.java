package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoExistenteException;
import com.ufcg.psoft.commerce.exception.AssociacaoDecisaoInvalidaException;
import com.ufcg.psoft.commerce.exception.AssociacaoJaExisteException;
import com.ufcg.psoft.commerce.exception.AssociacaoNaoExisteException;
import com.ufcg.psoft.commerce.factory.DecisaoAssociacaoFactory;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import com.ufcg.psoft.commerce.model.strategy.DecisaoAssociacaoStrategy;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorPedidoService;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class AssociacaoServiceImpl implements AssociacaoService {

    @Autowired
    private AssociacaoRepository associacaoRepository;

    @Autowired
    private EntregadorPedidoService entregadorPedidoService;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public AssociacaoResponseDTO criar(Entregador entregador, Estabelecimento estabelecimento) {
        if (associacaoRepository.existsByEstabelecimentoIdAndEntregadorId(estabelecimento.getId(),
                entregador.getId())) {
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

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId,
            AssociacaoStatusEnum status) {

        List<Associacao> associacoes = associacaoRepository
                .findByEstabelecimentoIdAndAssociacaoStatus(estabelecimentoId, status);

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
    public AssociacaoResponseDTO decidirStatusAssociacao(Long associacaoId,
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO) {

        Associacao associacao = associacaoRepository.findById(associacaoId)
                .orElseThrow(AssociacaoNaoExisteException::new);

        if (AssociacaoStatusEnum.EM_ANALISE.equals(associacaoPatchRequestDTO.getAssociacaoStatus())) {
            throw new AssociacaoDecisaoInvalidaException();
        }

        if (!associacao.getAssociacaoStatus().equals(AssociacaoStatusEnum.EM_ANALISE)) {
            throw new AssociacaoDecisaoExistenteException();
        }

        DecisaoAssociacaoStrategy decisaoStrategy = DecisaoAssociacaoFactory
                .getDecisao(associacaoPatchRequestDTO.getAssociacaoStatus());
        decisaoStrategy.decidir(associacao);

        return modelMapper.map(associacaoRepository.save(associacao), AssociacaoResponseDTO.class);
    }

    @Override
    public AssociacaoResponseDTO alterarDisponibilidadeEntregador(Long entregadorId, Long estabelecimentoId,
            EntregadorStatusEnum entregadorStatus) {
        Associacao associacao = associacaoRepository
                .findByEstabelecimentoIdAndEntregadorId(estabelecimentoId, entregadorId)
                .orElseThrow(AssociacaoNaoExisteException::new);

        associacao.setEntregadorStatus(entregadorStatus);

        if (entregadorStatus.equals(EntregadorStatusEnum.ATIVO)) {
            Estabelecimento estabelecimento = associacao.getEstabelecimento();

            Optional<Pedido> oldestPedidoPronto = estabelecimento.getPedidos().stream()
                    .filter((pedido) -> pedido.getStatus().equals(PedidoStatusEnum.PRONTO))
                    .min(Comparator.comparing(Pedido::getDataPedido));

            if (oldestPedidoPronto.isPresent()) {
                entregadorPedidoService.iniciarEntrega(entregadorId, oldestPedidoPronto.get().getId());

                associacao.setEntregadorStatus(EntregadorStatusEnum.DESCANSO);
            }
        }
        return modelMapper.map(associacaoRepository.save(associacao), AssociacaoResponseDTO.class);
    }

    @Override
    public void removerTodosPorEstabelecimento(Long estabelecimentoId) {
        associacaoRepository.deleteAllByEstabelecimentoId(estabelecimentoId);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEstabelecimento(Long estabelecimentoId,
            EntregadorStatusEnum status) {
        List<Associacao> associacoes = associacaoRepository
                .findByEstabelecimentoIdAndEntregadorStatus(estabelecimentoId, status);

        return associacoes.stream()
                .map(AssociacaoResponseDTO::new)
                .toList();

    }
}
