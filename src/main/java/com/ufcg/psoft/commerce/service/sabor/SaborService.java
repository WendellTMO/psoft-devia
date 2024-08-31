package com.ufcg.psoft.commerce.service.sabor;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

@Service
public interface SaborService {

    SaborResponseDTO criar(Estabelecimento estabelecimento, SaborPostRequestDTO saborPostRequestDTO);

    SaborResponseDTO alterar(Long id, SaborPutRequestDTO saborPutRequestDTO);

    void notificarClientesInteressados(Sabor sabor);

    void remover(Long id);

    void removerPorEstabelecimento(Long estabelecimentoId);

    Set<SaborResponseDTO> recuperar(Long estabelecimentoId);

    Set<SaborResponseDTO> recuperar(Long estabelecimentoId, TipoSaborEnum tipoSabor);

    Set<SaborResponseDTO> recuperar(Long estabelecimentoId, Boolean disponivel);

    SaborResponseDTO recuperar(Long id, Long estabelecimentoId);

    Sabor recuperarSabor(Long id);

    void adicionarClienteInteressado(Long id, Cliente cliente);
}
