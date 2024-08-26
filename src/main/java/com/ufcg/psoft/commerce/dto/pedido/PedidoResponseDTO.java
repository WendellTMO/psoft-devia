package com.ufcg.psoft.commerce.dto.pedido;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.cliente.ClienteResponseDTO;
import com.ufcg.psoft.commerce.dto.endereco.EnderecoResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoListResponseDTO;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoResponseDTO {
    @JsonProperty("id")
    private Long id;

    //pizzas

    @JsonProperty("pagamento")
    private PagamentoResponseDTO pagamento;

    @JsonProperty("estabelecimento")
    private EstabelecimentoListResponseDTO estabelecimento;

    @JsonProperty("cliente")
    private ClienteResponseDTO cliente;

    @JsonProperty("enderecoEntrega")
    private EnderecoResponseDTO enderecoEntrega;

    @JsonProperty("valorTotal")
    private Double valorTotal;

    @JsonProperty("valorFinal")
    private Double valorFinal;

    @JsonProperty("dataPedido")
    private LocalDateTime dataPedido;
}
