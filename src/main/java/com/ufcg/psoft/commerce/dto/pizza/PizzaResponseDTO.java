package com.ufcg.psoft.commerce.dto.pizza;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Pizza;
import com.ufcg.psoft.commerce.model.enums.TamanhoPizzaEnum;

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
    private SaborResponseDTO saborDois;

    public PizzaResponseDTO(Pizza pizza) {
        tamanho = pizza.getTamanho();
        saborUm = new SaborResponseDTO(pizza.getSaborUm());
        saborDois = new SaborResponseDTO(pizza.getSaborDois());
    }
}
