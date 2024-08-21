package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder.Default;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "associacao")
public class Associacao {

    @JsonProperty("id")
    @Id
    @Column(nullable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(
        cascade = {CascadeType.ALL, CascadeType.DETACH, CascadeType.REMOVE},
        optional = false
    )
    @JoinColumn(name = "estabelecimento_id", nullable = false)
    @JsonProperty("estabelecimento")
    private Estabelecimento estabelecimento;

    @ManyToOne(
        cascade = {CascadeType.ALL, CascadeType.DETACH},
        optional = false
    )
    @JoinColumn(name = "entregador_id", nullable = false)
    @JsonProperty("entregador")
    private Entregador entregador;

    @JsonProperty("status")
    @Column(nullable = false)
    @Default
    private AssociacaoStatusEnum status = AssociacaoStatusEnum.EM_ANALISE;
}
