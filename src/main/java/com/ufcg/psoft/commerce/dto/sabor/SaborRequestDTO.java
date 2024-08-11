package com.ufcg.psoft.commerce.dto.sabor;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSabor;

import jakarta.persistence.Column;

public class SaborRequestDTO {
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
    
    @JsonProperty("estabelecimentoId")
    @Column(nullable = false)
    private Long estabelecimentoId;

    public SaborRequestDTO(String nome, TipoSabor tipo, double valorG, double valorM, Long estabelecimentoId) {
        this.nome = nome;
        this.tipo =tipo;
        this.valorG = valorG;
        this.valorM = valorM;
        this.estabelecimentoId = estabelecimentoId;
    }

    public String getNome() {
        return nome;
    }

    public TipoSabor getTipo() {
        return tipo;
    }

    public double getValorM() {
        return valorM;
    }

    public double getValorG() {
        return valorG;
    }

    public Long getEstabelecimentoId() {
        return estabelecimentoId;
    }
}
