package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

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
        cascade = CascadeType.MERGE,
        optional = false
    )
    @JoinColumn(name = "estabelecimento_id", nullable = false)
    @JsonProperty("estabelecimento")
    private Estabelecimento estabelecimento;

    @ManyToOne(
        cascade = CascadeType.MERGE,
        optional = false
    )
    @JoinColumn(name = "entregador_id", nullable = false)
    @JsonProperty("entregador")
    private Entregador entregador;

    @JsonProperty("entregadorStatus")
    @Column(nullable = false)
    @Builder.Default
    private EntregadorStatusEnum entregadorStatus = EntregadorStatusEnum.DESCANSO;

    @JsonProperty("entregadorAtivoDesde")
    @Column(nullable = true)
    private LocalDateTime entregadorAtivoDesde;

    @JsonProperty("associacaoStatus")
    @Column(nullable = false)
    @Builder.Default
    private AssociacaoStatusEnum associacaoStatus = AssociacaoStatusEnum.EM_ANALISE;

    public void setEntregadorStatus(EntregadorStatusEnum status) {
        this.entregadorStatus = status;
        if (status.equals(EntregadorStatusEnum.ATIVO)) {
            this.entregadorAtivoDesde = LocalDateTime.now();
        } else {
            this.entregadorAtivoDesde = null;
        }
    }
}
