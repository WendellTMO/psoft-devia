package com.ufcg.psoft.commerce.model;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty("disponivel")
    @Column(nullable = false)
    @Builder.Default
    private boolean disponivel = false;

    @JsonProperty("disponivelDesde")
    @Column(nullable = true)
    private LocalDateTime disponivelDesde;

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;

    @JsonIgnore
    @ToString.Exclude
    @ManyToMany(mappedBy = "entregadores", fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @Builder.Default
    private List<Estabelecimento> estabelecimentos = new LinkedList<>();

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
        if (disponivel) {
            this.disponivelDesde = LocalDateTime.now();
        } else {
            this.disponivelDesde = null;
        }
    }
}
