package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorService;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

import jakarta.transaction.Transactional;

@Service
public class EstabelecimentoServiceImpl implements EstabelecimentoService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private EntregadorService entregadorService;

    @Autowired
    private SaborService saborService;

    @Override
    public EstabelecimentoResponseDTO alterar(Long id, String codigoAcesso,
            EstabelecimentoPostPatchRequestDTO estabelecimentoPostPatchRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso))
            throw new CodigoDeAcessoInvalidoException();

        modelMapper.map(estabelecimentoPostPatchRequestDTO, estabelecimento);
        estabelecimentoRepository.save(estabelecimento);

        return modelMapper.map(estabelecimento, EstabelecimentoResponseDTO.class);
    }

    @Override
    public EstabelecimentoResponseDTO criar(EstabelecimentoPostPatchRequestDTO estabelecimentoPostPatchRequestDTO) {
        Estabelecimento estabelecimento = modelMapper.map(estabelecimentoPostPatchRequestDTO, Estabelecimento.class);

        estabelecimentoRepository.save(estabelecimento);

        return modelMapper.map(estabelecimento, EstabelecimentoResponseDTO.class);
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

        Set<SaborResponseDTO> saborResponseDTOs = saborService.getSabores(id);
        Set<Sabor> sabores = saborResponseDTOs.stream()
                .map(saborResponseDTO -> modelMapper.map(saborResponseDTO, Sabor.class))
                .collect(Collectors.toSet());
        
        estabelecimento.setSabores(sabores);

        EstabelecimentoResponseDTO estabelecimentoResponseDTO = modelMapper.map(estabelecimento,
                EstabelecimentoResponseDTO.class);

        return estabelecimentoResponseDTO;
    }

    @Transactional
    @Override
    public EstabelecimentoResponseDTO adicionarSabor(Long id, String codigoAcesso,
            SaborPostPutRequestDTO saborPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        Sabor novoSabor = modelMapper.map(saborPostPutRequestDTO, Sabor.class);
        estabelecimento.addSabor(novoSabor);
        estabelecimentoRepository.save(estabelecimento);

        return modelMapper.map(estabelecimento, EstabelecimentoResponseDTO.class);
    }

    @Override
    public void removerSabor(Long id, String codigoAcesso, Long idSabor) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        saborService.remover(idSabor);
    }

    @Override
    public EstabelecimentoResponseDTO alterarSabor(Long id, String codigoAcesso, Long idSabor,
            SaborPostPutRequestDTO saborPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        saborService.alterar(idSabor, saborPostPutRequestDTO);
        estabelecimento = estabelecimentoRepository.findById(id).get();

        EstabelecimentoResponseDTO estabelecimentoResponseDTO = modelMapper.map(estabelecimento,
                EstabelecimentoResponseDTO.class);

        return estabelecimentoResponseDTO;
    }

    @Override
    public List<SaborResponseDTO> listarSabores(Long id, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return saborService.getSabores(id).stream()
                .collect(Collectors.toList());
    }

    @Override
    public List<SaborResponseDTO> listarSaboresPorTipo(Long id, TipoSaborEnum tipo, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return saborService.getSabores(id).stream()
                .filter(sabor -> sabor.getTipo().equals(tipo))
                .collect(Collectors.toList());
    }
}
