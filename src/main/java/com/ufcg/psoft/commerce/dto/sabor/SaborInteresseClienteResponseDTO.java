package com.ufcg.psoft.commerce.dto.sabor;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Sabor;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaborInteresseClienteResponseDTO {
    @JsonProperty("saboresInteressados")
    @NotBlank(message = "Nome obrigatorio")
    private List<Sabor> saboresInteressados;
}