package com.ufcg.psoft.commerce.dto.sabor;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSabor;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class SaborResponseDTO {
    @JsonProperty("nome")
    @Column(nullable = false)
    private String nome;

    @JsonProperty("tipo")
    @Column(nullable = false)
    private TipoSabor tipo;

    @JsonProperty("valorG")
    @Column(nullable = false)
    private double valorG;

    @JsonProperty("valorM")
    @Column(nullable = false)
    private double valorM;

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("disponivel")
    @Column(nullable = false)
    private boolean disponivel;

    public SaborResponseDTO() {}

    public SaborResponseDTO(Sabor sabor) {
        this.nome = sabor.getNome();
        this.tipo = sabor.getTipo();
        this.valorG = sabor.getValorG();
        this.valorM = sabor.getValorM();
        this.disponivel = sabor.isDisponivel();
    }

    public String getNome(){
        return this.nome;
    }
}
