package com.ufcg.psoft.commerce.dto.pedido;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.cliente.ClienteDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.endereco.EnderecoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoListResponseDTO;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoResponseDTO;
import com.ufcg.psoft.commerce.dto.pizza.PizzaResponseDTO;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;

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

    @JsonProperty("pizzas")
    private List<PizzaResponseDTO> pizzas;

    @JsonProperty("pagamento")
    private PagamentoResponseDTO pagamento;

    @JsonProperty("estabelecimento")
    private EstabelecimentoListResponseDTO estabelecimento;

    @JsonProperty("cliente")
    private ClienteDetailResponseDTO cliente;

    @JsonProperty("entregador")
    private EntregadorResponseDTO entregador;

    @JsonProperty("enderecoEntrega")
    private EnderecoResponseDTO enderecoEntrega;

    @JsonProperty("valorTotal")
    private Double valorTotal;

    @JsonProperty("valorFinal")
    private Double valorFinal;

    @JsonProperty("dataPedido")
    private LocalDateTime dataPedido;

    @JsonProperty("status")
    private PedidoStatusEnum status;

    public PedidoResponseDTO(Pedido pedido) {
        id = pedido.getId();
        pizzas = pedido.getPizzas()
                .stream()
                .map(PizzaResponseDTO::new)
                .toList();
        pagamento = new PagamentoResponseDTO(pedido.getPagamento());
        estabelecimento = new EstabelecimentoListResponseDTO(pedido.getEstabelecimento());
        cliente = new ClienteDetailResponseDTO(pedido.getCliente());
        entregador = new EntregadorResponseDTO(pedido.getEntregador());
        enderecoEntrega = new EnderecoResponseDTO(pedido.getEnderecoEntrega());
        valorTotal = pedido.getValorTotal();
        valorFinal = pedido.getValorFinal();
        dataPedido = pedido.getDataPedido();
        status = pedido.getStatus();
    }
}
