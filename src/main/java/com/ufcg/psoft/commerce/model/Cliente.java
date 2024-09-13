package com.ufcg.psoft.commerce.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.pedido.PedidoClienteEventDTO;
import com.ufcg.psoft.commerce.model.observers.PedidoListener;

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
public class Cliente extends PedidoListener {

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

    @JsonProperty("saboresInteresse")
    @ManyToMany
    @JoinTable(
        name = "cliente_sabor",
        joinColumns = @JoinColumn(name = "cliente_id"),
        inverseJoinColumns = @JoinColumn(name = "sabor_id")
    )
    private List<Sabor> saboresInteresse;

    @Override
    public void notificar(PedidoClienteEventDTO evento) {
        String msg = "[O seu Pedido do Estabelecimento " + evento.getEstabelecimento() 
            + " saiu para entrega, o Entregador " + evento.getNome() 
            + " irá entregar. Veículo do Entregador " + evento.getVeiculo() + "]";
        System.out.println(msg);
    }
}
