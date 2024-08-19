package com.ufcg.psoft.commerce.model;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "estabelecimento")
public class Estabelecimento {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("entregadores")
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "estabelecimento_id")
    @Builder.Default
    private Set<Entregador> entregadores = new HashSet<>();

    @JsonProperty("sabores")
    @OneToMany(
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @JoinColumn(name = "estabelecimento_id")
    @Builder.Default
    private Set<Sabor> sabores = new HashSet<>();

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;

    @Transactional
    public void addSabor(Sabor novoSabor) {
        sabores.add(novoSabor);
    }

    // Shortcut for .getEntregadores().add(), by doing this we have a better control
    // to what is added to the Set and, also, we may
    // prevent the use of .getEntregadores() in the future, if it becomes needed at
    // some time.
    public void addEntregador(Entregador novoEntregador) {
        entregadores.add(novoEntregador);
    }

    // Shortcut for .getEntregadores().remove()
    public void removeEntregador(Entregador entregadorASerRemovido) {
        entregadores.remove(entregadorASerRemovido);
    }
}
