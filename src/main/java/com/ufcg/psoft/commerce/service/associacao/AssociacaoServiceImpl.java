package com.ufcg.psoft.commerce.service.associacao;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AssociacaoServiceImpl implements AssociacaoService {

    @Autowired
    AssociacaoRepository associacaoRepository;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    private EntregadorRepository entregadorRepository;
    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Override
    public AssociacaoResponseDTO createAssociacao(AssociacaoPostRequestDTO associacaoPostRequestDTO) {
        Long entregadorId = associacaoPostRequestDTO.getEntregadorId();
        Long estabelecimentoId = associacaoPostRequestDTO.getEstabelecimentoId();

        Entregador entregador = entregadorRepository.findById(entregadorId).orElseThrow(EntregadorNaoExisteException::new);
        String codigoAcesso = associacaoPostRequestDTO.getCodigoAcesso();

        if (!entregador.getCodigo().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId).orElseThrow(EstabelecimentoNaoExisteException::new);
        Associacao associacao = Associacao.builder()
                .entregador(entregador)
                .estabelecimento(estabelecimento)
                .build();

        associacaoRepository.save(associacao);
        return modelMapper.map(associacao, AssociacaoResponseDTO.class);
    }
}
