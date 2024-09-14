package com.ufcg.psoft.commerce.service.sabor;

import java.util.List;

import org.springframework.stereotype.Service;


import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Pizza;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

@Service
public interface SaborService {

    SaborResponseDTO alterar(Long id, SaborPutRequestDTO saborPutRequestDTO);

    void remover(Long id);

    void removerPorEstabelecimento(Long estabelecimentoId);

    List<SaborResponseDTO> recuperar(Long estabelecimentoId);

    List<SaborResponseDTO> recuperar(Long estabelecimentoId, TipoSaborEnum tipoSabor);

    SaborResponseDTO recuperar(Long id, Long estabelecimentoId);

    boolean existe(Long id, Long estabelecimentoId);

    void validarExistenciaSaboresPizzas(List<Pizza> pizzas, Long estabelecimentoId);

    SaborResponseDTO adicionarClienteInteressado(Long id, Cliente cliente);

    List<SaborResponseDTO> recuperarInteressesCliente(Long clienteId);
}
