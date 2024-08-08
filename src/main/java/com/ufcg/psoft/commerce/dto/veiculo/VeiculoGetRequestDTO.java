package com.ufcg.psoft.commerce.dto.veiculo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.*;
import com.ufcg.psoft.commerce.model.*;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VeiculoGetRequestDTO {
    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("placa")
    @NotBlank(message = "Placa obrigatoria")
    private String placa;

    @JsonProperty("tipo")
    @NotBlank(message = "Tipo obrigatorio")
    private TipoVeiculoEnum tipo;

    @JsonProperty("cor")
    @NotBlank(message = "Cor obrigatoria")
    private String cor;

    public VeiculoGetRequestDTO(Veiculo veiculo) {
        this.id = veiculo.getId();
        this.placa = veiculo.getPlaca();
        this.tipo = veiculo.getTipo();
        this.cor = veiculo.getCor();
    }
}
