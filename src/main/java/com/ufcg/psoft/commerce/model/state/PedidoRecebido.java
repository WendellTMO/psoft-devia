package com.ufcg.psoft.commerce.model.state;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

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
public class PedidoRecebido implements PedidoState {
    
    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("status")
    @Builder.Default
    private PedidoStatusEnum status = PedidoStatusEnum.RECEBIDO;

    @JsonProperty("pedido")
    private Pedido pedido;
    
    @Override
    public void mudarStatus() {
        PedidoState state = new PedidoEmPreparo(this.pedido);
        this.pedido.setState(state);
    }

    public PedidoRecebido(Pedido pedido) {
        this.pedido = pedido;
    }
}
