package com.ufcg.psoft.commerce.service.cliente;

import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoSaborService;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;

@Service
public class ClienteSaborServiceImpl implements ClienteSaborService {

    @Autowired
    private SaborService saborService;

    @Autowired
    private EstabelecimentoSaborService estabelecimentoSaborService;

    @Autowired
    private ClienteValidacaoService clienteValidacaoService;

    public SaborResponseDTO demonstrarInteresseSabor(Long id, Long saborId, String codigoAcesso) {
        Cliente cliente = clienteValidacaoService.recuperarClienteValidado(id, codigoAcesso);

        return saborService.inscreverClienteInteressado(saborId, cliente);
    }
    
    @Override
    public List<SaborResponseDTO> visualizarCardapio(Long idEstabecimento,
            Optional<TipoSaborEnum> tipo) {
        return tipo.map(actualTipo -> estabelecimentoSaborService.listarSabores(idEstabecimento, actualTipo))
                .orElseGet(() -> estabelecimentoSaborService.listarSabores(idEstabecimento));
    }

    @Override
    public List<SaborResponseDTO> visualizarInteressesSabor(Long id, String codigoAcesso) {
        clienteValidacaoService.validarClienteAutenticado(id, codigoAcesso);

        return saborService.recuperarInteressesCliente(id);
    }

}