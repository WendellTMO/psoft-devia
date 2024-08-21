package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.exception.AssociacaoJaExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.exception.VeiculoJaCadastrado;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Veiculo;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;
import com.ufcg.psoft.commerce.repository.VeiculoRepository;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoCRUDService;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EntregadorServiceImpl implements EntregadorService {

    @Autowired
    private EntregadorRepository entregadorRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Autowired
    private EstabelecimentoCRUDService estabelecimentoService;

    @Override
    public EntregadorResponseDTO alterar(Long id, EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        Entregador entregador = entregadorRepository.findById(id).orElseThrow(EntregadorNaoExisteException::new);
        String codigoAcesso = entregadorPostPutRequestDTO.getCodigoAcesso();

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
        modelMapper.map(entregadorPostPutRequestDTO, entregador);
        entregadorRepository.save(entregador);

        return modelMapper.map(entregador, EntregadorResponseDTO.class);
    }

    @Override
    public EntregadorResponseDTO criar(EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        Veiculo veiculo = modelMapper.map(entregadorPostPutRequestDTO.getVeiculo(), Veiculo.class);
        Entregador entregador = modelMapper.map(entregadorPostPutRequestDTO, Entregador.class);

        if (veiculo.getId() != null) {
            veiculoRepository.findById(veiculo.getId())
                    .orElseThrow(VeiculoJaCadastrado::new);
        } else {
            veiculoRepository.save(veiculo);
        }

        entregadorRepository.save(entregador);
        return modelMapper.map(entregador, EntregadorResponseDTO.class);
    }

    @Override
    public void remover(Long id, String codigoAcesso) {
        Entregador entregador = entregadorRepository.findById(id).orElseThrow(EntregadorNaoExisteException::new);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        entregadorRepository.delete(entregador);
    }

    @Override
    public List<EntregadorResponseDTO> listar() {
        List<Entregador> entregadores = entregadorRepository.findAll();

        return entregadores.stream()
                .map(EntregadorResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public EntregadorResponseDTO recuperar(Long id) {
        Entregador entregador = entregadorRepository.findById(id).orElseThrow(EntregadorNaoExisteException::new);

        return modelMapper.map(entregador, EntregadorResponseDTO.class);
    }

    @Override
    public List<EntregadorResponseDTO> recuperarPorEstabelecimentoId(Long estabelecimentoId) {
        return entregadorRepository.findAllByEstabelecimentos_Id(estabelecimentoId).stream()
                .map(EntregadorResponseDTO::new).toList();
    }

    @Override
    public EntregadorResponseDTO recuperar(Long id, Long estabelecimentoId) {
        Entregador entregador = entregadorRepository.findByIdAndEstabelecimentos_Id(id, estabelecimentoId)
                .orElseThrow(EntregadorNaoExisteException::new);

        return modelMapper.map(entregador, EntregadorResponseDTO.class);
    }

    @Override
    public AssociacaoResponseDTO criarAssociacao(AssociacaoPostRequestDTO associacaoPostRequestDTO) {
        Long entregadorId = associacaoPostRequestDTO.getEntregadorId();
        String codigoAcesso = associacaoPostRequestDTO.getCodigoAcesso();

        Entregador entregador = entregadorRepository.findById(entregadorId)
            .orElseThrow(EntregadorNaoExisteException::new);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
        
        return estabelecimentoService.criarAssociacao(associacaoPostRequestDTO, entregador);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, String codigoAcesso) {
        Entregador entregador = entregadorRepository.findById(entregadorId)
            .orElseThrow(EntregadorNaoExisteException::new);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return estabelecimentoService.listarAssociacoesEntregador(entregadorId);
    }

    @Override
    public List<AssociacaoResponseDTO> listarAssociacoesEntregador(Long entregadorId, AssociacaoStatusEnum status, String codigoAcesso) {
        Entregador entregador = entregadorRepository.findById(entregadorId)
            .orElseThrow(EntregadorNaoExisteException::new);

        if (!entregador.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return estabelecimentoService.listarAssociacoesEntregador(entregadorId, status);

    }
}
