package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.AssociacaoDecisaoEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorService;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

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
            EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso))
            throw new CodigoDeAcessoInvalidoException();

        modelMapper.map(estabelecimentoPostPutRequestDTO, estabelecimento);
        estabelecimentoRepository.save(estabelecimento);

        return new EstabelecimentoResponseDTO(estabelecimento,
                listarSabores(estabelecimento.getId(), estabelecimento.getCodigoAcesso())
                        .stream()
                        .collect(Collectors.toSet()));
    }

    @Override
    public EstabelecimentoResponseDTO criar(EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        Estabelecimento estabelecimento = modelMapper.map(estabelecimentoPostPutRequestDTO, Estabelecimento.class);

        estabelecimentoRepository.save(estabelecimento);

        return new EstabelecimentoResponseDTO(estabelecimento,
                listarSabores(estabelecimento.getId(), estabelecimento.getCodigoAcesso())
                        .stream()
                        .collect(Collectors.toSet()));
    }

    @Override
    public void remover(Long id, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        saborService.removerPorEstabelecimento(estabelecimento.getId());

        estabelecimentoRepository.delete(estabelecimento);
    }

    @Override
    public List<EstabelecimentoResponseDTO> listar() {
        List<Estabelecimento> estabelecimentos = estabelecimentoRepository.findAll();

        List<EstabelecimentoResponseDTO> estabelecimentosDTO = estabelecimentos.stream()
                .map(estabelecimento -> new EstabelecimentoResponseDTO(estabelecimento,
                        listarSabores(estabelecimento.getId(), estabelecimento.getCodigoAcesso())
                                .stream()
                                .collect(Collectors.toSet())))
                .collect(Collectors.toList());

        return estabelecimentosDTO;
    }

    @Override
    public EstabelecimentoResponseDTO recuperar(Long id) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        EstabelecimentoResponseDTO estabelecimentoResponseDTO = new EstabelecimentoResponseDTO(estabelecimento,
                listarSabores(estabelecimento.getId(), estabelecimento.getCodigoAcesso())
                        .stream()
                        .collect(Collectors.toSet()));

        return estabelecimentoResponseDTO;
    }

    @Override
    public SaborResponseDTO adicionarSabor(Long id, String codigoAcesso,
            SaborPostRequestDTO saborPostRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return saborService.criar(estabelecimento, saborPostRequestDTO);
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
    public SaborResponseDTO alterarSabor(Long id, String codigoAcesso, Long idSabor,
            SaborPutRequestDTO saborPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

            if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
                throw new CodigoDeAcessoInvalidoException();
            }

        return saborService.alterar(idSabor, saborPutRequestDTO);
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
    public SaborResponseDTO recuperarSabor(Long id, String codigoAcesso, Long idSabor) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return saborService.getSabor(idSabor, id);
    }

}
