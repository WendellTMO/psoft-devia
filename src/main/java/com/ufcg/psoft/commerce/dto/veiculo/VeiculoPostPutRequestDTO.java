package com.ufcg.psoft.commerce.dto.veiculo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.TipoVeiculoEnum;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
public class VeiculoPostPutRequestDTO {
    
    @JsonProperty("placa")
    @NotBlank(message = "Placa obrigatoria")
    private String placa;

    @JsonProperty("tipo")
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Tipo precisa ser MOTO ou CARRO")
    private TipoVeiculoEnum tipo;

    @JsonProperty("cor")
    @NotBlank(message = "Cor obrigatoria")
    private String cor;
}
