package com.ufcg.psoft.commerce.service.sabor;

import com.ufcg.psoft.commerce.repository.SaborRepository;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSabor;
import com.ufcg.psoft.commerce.dto.sabor.SaborRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.SaborNaoExisteException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SaborServiceImpl implements SaborService {
    @Autowired
    private SaborRepository repository;


    @Override
    public SaborResponseDTO alterar(Long id, SaborRequestDTO saborRequestDTO) {
        Optional<Sabor> sabor = repository.findById(id);
        
        if (!sabor.isPresent()) {
            throw new SaborNaoExisteException();
        }

        Sabor novoSabor = sabor.get();
        
        novoSabor.setNome(saborRequestDTO.getNome());
        novoSabor.setTipo(saborRequestDTO.getTipo());
        novoSabor.setValorG(saborRequestDTO.getValorG());
        novoSabor.setValorM(saborRequestDTO.getValorM());
        novoSabor.setEstabelecimentoId(saborRequestDTO.getEstabelecimentoId());
        
        repository.save(novoSabor);
        
        return new SaborResponseDTO(novoSabor);
    }

    @Override
    public SaborResponseDTO criar(SaborRequestDTO saborRequestDTO) {
        Sabor sabor = new Sabor(saborRequestDTO.getNome(), saborRequestDTO.getTipo(), saborRequestDTO.getValorG(), saborRequestDTO.getValorM(), saborRequestDTO.getEstabelecimentoId());
        
        repository.save(sabor);
        
        return new SaborResponseDTO(sabor);
    }

    @Override
    public void remover(Long id) {
        Optional<Sabor> saborOptional = repository.findById(id);

        if (!saborOptional.isPresent()) {
            throw new SaborNaoExisteException();
        }

        repository.delete(saborOptional.get());
    }

    @Override
    public Set<SaborResponseDTO> getSaboresByEstabelecimentoIdAndTipo(Long estabelecimentoId, TipoSabor tipoSabor) {
        return repository.findAllByEstabelecimentoIdAndTipo(estabelecimentoId, tipoSabor)
                        .stream()
                        .map(SaborResponseDTO::new)
                        .collect(Collectors.toSet());
    }

    @Override
    public Set<SaborResponseDTO> getSaboresByEstabelecimentoId(Long estabelecimentoId) {
        return repository.findAllByEstabelecimentoId(estabelecimentoId)
                        .stream()
                        .map(SaborResponseDTO::new)
                        .collect(Collectors.toSet());
    }

    @Override
    public Optional<SaborResponseDTO> getSaborByIdAndEstabelecimentoId(Long idSabor, Long idEstabelecimento) {
        return repository.findByIdAndEstabelecimentoId(idSabor, idEstabelecimento)
                        .map(SaborResponseDTO::new);
    }
}
