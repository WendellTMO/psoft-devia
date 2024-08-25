package com.ufcg.psoft.commerce.dto.associacao;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssociacaoPostRequestDTO {

    @JsonProperty("entregadorId")
    @NotNull(message = "Id do entregador obrigatorio")
    private Long entregadorId;

    @JsonProperty("estabelecimentoId")
    @NotNull(message = "Id do estabelecimento obrigatorio")
    private Long estabelecimentoId;
}
