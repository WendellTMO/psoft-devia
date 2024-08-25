package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "pizza")
public class PizzaGrande extends Pizza {

    @JsonProperty("sabor2")
    @JoinColumn(nullable = true)
    @ManyToOne
    public Sabor saborDois;

    public double precoPizza() {
        if (saborDois == null) {
            return saborUm.getValorG();
        }

        return (saborUm.getValorG() + saborDois.getValorG()) / 2;
    }
    
}
