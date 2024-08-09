package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "associacao")
public class Associacao {

    @OneToOne
    @Id
    @JsonProperty("estabelecimento")
    private Estabelecimento estabelecimento;

    @OneToOne
    @Id
    @JsonProperty("entregador")
    private Entregador entregador;

    @JsonProperty("status")
    @Column(nullable = false)
    private AssociacaoStatus status;
}
