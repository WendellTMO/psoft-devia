package com.ufcg.psoft.commerce.dto.pizza;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PizzaPostPutRequestDTO {

    @JsonProperty("sabor1")
    @NotBlank(message = "Pelo menos um sabor é obrigatorio")
    private Long saborIdUm;

    @JsonProperty("sabor2")
    @Nullable
    private Long saborIdDois;

}
