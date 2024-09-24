package com.ufcg.psoft.commerce.dto.pedido;

import com.ufcg.psoft.commerce.model.Pedido;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class PedidoEvent {
    
    private Pedido source;

}
