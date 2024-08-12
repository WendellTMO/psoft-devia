package com.ufcg.psoft.commerce.dto.estabelecimento;

import java.util.Set;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import jakarta.validation.constraints.NotNull;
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
    @NotNull(message = "O estabelecimento deve ter entregadores.")
    private Set<EntregadorResponseDTO> entregadores;

    // @JsonProperty("sabores")
    // @NotNull(message = "O estabelecimento deve ser capaz de oferecer sabores.")
    // private Set<Sabor> sabores;

    public EstabelecimentoResponseDTO(Estabelecimento estabelecimento) {
        this.id = estabelecimento.getId();
        this.entregadores = estabelecimento.getEntregadores().stream()
                .map(EntregadorResponseDTO::new).collect(Collectors.toSet());
        // this.sabores = estabelecimento.getSabores().stream()
        // .map(SaborResponseDTO::new).collect(Collectors.toSet());
    }
}
