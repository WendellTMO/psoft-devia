package com.ufcg.psoft.commerce.dto.veiculo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Veiculo;
import com.ufcg.psoft.commerce.model.enums.TipoVeiculoEnum;
import lombok.*;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VeiculoResponseDTO {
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

    public VeiculoResponseDTO(Veiculo veiculo) {
        this.id = veiculo.getId();
        this.placa = veiculo.getPlaca();
        this.tipo = veiculo.getTipo();
        this.cor = veiculo.getCor();
    }
}
