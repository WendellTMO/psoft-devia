package com.ufcg.psoft.commerce.service.veiculo;

import org.modelmapper.ModelMapper;;

import com.ufcg.psoft.commerce.dto.veiculo.VeiculoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.veiculo.VeiculoResponseDTO;
import com.ufcg.psoft.commerce.exception.veiculo.VeiculoNaoExisteException;
import com.ufcg.psoft.commerce.model.Veiculo;
import com.ufcg.psoft.commerce.repository.VeiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VeiculoServiceImpl implements VeiculoService {

    @Autowired
    VeiculoRepository veiculoRepository;
    @Autowired
    ModelMapper modelMapper;

    @Override
    public VeiculoResponseDTO alterar(Long id, VeiculoPostPutRequestDTO veiculoPostPutRequestDTO) {
        Veiculo vc = veiculoRepository.findById(id).orElseThrow(VeiculoNaoExisteException::new);
        modelMapper.map(veiculoPostPutRequestDTO, vc);
        veiculoRepository.save(vc);
        return modelMapper.map(vc, VeiculoResponseDTO.class);
    }

    @Override
    public VeiculoResponseDTO criar(VeiculoPostPutRequestDTO veiculoPostPutRequestDTO) {
        Veiculo vc = modelMapper.map(veiculoPostPutRequestDTO, Veiculo.class);
        veiculoRepository.save(vc);
        return modelMapper.map(vc, VeiculoResponseDTO.class);
    }

    @Override
    public void remover(Long id) {
        Veiculo vc = veiculoRepository.findById(id).orElseThrow(VeiculoNaoExisteException::new);
        veiculoRepository.delete(vc);
    }

    @Override
    public VeiculoResponseDTO recuperar(Long id) {
        Veiculo vc = veiculoRepository.findById(id).orElseThrow(VeiculoNaoExisteException::new);
        return new VeiculoResponseDTO(vc);
    }
    
}
