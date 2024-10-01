package com.ufcg.psoft.commerce.service.entregador;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.exception.EntregadorNaoExisteException;
import com.ufcg.psoft.commerce.exception.EntregadorNaoRegistradoException;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntregadorCRUDServiceImpl implements EntregadorCRUDService {

    @Autowired
    private EntregadorRepository entregadorRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EntregadorValidacaoService entregadorValidacaoService;

    @Override
    public EntregadorResponseDTO criar(EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        Entregador entregador = modelMapper.map(entregadorPostPutRequestDTO, Entregador.class);

        return modelMapper.map(entregadorRepository.save(entregador), EntregadorResponseDTO.class);
    }

    @Override
    public EntregadorResponseDTO recuperar(Long id) {
        Entregador entregador = entregadorRepository.findById(id)
                .orElseThrow(EntregadorNaoExisteException::new);

        return modelMapper.map(entregador, EntregadorResponseDTO.class);
    }

    @Override
    public EntregadorResponseDTO recuperar(Long id, Long estabelecimentoId) {
        Entregador entregador = entregadorRepository.findByIdAndEstabelecimentosId(id, estabelecimentoId)
                .orElseThrow(EntregadorNaoRegistradoException::new);

        return modelMapper.map(entregador, EntregadorResponseDTO.class);
    }

    @Override
    public List<EntregadorResponseDTO> listar() {
        List<Entregador> entregadores = entregadorRepository.findAll();

        return entregadores.stream()
                .map(EntregadorResponseDTO::new)
                .toList();
    }

    @Override
    public List<EntregadorResponseDTO> listarPorEstabelecimentoId(Long estabelecimentoId) {
        return entregadorRepository.findAllByEstabelecimentosId(estabelecimentoId)
                .stream()
                .map(EntregadorResponseDTO::new)
                .toList();
    }
    
    @Override
    public EntregadorResponseDTO alterar(Long id, String codigoAcesso,
            EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        Entregador entregador = entregadorValidacaoService.recuperarEntregadorValidado(id, codigoAcesso);

        modelMapper.map(entregadorPostPutRequestDTO, entregador);

        return modelMapper.map(entregadorRepository.save(entregador), EntregadorResponseDTO.class);
    }

    @Override
    public void remover(Long id, String codigoAcesso) {
        entregadorValidacaoService.validarEntregadorAutenticado(id, codigoAcesso);

        entregadorRepository.deleteById(id);
    }

}
