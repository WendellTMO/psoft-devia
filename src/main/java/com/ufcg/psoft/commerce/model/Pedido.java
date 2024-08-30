package com.ufcg.psoft.commerce.model;

import java.time.LocalDateTime;
import java.util.List;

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
    @OneToOne(optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "pagamento_id", nullable = false)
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
    @OneToOne(optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "endereco_id", nullable = false)
    private Endereco enderecoEntrega;

    @JsonProperty("valorTotal")
    @Column(nullable = false)
    private Double valorTotal;

    @JsonProperty("valorPago")
    private Double valorPago;

    @JsonProperty("dataPedido")
    private LocalDateTime dataPedido;

    @PrePersist
    private void onPrePersist() {
        setDataPedido(LocalDateTime.now());
        calcularValorTotal();
    }

    @PreUpdate
    private void calcularValorTotal() {
        valorTotal = pizzas
                .stream()
                .reduce(0.0, (subtotal, pizza) -> subtotal + pizza.calcularPrecoPizza(), Double::sum);
    }
}