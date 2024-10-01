package com.ufcg.psoft.commerce.service.cliente;

import com.ufcg.psoft.commerce.dto.cliente.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteListResponseDTO;

import java.util.List;

public interface ClienteCRUDService {

    ClienteDetailResponseDTO criar(ClientePostPutRequestDTO clientePostPutRequestDTO);

    ClienteDetailResponseDTO recuperar(Long id);

    List<ClienteListResponseDTO> listar();

    ClienteDetailResponseDTO alterar(Long id, String codigoAcesso, ClientePostPutRequestDTO clientePostPutRequestDTO);

    void remover(Long id, String codigoAcesso);
}
