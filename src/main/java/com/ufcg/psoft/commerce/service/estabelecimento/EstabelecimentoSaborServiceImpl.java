package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EstabelecimentoNaoExisteException;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

@Service
public class EstabelecimentoSaborServiceImpl implements EstabelecimentoSaborService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    private SaborService saborService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EstabelecimentoValidacaoService estabelecimentoValidacaoService;

    @Override
    public SaborResponseDTO adicionarSabor(Long estabelecimentoId, String codigoAcesso,
            SaborPostRequestDTO saborPostRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoRepository.findById(estabelecimentoId)
                .orElseThrow(EstabelecimentoNaoExisteException::new);

        if (!estabelecimento.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        Sabor sabor = modelMapper.map(saborPostRequestDTO, Sabor.class);
        estabelecimento.addSabor(sabor);

        estabelecimentoRepository.save(estabelecimento);

        return modelMapper.map(sabor, SaborResponseDTO.class);
    }

    @Override
    public void removerSabor(Long estabelecimentoId, String codigoAcesso, Long saborId) {
        estabelecimentoValidacaoService.validarEstabelecimentoAutenticado(estabelecimentoId, codigoAcesso);

        saborService.remover(saborId);
    }

    @Override
    public SaborResponseDTO alterarSabor(Long estabelecimentoId, String codigoAcesso, Long saborId,
            SaborPutRequestDTO saborPutRequestDTO) {
        estabelecimentoValidacaoService.validarEstabelecimentoAutenticado(estabelecimentoId, codigoAcesso);

        return saborService.alterar(saborId, saborPutRequestDTO);
    }

    @Override
    public List<SaborResponseDTO> listarSabores(Long estabelecimentoId) {
        estabelecimentoValidacaoService.validarExistenciaEstabelecimento(estabelecimentoId);

        return saborService.recuperar(estabelecimentoId)
                .stream()
                .toList();
    }

    @Override
    public List<SaborResponseDTO> listarSabores(Long estabelecimentoId, TipoSaborEnum tipo) {
        estabelecimentoValidacaoService.validarExistenciaEstabelecimento(estabelecimentoId);

        return saborService.recuperar(estabelecimentoId, tipo)
                .stream()
                .toList();
    }

    @Override
    public SaborResponseDTO recuperarSabor(Long estabelecimentoId, String codigoAcesso, Long saborId) {
        estabelecimentoValidacaoService.validarEstabelecimentoAutenticado(estabelecimentoId, codigoAcesso);

        return saborService.recuperar(saborId, estabelecimentoId);
    }

}
