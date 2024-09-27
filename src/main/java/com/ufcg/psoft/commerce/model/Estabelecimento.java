package com.ufcg.psoft.commerce.model;

import java.util.LinkedList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;
import com.ufcg.psoft.commerce.model.observers.EntregueStateListener;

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
public class Estabelecimento implements EntregueStateListener {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("nome")
    @Column(nullable = false)
    private String nome;

    @JsonProperty("entregadores")
    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @JoinTable(
        name = "estabelecimento_entregadores", 
        joinColumns = @JoinColumn(name = "estabelecimento_id"), 
        inverseJoinColumns = @JoinColumn(name = "entregador_id")
    )
    @Builder.Default
    private List<Entregador> entregadores = new LinkedList<>();

    @JsonProperty("sabores")
    @OneToMany(
        mappedBy = "estabelecimento",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<Sabor> sabores = new LinkedList<>();

    @JsonProperty("pedidos")
    @OneToMany(
        mappedBy = "estabelecimento",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<Pedido> pedidos = new LinkedList<>();

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;

    public void addSabor(Sabor sabor) {
        sabores.add(sabor);
        sabor.setEstabelecimento(this);
    }

    public void removeSabor(Sabor sabor) {
        sabores.remove(sabor);
        sabor.setEstabelecimento(null);
    }

    public void addPedido(Pedido pedido) {
        pedidos.add(pedido);
        pedido.setEstabelecimento(this);
    }

    // Shortcut for .getEntregadores().add(), by doing this we have a better control
    // to what is added to the Set and, also, we may
    // prevent the use of .getEntregadores() in the future, if it becomes needed at
    // some time.
    public void addEntregador(Entregador novoEntregador) {
        entregadores.add(novoEntregador);
        novoEntregador.getEstabelecimentos().add(this);
    }

    // Shortcut for .getEntregadores().remove()
    public void removeEntregador(Entregador entregadorASerRemovido) {
        entregadores.remove(entregadorASerRemovido);
        entregadorASerRemovido.getEstabelecimentos().remove(this);
    }

    public void notificarPedidoEntregue(PedidoEvent evento) {
        Pedido p = evento.getSource();
        String msg =    "[O Pedido realizado no Estabelecimento " + p.getEstabelecimento().getNome() + "-" + p.getEstabelecimento().getId() +
                        " foi entregue ao Cliente " + p.getCliente().getNome() + "-" + p.getCliente().getId()+
                        "pelo Entregador" + p.getEntregador().getNome() + "-" + p.getEntregador().getId() + "]";
        System.out.println(msg);
    }
}
