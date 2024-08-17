package com.ufcg.psoft.commerce.model;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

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
@Table(name = "estabelecimento")
public class Estabelecimento {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("entregadores")
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "estabelecimento_id")
    private Set<Entregador> entregadores;

    @JsonProperty("sabores")
    @OneToMany(
        mappedBy = "estabelecimento",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private Set<Sabor> sabores;

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;

    public void addSabor(String nomeSabor, TipoSaborEnum tipoSabor, double valorTamGrande, double valorTamMedio) {
        Sabor novoSabor = Sabor.builder()
                .nome(nomeSabor)
                .tipo(tipoSabor)
                .valorG(valorTamGrande)
                .valorM(valorTamMedio)
                .build();
        sabores.add(novoSabor);
        novoSabor.setEstabelecimento(this);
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
