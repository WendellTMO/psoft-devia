package com.ufcg.psoft.commerce.dto.sabor;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaborPutRequestDTO {
    @JsonProperty("nome")
    @NotBlank(message = "Nome obrigatorio")
    private String nome;

    @JsonProperty("tipo")
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Tipo obrigatorio")
    private TipoSaborEnum tipo;

    @JsonProperty("valorG")
    @NotNull(message = "Valor da pizza grande obrigatorio")
    @PositiveOrZero
    private double valorG;

    @JsonProperty("valorM")
    @NotNull(message = "Valor da pizza média obrigatorio")
    @PositiveOrZero
    private double valorM;

    @JsonProperty("disponivel")
    @NotNull(message = "Disponibilidade obrigatoria")
    private Boolean disponivel;
}
