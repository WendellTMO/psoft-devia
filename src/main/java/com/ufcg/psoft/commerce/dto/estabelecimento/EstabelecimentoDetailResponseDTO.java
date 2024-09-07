package com.ufcg.psoft.commerce.dto.estabelecimento;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Estabelecimento;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstabelecimentoDetailResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("nome")
    private String nome;

    @JsonProperty("entregadores")
    private Set<EntregadorResponseDTO> entregadores;

    @JsonProperty("sabores")
    private List<SaborResponseDTO> sabores;

    public EstabelecimentoDetailResponseDTO(Estabelecimento estabelecimento) {
        this.id = estabelecimento.getId();
        this.nome = estabelecimento.getNome();
        this.entregadores = estabelecimento.getEntregadores().stream()
                .map(EntregadorResponseDTO::new).collect(Collectors.toSet());
        this.sabores = estabelecimento.getSabores().stream()
                .map(SaborResponseDTO::new).toList();
    }
}
