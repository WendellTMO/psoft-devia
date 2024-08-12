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
@Table(name = "estabelecimento") // TODO: Shouldn't it be estabelecimentos in the plural?
public class Estabelecimento {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("entregadores")
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "estabelecimento_id")
    private Set<Entregador> entregadores;

    // @JsonProperty("sabores")
    // @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    // @JoinColumn(name = "estabelecimento_id")
    // private Set<Sabor> sabores;

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;

    // public void addSabor(String nomeSabor, TipoSaborEnum tipoSabor, double
    // valorTamGrande, double valorTamMedio) {
    // TODO: Once Sabor is implemented, fix the code below

    // Sabor novoSabor = new Sabor(nomeSabor, tipoSabor, valorTamGrande,
    // valorTamMedio);
    // sabores.add(novoSabor);
    // }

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

    // public void removeSabor(ISabor sabor) {
    // sabores.remove(sabor);
    // }
}
