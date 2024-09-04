package com.ufcg.psoft.commerce.service.sabor;

import com.ufcg.psoft.commerce.repository.SaborRepository;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pizza;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.SaborNaoExisteException;

import org.modelmapper.ModelMapper;

import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class SaborServiceImpl implements SaborService {
    @Autowired
    private SaborRepository repository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    public SaborResponseDTO alterar(Long id, SaborPutRequestDTO saborPostPutDTO) {
        Sabor sabor = repository.findById(id).orElseThrow(SaborNaoExisteException::new);

        modelMapper.map(saborPostPutDTO, sabor);

        repository.save(sabor);

        return modelMapper.map(repository.save(sabor), SaborResponseDTO.class);
    }

    @Override
    public void remover(Long id) {
        Sabor sabor = repository.findById(id).orElseThrow(SaborNaoExisteException::new);

        repository.delete(sabor);
    }

    @Override
    public Set<SaborResponseDTO> recuperar(Long estabelecimentoId, TipoSaborEnum tipoSabor) {
        return repository.findAllByEstabelecimentoIdAndTipo(estabelecimentoId, tipoSabor)
                .stream()
                .map(SaborResponseDTO::new)
                .collect(Collectors.toSet());
    }

    @Override
    public Set<SaborResponseDTO> recuperar(Long estabelecimentoId) {
        return repository.findAllByEstabelecimentoId(estabelecimentoId)
                .stream()
                .map(SaborResponseDTO::new)
                .collect(Collectors.toSet());
    }

    @Override
    public SaborResponseDTO recuperar(Long saborId, Long estabelecimentoId) {
        Sabor sabor = repository.findByIdAndEstabelecimentoId(saborId, estabelecimentoId)
                .orElseThrow(SaborNaoExisteException::new);

        return modelMapper.map(sabor, SaborResponseDTO.class);
    }

    @Override
    public Set<SaborResponseDTO> recuperar(Long estabelecimentoId, Boolean disponivel) {
        return repository.findAllByEstabelecimentoIdAndDisponivel(estabelecimentoId, disponivel)
                .stream()
                .map(SaborResponseDTO::new)
                .collect(Collectors.toSet());
    }

    @Override
    public SaborResponseDTO criar(Estabelecimento estabelecimento, SaborPostRequestDTO saborPostRequestDTO) {
        Sabor sabor = new Sabor();
        modelMapper.map(saborPostRequestDTO, sabor);
        sabor.setEstabelecimento(estabelecimento);
        repository.save(sabor);
        return new SaborResponseDTO(sabor);

    }

    @Override
    public void removerPorEstabelecimento(Long id) {
        repository.deleteByEstabelecimentoId(id);
    }

    @Override
    public boolean existe(Long id, Long estabelecimentoId) {
        return repository.existsByIdAndEstabelecimentoId(id, estabelecimentoId);
    }

    public void validarExistenciaSaboresPizzas(List<Pizza> pizzas, Long estabelecimentoId) {
        pizzas.forEach(pizza -> {
            Stream.of(pizza.getSaborUm(), pizza.getSaborDois())
                    .filter(Objects::nonNull)
                    .filter(sabor -> !existe(sabor.getId(), estabelecimentoId))
                    .findAny()
                    .ifPresent(sabor -> {
                        throw new SaborNaoExisteException("O sabor '" + sabor.getNome() + "' com id " + sabor.getId()
                                + " nao eh oferecido pelo estabelecimento com id " + estabelecimentoId + ".");
                    });
        });
    }
}
