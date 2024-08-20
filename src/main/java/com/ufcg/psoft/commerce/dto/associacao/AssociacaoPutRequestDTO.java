package com.ufcg.psoft.commerce.dto.associacao;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Entregador;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssociacaoPutRequestDTO {
    @JsonProperty("id")
    @Valid
    @NotNull(message = "Id da associacao obrigatorio")
    private Long id;

    @JsonProperty("entregadorId")
    @Valid
    @NotNull(message = "Id do entregador obrigatorio")
    private Long entregadorId;

    @JsonProperty("estabelecimentoId")
    @Valid
    @NotNull(message = "Id do estabelecimento obrigatorio")
    private Long estabelecimentoId;

    @JsonProperty("codigoAcesso")
    @NotNull(message = "Codigo de acesso obrigatorio")
    @Pattern(regexp = "^\\d{6}$", message = "Codigo de acesso deve ter exatamente 6 digitos numericos")
    private String codigoAcesso;
}
