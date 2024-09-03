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
public class EstabelecimentoResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("entregadores")
    private Set<EntregadorResponseDTO> entregadores;

    @JsonProperty("sabores")
    private List<SaborResponseDTO> sabores;

    public EstabelecimentoResponseDTO(Estabelecimento estabelecimento, List<SaborResponseDTO> sabores) {
        this.id = estabelecimento.getId();
        this.entregadores = estabelecimento.getEntregadores().stream()
                .map(EntregadorResponseDTO::new).collect(Collectors.toSet());
        this.sabores = sabores;
    }
}
