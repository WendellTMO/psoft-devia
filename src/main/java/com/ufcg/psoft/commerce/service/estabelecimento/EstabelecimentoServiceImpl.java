package com.ufcg.psoft.commerce.service.estabelecimento;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorService;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EstabelecimentoServiceImpl implements EstabelecimentoService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private EntregadorService entregadorService;

    // @Autowired TODO:
    // private SaborRepository saborRepository;

    @Override
    public EstabelecimentoResponseDTO alterar(Long id, String codigoAcesso,
            EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        for (EntregadorResponseDTO entregadorResponseDTO : estabelecimentoPostPutRequestDTO.getEntregadores()) {
            entregadorService.recuperar(entregadorResponseDTO.getId()); // TODO: Maybe we should create another method
                                                                        // for these situations?
        }

        estabelecimentoRepository.save(estabelecimento);

        EstabelecimentoResponseDTO estabelecimentoResponseDTO = modelMapper.map(estabelecimento,
                EstabelecimentoResponseDTO.class);

        return estabelecimentoResponseDTO;
    }

    @Override
    public EstabelecimentoResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        // Set<SaborPostPutRequestDTO> sabores =
        // estabelecimentoPostPutRequestDTO.getSabores();
        Set<EntregadorResponseDTO> entregadores = estabelecimentoPostPutRequestDTO.getEntregadores();
        Estabelecimento estabelecimento = modelMapper.map(estabelecimentoPostPutRequestDTO, Estabelecimento.class);

        // This will check if the entregadores associated with the Estabelecimento
        // object do exist.
        for (EntregadorResponseDTO entregador : entregadores) {
            entregadorService.recuperar(entregador.getId()); // TODO: Maybe we should create another method for these
                                                             // situations?
        }

        estabelecimentoRepository.save(estabelecimento);
        EstabelecimentoResponseDTO estabelecimentoResponseDTO = modelMapper.map(estabelecimento,
                EstabelecimentoResponseDTO.class);

        return estabelecimentoResponseDTO;
    }

    @Override
    public void remover(Long id, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        estabelecimentoRepository.delete(estabelecimento);
    }

    @Override
    public List<EstabelecimentoResponseDTO> listar() {
        List<Estabelecimento> estabelecimentos = estabelecimentoRepository.findAll();

        List<EstabelecimentoResponseDTO> estabelecimentosDTO = estabelecimentos.stream()
                .map(EstabelecimentoResponseDTO::new)
                .collect(Collectors.toList());

        return estabelecimentosDTO;
    }

    @Override
    public EstabelecimentoResponseDTO recuperar(Long id) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        EstabelecimentoResponseDTO estabelecimentoResponseDTO = modelMapper.map(estabelecimento,
                EstabelecimentoResponseDTO.class);

        return estabelecimentoResponseDTO;
    }

}
