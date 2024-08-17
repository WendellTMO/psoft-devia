package com.ufcg.psoft.commerce.service.sabor;

import com.ufcg.psoft.commerce.repository.SaborRepository;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.SaborNaoExisteException;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SaborServiceImpl implements SaborService {
    @Autowired
    private SaborRepository repository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    public SaborResponseDTO alterar(Long id, SaborPostPutRequestDTO saborPostPutDTO) {
        Sabor sabor = repository.findById(id).orElseThrow(SaborNaoExisteException::new);
        
        modelMapper.map(saborPostPutDTO, sabor);
        
        repository.save(sabor);
        
        return new SaborResponseDTO(sabor);
    }

    @Override
    public SaborResponseDTO criar(SaborPostPutRequestDTO saborRequestDTO) {
        Sabor sabor = new Sabor();
        modelMapper.map(saborRequestDTO, sabor);
        repository.save(sabor);
        return new SaborResponseDTO(sabor);
    }

    @Override
    public void remover(Long id) {
        Sabor sabor = repository.findById(id).orElseThrow(SaborNaoExisteException::new);

        repository.delete(sabor);
    }

    @Override
    public Set<SaborResponseDTO> getSabores(Long estabelecimentoId, TipoSaborEnum tipoSabor) {
        return repository.findAllByEstabelecimentoIdAndTipo(estabelecimentoId, tipoSabor)
                        .stream()
                        .map(SaborResponseDTO::new)
                        .collect(Collectors.toSet());
    }

    @Override
    public Set<SaborResponseDTO> getSabores(Long estabelecimentoId) {
        return repository.findAllByEstabelecimentoId(estabelecimentoId)
                        .stream()
                        .map(SaborResponseDTO::new)
                        .collect(Collectors.toSet());
    }

    @Override
    public Optional<SaborResponseDTO> getSabor(Long idSabor, Long idEstabelecimento) {
        return repository.findByIdAndEstabelecimentoId(idSabor, idEstabelecimento)
                        .map(SaborResponseDTO::new);
    }

    @Override
    public Set<SaborResponseDTO> getSabores(Long estabelecimentoId, Boolean disponivel) {
        return repository.findAllByEstabelecimentoIdAndDisponivel(estabelecimentoId, disponivel)
                        .stream()
                        .map(SaborResponseDTO::new)
                        .collect(Collectors.toSet());
    }
}
