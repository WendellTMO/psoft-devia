package com.ufcg.psoft.commerce.model;

import java.time.LocalDateTime;
import java.util.List;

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
    @Setter(value = AccessLevel.PRIVATE)
    private Double valorTotal;

    @JsonProperty("valorFinal")
    @Column(nullable = false)
    @Setter(value = AccessLevel.PRIVATE)
    private Double valorFinal;

    @JsonProperty("dataPedido")
    @Column(nullable = false, updatable = false)
    @Setter(value = AccessLevel.PRIVATE)
    @CreationTimestamp
    private LocalDateTime dataPedido;

    @PrePersist
    private void onPrePersist() {
        if(enderecoEntrega == null){
            Endereco endereco = Endereco.builder()
                    .rua(cliente.getEndereco().getRua())
                    .bairro(cliente.getEndereco().getBairro())
                    .cep(cliente.getEndereco().getCep())
                    .complemento(cliente.getEndereco().getComplemento())
                    .numero(cliente.getEndereco().getNumero())
                    .build();
            setEnderecoEntrega(endereco);
        }
        calcularValoresPedido();
    }

    @PreUpdate
    private void calcularValoresPedido() {
        valorTotal = pizzas.stream()
                .reduce(0.0, (subtotal, pizza) -> subtotal + pizza.calcularPrecoPizza(), Double::sum);

        valorFinal = pagamento.calcularValorFinal(valorTotal);
    }
}