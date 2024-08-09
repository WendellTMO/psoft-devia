package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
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

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @OneToOne
    @JsonProperty("estabelecimento")
    private Estabelecimento estabelecimento;

    @OneToOne(optional = false)
    @JsonProperty("entregador")
    private Entregador entregador;

    @JsonProperty("status")
    @Column(nullable = false)
    private AssociacaoStatusEnum status = AssociacaoStatusEnum.EM_ANALISE;
}
