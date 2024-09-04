package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.TamanhoPizzaEnum;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "pizza")
public class Pizza {
    
    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("tamanho")
    @Column(nullable = false)
    private TamanhoPizzaEnum tamanho;

    @JsonProperty("sabor1")
    @JoinColumn(name = "sabor_um_id", nullable = false)
    @ManyToOne(cascade = CascadeType.MERGE)
    private Sabor saborUm;

    @JsonProperty("sabor2")
    @JoinColumn(name = "sabor_dois_id", nullable = true)
    @ManyToOne(cascade = CascadeType.MERGE)
    private Sabor saborDois;

    public double calcularPrecoPizza() {
        if (saborDois == null) {
            return (tamanho.equals(TamanhoPizzaEnum.GRANDE)) ? saborUm.getValorG() : saborUm.getValorM();
        }

        return (saborUm.getValorG() + saborDois.getValorG()) / 2;
    }
    
    @PrePersist
    public void setDefaultSaborDois() {
        if (saborDois == null) {
            this.saborDois = saborUm;
        }
    }
}
