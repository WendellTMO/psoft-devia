package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;
import java.util.ArrayList;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

@Service
public class EstabelecimentoSaborServiceImpl implements EstabelecimentoSaborService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private SaborService saborService;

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
    public void removerSabor(Long id, String codigoAcesso, Long saborId) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        saborService.remover(saborId);
    }

    @Override
    public SaborResponseDTO alterarSabor(Long id, String codigoAcesso, Long saborId,
            SaborPutRequestDTO saborPutRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return saborService.alterar(saborId, saborPutRequestDTO);
    }

    @Override
    public List<SaborResponseDTO> listarSabores(Long id, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        List<SaborResponseDTO> disponiveis = saborService.getSabores(id, true)
                            .stream()
                            .toList();

        List<SaborResponseDTO> indisponiveis = saborService.getSabores(id, false)
                            .stream()
                            .toList();

        List<SaborResponseDTO> allSabores = new ArrayList<>();
        allSabores.addAll(disponiveis);
        allSabores.addAll(indisponiveis);
            
        return allSabores;
    }

    @Override
    public SaborResponseDTO recuperarSabor(Long id, String codigoAcesso, Long saborId) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return saborService.getSabor(saborId, id);
    }

    @Override
    public List<SaborResponseDTO> listarSaboresPorTipo(Long id, TipoSaborEnum tipo, String codigoAcesso) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(id)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        return saborService.getSabores(id, tipo)
                .stream()
                .toList();
    }

}
