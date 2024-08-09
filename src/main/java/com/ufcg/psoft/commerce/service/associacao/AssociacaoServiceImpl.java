package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AssociacaoServiceImpl implements AssociacaoService {

    @Autowired
    AssociacaoRepository associacaoRepository;
    @Autowired
    ModelMapper modelMapper;

    @Override
    public AssociacaoResponseDTO createAssociacao(AssociacaoPostRequestDTO associacaoPostRequestDTO) {
        Associacao associacao = modelMapper.map(associacaoPostRequestDTO, Associacao.class);

        associacaoRepository.save(associacao);

        return modelMapper.map(associacao, AssociacaoResponseDTO.class);
    }
}
