package com.ufcg.psoft.commerce.model;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;

    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinTable(
        name = "estabelecimento_entregadores", 
        joinColumns = @JoinColumn(name = "entregador_id"), 
        inverseJoinColumns = @JoinColumn(name = "estabelecimento_id")
    )
    private Set<Estabelecimento> estabelecimentos;
}
