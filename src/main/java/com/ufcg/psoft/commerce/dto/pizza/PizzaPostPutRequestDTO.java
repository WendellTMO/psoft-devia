package com.ufcg.psoft.commerce.dto.pizza;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.TamanhoPizzaEnum;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PizzaPostPutRequestDTO {

    @JsonProperty("tamanho")
    @NotBlank(message = "Tamanho obrigatorio")
    private TamanhoPizzaEnum tamanho;

    @JsonProperty("sabor1")
    @NotNull(message = "Pelo menos um sabor é obrigatorio")
    private SaborResponseDTO saborUm;

    @JsonProperty("sabor2")
    @Nullable
    private SaborResponseDTO saborDois;

}
