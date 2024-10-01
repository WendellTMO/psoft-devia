package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.SaborNaoRegistradoException;
import com.ufcg.psoft.commerce.model.Estabelecimento;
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
    private EstabelecimentoValidacaoService estabelecimentoValidacaoService;

    @Override
    public SaborResponseDTO adicionarSabor(Long estabelecimentoId, String codigoAcesso,
            SaborPostRequestDTO saborPostRequestDTO) {
        Estabelecimento estabelecimento = estabelecimentoValidacaoService
                .recuperarEstabelecimentoValidado(estabelecimentoId, codigoAcesso);

        SaborResponseDTO saborCriado = saborService.criar(estabelecimento, saborPostRequestDTO); 

        estabelecimentoRepository.save(estabelecimento);

        return saborCriado;
    }

    @Override
    public void removerSabor(Long estabelecimentoId, String codigoAcesso, Long saborId) {
        estabelecimentoValidacaoService.validarEstabelecimentoAutenticado(estabelecimentoId, codigoAcesso);

        if(!estabelecimentoRepository.existsByIdAndSaboresId(estabelecimentoId, saborId)){
            throw new SaborNaoRegistradoException();
        }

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

        return saborService.listar(estabelecimentoId);
    }

    @Override
    public List<SaborResponseDTO> listarSabores(Long estabelecimentoId, TipoSaborEnum tipo) {
        estabelecimentoValidacaoService.validarExistenciaEstabelecimento(estabelecimentoId);

        return saborService.listar(estabelecimentoId, tipo);
    }

    @Override
    public SaborResponseDTO recuperarSabor(Long estabelecimentoId, String codigoAcesso, Long saborId) {
        estabelecimentoValidacaoService.validarEstabelecimentoAutenticado(estabelecimentoId, codigoAcesso);

        return saborService.recuperar(saborId, estabelecimentoId);
    }

}
