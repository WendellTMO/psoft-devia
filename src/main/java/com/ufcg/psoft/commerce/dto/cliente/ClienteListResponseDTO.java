package com.ufcg.psoft.commerce.dto.cliente;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Cliente;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteListResponseDTO {
    
    @JsonProperty("id")
    private Long id;

    @JsonProperty("nome")
    private String nome;

    public ClienteListResponseDTO(Cliente cliente){
        this.id = cliente.getId();
        this.nome = cliente.getNome();
    }
}
