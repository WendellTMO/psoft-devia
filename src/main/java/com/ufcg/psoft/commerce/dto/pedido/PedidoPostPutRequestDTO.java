package com.ufcg.psoft.commerce.dto.pedido;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.endereco.EnderecoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pizza.PizzaPostPutRequestDTO;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
    @Builder.Default
    private MetodoPagamentoEnum metodoPagamento = MetodoPagamentoEnum.CREDITO;

    @JsonProperty("enderecoEntrega")
    private EnderecoPostPutRequestDTO enderecoEntrega;

    @JsonProperty("pizzas")
    @NotNull(message = "O pedido deve conter ao menos uma pizza.")
    @Size(min = 1, message = "O pedido deve conter ao menos uma pizza.")
    private List<PizzaPostPutRequestDTO> pizzas;
}
