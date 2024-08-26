package com.ufcg.psoft.commerce.dto.pedido;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.endereco.EnderecoResponseDTO;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoPostPutRequestDTO {

    @JsonProperty("metodoPagamento")
    @NotNull(message = "Método de pagamento obrigatorio")
    private MetodoPagamentoEnum metodoPagamento;

    @JsonProperty("enderecoEntrega")
    @NotNull(message = "Endereco obrigatorio")
    private EnderecoResponseDTO enderecoEntrega;

    //pizzas
}
