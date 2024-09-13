package com.ufcg.psoft.commerce.dto.pedido;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoEstabelecimentoEventDTO {

    private String cliente;

    private String entregador;
    
}
