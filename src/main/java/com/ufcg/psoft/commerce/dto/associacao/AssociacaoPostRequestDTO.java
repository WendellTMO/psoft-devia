package com.ufcg.psoft.commerce.dto.associacao;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Entregador;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssociacaoPostRequestDTO {

    @JsonProperty("entregador")
    @NotBlank(message = "Entregador obrigatorio")
    private Entregador entregador;

    @JsonProperty("estabelecimento")
    @NotBlank(message = "Estabelecimento obrigatorio")
    private Estabelecimento estabelecimento;
}
