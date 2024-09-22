package com.ufcg.psoft.commerce.service.sabor;

import com.ufcg.psoft.commerce.repository.SaborRepository;

import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pizza;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.SaborNaoExisteException;
import com.ufcg.psoft.commerce.exception.SaborDisponivelException;

import org.modelmapper.ModelMapper;

import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Stream;

@Service
public class SaborServiceImpl implements SaborService {
    @Autowired
    private SaborRepository repository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    public SaborResponseDTO alterar(Long id, SaborPutRequestDTO saborPutRequestDTO) {
        Sabor sabor = repository.findById(id).orElseThrow(SaborNaoExisteException::new);
        
        sabor.setDisponivel(saborPutRequestDTO.getDisponivel());
        modelMapper.map(saborPutRequestDTO, sabor);
        
        return modelMapper.map(repository.save(sabor), SaborResponseDTO.class);
    }

    @Override 
    public void remover(Long id) {
        Sabor sabor = repository.findById(id).orElseThrow(SaborNaoExisteException::new);

        sabor.getClientesInteressados().clear();

        repository.delete(sabor);
    }

    @Override
    public List<SaborResponseDTO> recuperar(Long estabelecimentoId, TipoSaborEnum tipoSabor) {
        return repository.findAllByEstabelecimentoIdAndTipoOrderByDisponivelDesc(estabelecimentoId, tipoSabor)
                .stream()
                .map(SaborResponseDTO::new)
                .toList();
    }

    @Override
    public List<SaborResponseDTO> recuperar(Long estabelecimentoId) {
        return repository.findAllByEstabelecimentoIdOrderByDisponivelDesc(estabelecimentoId)
                .stream()
                .map(SaborResponseDTO::new)
                .toList();
    }

    @Override
    public SaborResponseDTO recuperar(Long saborId, Long estabelecimentoId) {
        Sabor sabor = repository.findByIdAndEstabelecimentoId(saborId, estabelecimentoId)
                .orElseThrow(SaborNaoExisteException::new);

        return modelMapper.map(sabor, SaborResponseDTO.class);
    }

    @Override
    public void removerTodosPorEstabelecimento(Long id) {
        repository.deleteAllByEstabelecimentoId(id);
    }

    public boolean existe(Long id, Long estabelecimentoId) {
        return repository.existsByIdAndEstabelecimentoId(id, estabelecimentoId);
    }

    @Override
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

    @Override
    public SaborResponseDTO inscreverClienteInteressado(Long id, Cliente cliente) {
        Sabor sabor = repository.findById(id)
                .orElseThrow(SaborNaoExisteException::new);

        if (sabor.isDisponivel()) {
            throw new SaborDisponivelException();
        }
        
        sabor.getClientesInteressados().add(cliente);

        return modelMapper.map(repository.save(sabor), SaborResponseDTO.class);
    }

    @Override
    public List<SaborResponseDTO> recuperarInteressesCliente(Long clienteId) {
        return repository.findAllByClientesInteressadosId(clienteId)
                .stream()
                .map(SaborResponseDTO::new)
                .toList();
    }

    @Override
    public SaborResponseDTO criar(Estabelecimento estabelecimento, SaborPostRequestDTO saborPostRequestDTO) {
        Sabor sabor = modelMapper.map(saborPostRequestDTO, Sabor.class);
        sabor.setEstabelecimento(estabelecimento);

        return modelMapper.map(repository.save(sabor), SaborResponseDTO.class);
    }
}
