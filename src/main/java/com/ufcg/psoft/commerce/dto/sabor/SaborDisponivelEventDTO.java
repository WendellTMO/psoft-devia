package com.ufcg.psoft.commerce.dto.sabor;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaborDisponivelEventDTO {
    @JsonProperty("clienteNome")
    @NotNull(message = "Cliente nome obrigatorio")
    private String clienteNome;

    @JsonProperty("clienteId")
    @NotNull(message = "Cliente id obrigatorio")
    private Long clienteId;

    @JsonProperty("saborNome")
    @NotNull(message = "Sabor nome obrigatorio")
    private String saborNome;

    @JsonProperty("estabelecimentoNome")
    @NotNull(message = "estabelecimento obrigatorio")
    private String estabelecimentoNome;
}
