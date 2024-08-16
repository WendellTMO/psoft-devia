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
    @Column(nullable = false)
    private String nome;

    @JsonProperty("tipo")
    @Column(nullable = false)
    private TipoSabor tipo;

    @JsonProperty("valorG")
    @Column(nullable = false)
    @PositiveOrZero
    private double valorG;

    @JsonProperty("valorM")
    @PositiveOrZero
    @Column(nullable = false)
    private double valorM;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estabelecimentoId", nullable = false)
    private Estabelecimento estabelecimento;

    @JsonProperty("disponivel")
    private boolean disponivel;

    @Builder
    public Sabor(String nome, TipoSabor tipo, double valorG, double valorM, Long estabelecimentoId) {
        this.nome = nome;
        this.tipo = tipo;
        this.valorG = valorG;
        this.valorM = valorM;
        this.disponivel = true;
    }

    public Boolean isDisponivel() {
        return this.disponivel;
    }
}