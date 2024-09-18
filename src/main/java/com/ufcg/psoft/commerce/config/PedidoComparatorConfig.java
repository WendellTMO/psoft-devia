package com.ufcg.psoft.commerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Comparator;

import com.ufcg.psoft.commerce.comparator.StatusPedidoComparator;
import com.ufcg.psoft.commerce.model.Pedido;

@Configuration
public class PedidoComparatorConfig {

    @Bean
    public Comparator<Pedido> pedidoComparator() {
        return new StatusPedidoComparator()
                .thenComparing(Comparator.comparing(Pedido::getDataPedido).reversed());
    }
}
