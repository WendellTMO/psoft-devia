package com.ufcg.psoft.commerce.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.factory.MetodoPagamentoFactory;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;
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
@Table(name = "pagamento")
public class Pagamento {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("metodoPagamento")
    @Column(nullable = false)
    @Builder.Default
    private MetodoPagamentoEnum metodoPagamento = MetodoPagamentoEnum.CREDITO;

    @JsonProperty("dataPagamento")
    @Column(nullable = false, updatable = false)
    @Setter(value = AccessLevel.PRIVATE)
    @CreationTimestamp
    private LocalDateTime dataPagamento;

    public double calcularValorFinal(double valor) {
        return MetodoPagamentoFactory
                .getMetodoPagamento(metodoPagamento)
                .getDesconto(valor);
    }
}
