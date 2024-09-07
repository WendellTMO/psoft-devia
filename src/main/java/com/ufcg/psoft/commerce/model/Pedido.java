package com.ufcg.psoft.commerce.model;

import java.time.LocalDateTime;
import java.util.List;

import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import com.ufcg.psoft.commerce.model.states.PedidoRecebido;
import com.ufcg.psoft.commerce.model.states.PedidoState;
import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "pedido")
public class Pedido {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("pizzas")
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "pedido_id", nullable = false)
    private List<Pizza> pizzas;

    @JsonProperty("pagamento")
    @OneToOne(optional = true, cascade = CascadeType.ALL)
    @JoinColumn(name = "pagamento_id")
    private Pagamento pagamento;

    @JsonProperty("estabelecimento")
    @ManyToOne(cascade = CascadeType.MERGE, optional = false)
    @JoinColumn(name = "estabelecimento_id", nullable = false)
    private Estabelecimento estabelecimento;

    @JsonProperty("cliente")
    @ManyToOne(cascade = CascadeType.MERGE, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @JsonProperty("enderecoEntrega")
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "endereco_id")
    private Endereco enderecoEntrega;

    @JsonProperty("valorTotal")
    @Column(nullable = true)
    private Double valorTotal;

    @JsonProperty("valorFinal")
    @Column(nullable = true)
    private Double valorFinal;

    @JsonProperty("dataPedido")
    @Column(nullable = false, updatable = false)
    @Setter(value = AccessLevel.PRIVATE)
    @CreationTimestamp
    private LocalDateTime dataPedido;

    @JsonProperty("status")
    @Column(nullable = false)
    @Builder.Default
    @Setter
    private PedidoStatusEnum status = PedidoStatusEnum.RECEBIDO;

    @Setter
    @Transient
    @Builder.Default
    private PedidoState state = PedidoRecebido.builder().pedido(this).build();
}