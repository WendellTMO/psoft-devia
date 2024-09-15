package com.ufcg.psoft.commerce.model;

import java.util.LinkedList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;
import com.ufcg.psoft.commerce.model.observers.EmRotaStateListener;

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
@Table(name = "cliente")
public class Cliente implements EmRotaStateListener {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("nome")
    @Column(nullable = false)
    private String nome;

    @JsonProperty("endereco")
    @OneToOne(cascade = CascadeType.ALL) 
    @JoinColumn(name = "endereco_id", referencedColumnName = "id", nullable = false)
    private Endereco endereco;

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;

    @ManyToMany
    @JoinTable(
        name = "cliente_interessa_em_sabor",
        joinColumns = @JoinColumn(name = "cliente_id"),
        inverseJoinColumns = @JoinColumn(name = "sabor_id")
    )
    @Builder.Default
    private List<Sabor> saboresInteresse = new LinkedList<>();

    public void notificarPedidoEmRota(PedidoEvent evento) {
        Pedido p = evento.getSource();
        String msg =    "[O Pedido-" + p.getId() + " realizado pelo " + p.getCliente().getNome() + "-" + p.getCliente().getId() + 
                        " no Estabelecimento "+ p.getEstabelecimento().getNome() +"-"+ p.getEstabelecimento().getId() + 
                        ", está em rota e será entregue pelo Entregador " + p.getEntregador().getNome() +"-"+ p.getEntregador().getId()+
                        " em um(a) " + p.getEntregador().getVeiculo().getTipo() + " de cor " + p.getEntregador().getVeiculo().getCor() + 
                        " e placa "+ p.getEntregador().getVeiculo().getPlaca() +"]";
        System.out.println(msg);
    }

    public void addSaborInteresse(Sabor sabor) {
        saboresInteresse.add(sabor);
        sabor.getClientesInteressados().add(this);
    }

    public void removeSaborInteresse(Sabor sabor) {
        saboresInteresse.remove(sabor);
        sabor.getClientesInteressados().remove(this);
    }
}
