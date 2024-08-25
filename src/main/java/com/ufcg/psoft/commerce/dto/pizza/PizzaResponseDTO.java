package com.ufcg.psoft.commerce.dto.pizza;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.TamanhoPizzaEnum;

import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PizzaResponseDTO {
    
    @JsonProperty("tamanho")
    private TamanhoPizzaEnum tamanho;

    @JsonProperty("saborUm")
    private SaborResponseDTO saborUm;

    @JsonProperty("saborDois")
    @Nullable
    private SaborResponseDTO saborDois;

}
