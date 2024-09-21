package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoAssociacaoService;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EntregadorServiceImpl implements EntregadorService {

    @Autowired
    private EntregadorRepository entregadorRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EstabelecimentoAssociacaoService estabelecimentoService;

    @Autowired
    private AssociacaoService associacaoService;

    @Autowired
    private EntregadorValidacaoService entregadorValidacaoService;

    @Override
    public EntregadorResponseDTO alterar(Long id, String codigoAcesso,
            EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        Entregador entregador = recuperarEntregadorValidado(id, codigoAcesso);

        modelMapper.map(entregadorPostPutRequestDTO, entregador);

        return modelMapper.map(entregadorRepository.save(entregador), EntregadorResponseDTO.class);
    }

    @Override
    public EntregadorResponseDTO criar(EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        Entregador entregador = modelMapper.map(entregadorPostPutRequestDTO, Entregador.class);

        return modelMapper.map(entregadorRepository.save(entregador), EntregadorResponseDTO.class);
    }

    @Override
    public void remover(Long id, String codigoAcesso) {
        entregadorValidacaoService.validarEntregadorAutenticado(id, codigoAcesso);

        entregadorRepository.deleteById(id);
    }

    @Override
    public List<EntregadorResponseDTO> listar() {
        List<Entregador> entregadores = entregadorRepository.findAll();

        return entregadores.stream()
                .map(EntregadorResponseDTO::new)
                .toList();
    }

    @Override
    public EntregadorResponseDTO recuperar(Long id) {
        Entregador entregador = entregadorRepository.findById(id)
                .orElseThrow(EntregadorNaoExisteException::new);

        return modelMapper.map(entregador, EntregadorResponseDTO.class);
    }

    @Override
    public List<EntregadorResponseDTO> recuperarPorEstabelecimentoId(Long estabelecimentoId) {
        return entregadorRepository.findAllByEstabelecimentosId(estabelecimentoId)
                .stream()
                .map(EntregadorResponseDTO::new)
                .toList();
    }

    @Override
    public EntregadorResponseDTO recuperar(Long id, Long estabelecimentoId) {
        Entregador entregador = entregadorRepository.findByIdAndEstabelecimentosId(id, estabelecimentoId)
                .orElseThrow(EntregadorNaoExisteException::new);

        return modelMapper.map(entregador, EntregadorResponseDTO.class);
    }

    @Override
    public AssociacaoResponseDTO requisitarAssociacao(String codigoAcesso,
            AssociacaoPostRequestDTO associacaoPostRequestDTO) {
        Long entregadorId = associacaoPostRequestDTO.getEntregadorId();

        Entregador entregador = recuperarEntregadorValidado(entregadorId, codigoAcesso);

        return estabelecimentoService.criarAssociacao(associacaoPostRequestDTO, entregador);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso) {
        entregadorValidacaoService.validarEntregadorAutenticado(entregadorId, codigoAcesso);

        return associacaoService.listarAssociacoesEntregador(entregadorId);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso,
            AssociacaoStatusEnum status) {
        entregadorValidacaoService.validarEntregadorAutenticado(entregadorId, codigoAcesso);

        return associacaoService.listarAssociacoesEntregador(entregadorId, status);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso,
            Optional<AssociacaoStatusEnum> status) {
        return status.map(actualStatus -> listarAssociacoesEntregador(entregadorId, codigoAcesso, actualStatus))
                .orElseGet(() -> listarAssociacoesEntregador(entregadorId, codigoAcesso));
    }

    @Override
    public EntregadorResponseDTO alterarDisponibilidade(Long entregadorId, String codigoAcesso, boolean disponivel) {
        Entregador entregador = recuperarEntregadorValidado(entregadorId, codigoAcesso);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        entregador.setDisponivel(disponivel);
        entregador.setDisponivelDesde(LocalDateTime.now());

        return modelMapper.map(entregadorRepository.save(entregador), EntregadorResponseDTO.class);
    }

    private Entregador recuperarEntregadorValidado(Long id, String codigoAcesso) {
        Entregador entregador = entregadorRepository.findById(id)
                .orElseThrow(EntregadorNaoExisteException::new);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return entregador;
    }
}
