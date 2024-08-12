package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.TipoSabor;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sabor")
public class Sabor {
    @Id
    @JsonProperty("id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("nome")
    @NotNull(message = "Nome obrigatorio")
    private String nome;

    @JsonProperty("tipo")
    @NotNull(message = "Tipo obrigatorio")
    private TipoSabor tipo;

    @JsonProperty("valorG")
    @NotNull(message = "Valor da pizza grande obrigatorio")
    @PositiveOrZero
    private double valorG;

    @JsonProperty("valorM")
    @PositiveOrZero
    @NotNull(message = "Valor da pizza média obrigatorio")
    private double valorM;

    @JsonProperty("estabelecimentoId")
    @NotNull(message = "Estabelecimento obrigatorio")
    @PositiveOrZero
    private Long estabelecimentoId;

    @JsonProperty("disponivel")
    private boolean disponivel;

    @Builder
    public Sabor(String nome, TipoSabor tipo, double valorG, double valorM, Long estabelecimentoId) {
        this.nome = nome;
        this.tipo = tipo;
        this.valorG = valorG;
        this.valorM = valorM;
        this.estabelecimentoId = estabelecimentoId;
        this.disponivel = true;
    }

    public Boolean isDisponivel() {
        return this.disponivel;
    }
}