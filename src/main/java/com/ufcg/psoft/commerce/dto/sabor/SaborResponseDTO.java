package com.ufcg.psoft.commerce.dto.sabor;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
public class SaborResponseDTO {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("nome")
    private String nome;

    @JsonProperty("tipo")
    private TipoSaborEnum tipo;

    @JsonProperty("valorG")
    private double valorG;

    @JsonProperty("valorM")
    private double valorM;

    @JsonProperty("disponivel")
    private boolean disponivel;

    public SaborResponseDTO(Sabor sabor) {
        this.id = sabor.getId();
        this.nome = sabor.getNome();
        this.tipo = sabor.getTipo();
        this.valorG = sabor.getValorG();
        this.valorM = sabor.getValorM();
        this.disponivel = sabor.isDisponivel();
    }
}
