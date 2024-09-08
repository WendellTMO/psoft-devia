package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.factory.MetodoPagamentoFactory;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;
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
@Table(name = "pagamento")
public class Pagamento {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("realizado")
    @Column(nullable = false)
    @Builder.Default
    private boolean realizado = false;

    @JsonProperty("metodoPagamento")
    @Column(nullable = false)
    @Builder.Default
    private MetodoPagamentoEnum metodoPagamento = MetodoPagamentoEnum.CREDITO;

    public double calcularValorFinal(double valor) {
        return MetodoPagamentoFactory
                .getMetodoPagamento(metodoPagamento)
                .getDesconto(valor);
    }
}
