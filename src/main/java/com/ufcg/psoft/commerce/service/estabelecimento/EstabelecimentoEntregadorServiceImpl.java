package com.ufcg.psoft.commerce.service.estabelecimento;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.service.entregador.EntregadorCRUDService;

@Service
public class EstabelecimentoEntregadorServiceImpl implements EstabelecimentoEntregadorService {

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    private EntregadorCRUDService entregadorCRUDService;

    @Autowired
    private EstabelecimentoValidacaoService estabelecimentoValidacaoService;

    @Override
    public List<EntregadorResponseDTO> listarEntregadores(Long id, String codigoAcesso) {
        estabelecimentoValidacaoService.validarExistenciaEstabelecimento(id);

        return entregadorCRUDService.listarPorEstabelecimentoId(id);
    }

    @Override
    public List<EntregadorResponseDTO> adicionarEntregador(Long id, String codigoAcesso, Entregador entregador) {
        Estabelecimento estabelecimento = estabelecimentoValidacaoService.recuperarEstabelecimentoValidado(id, codigoAcesso);

        estabelecimento.addEntregador(entregador);
        
        estabelecimento = estabelecimentoRepository.save(estabelecimento);

        return estabelecimento.getEntregadores()
                .stream()
                .map(EntregadorResponseDTO::new)
                .toList();
    }

    @Override
    // TODO: Should return a List?
    public void removerEntregador(Long id, String codigoAcesso, Entregador entregador) {
        Estabelecimento estabelecimento = estabelecimentoValidacaoService.recuperarEstabelecimentoValidado(id, codigoAcesso);

        estabelecimento.removeEntregador(entregador);
        estabelecimentoRepository.save(estabelecimento);
    }

}
