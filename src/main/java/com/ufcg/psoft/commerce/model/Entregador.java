package com.ufcg.psoft.commerce.model;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "entregador")
public class Entregador {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("nome")
    @Column(nullable = false)
    private String nome;

    @JsonProperty("veiculo")
    @OneToOne(optional = false, cascade = CascadeType.ALL)
    private Veiculo veiculo;

    @JsonProperty("status")
    @Column(nullable = false)
    @Builder.Default
    private EntregadorStatusEnum status = EntregadorStatusEnum.DESCANSO;

    @JsonProperty("ativoDesde")
    @Column(nullable = true)
    private LocalDateTime ativoDesde;

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;

    @JsonIgnore
    @ToString.Exclude
    @ManyToMany(mappedBy = "entregadores", fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @Builder.Default
    private List<Estabelecimento> estabelecimentos = new LinkedList<>();

    public void setStatus(EntregadorStatusEnum status) {
        this.status = status;
        if (status.equals(EntregadorStatusEnum.ATIVO)) {
            this.ativoDesde = LocalDateTime.now();
        } else {
            this.ativoDesde = null;
        }
    }
}
