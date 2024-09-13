package com.ufcg.psoft.commerce.model;

import java.time.LocalDateTime;
import java.util.List;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoClienteEventDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoEstabelecimentoEventDTO;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import com.ufcg.psoft.commerce.model.states.*;
import jakarta.annotation.PostConstruct;
import org.hibernate.annotations.CreationTimestamp;
import org.modelmapper.ModelMapper;

import com.fasterxml.jackson.annotation.JsonProperty;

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
@Table(name = "pedido")
public class Pedido {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("pizzas")
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "pedido_id", nullable = false)
    private List<Pizza> pizzas;

    @JsonProperty("pagamento")
    @OneToOne(optional = true, cascade = CascadeType.ALL)
    @JoinColumn(name = "pagamento_id")
    private Pagamento pagamento;

    @JsonProperty("estabelecimento")
    @ManyToOne(cascade = CascadeType.MERGE, optional = false)
    @JoinColumn(name = "estabelecimento_id", nullable = false)
    private Estabelecimento estabelecimento;

    @JsonProperty("cliente")
    @ManyToOne(cascade = CascadeType.MERGE, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @JsonProperty("enderecoEntrega")
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "endereco_id")
    private Endereco enderecoEntrega;

    @JsonProperty("valorTotal")
    @Column(nullable = true)
    private Double valorTotal;

    @JsonProperty("valorFinal")
    @Column(nullable = true)
    private Double valorFinal;

    @JsonProperty("dataPedido")
    @Column(nullable = false, updatable = false)
    @Setter(value = AccessLevel.PRIVATE)
    @CreationTimestamp
    private LocalDateTime dataPedido;

    @JsonProperty("status")
    @Column(nullable = false)
    @Builder.Default
    @Setter
    private PedidoStatusEnum status = PedidoStatusEnum.RECEBIDO;

    @Setter
    @Transient
    private PedidoState state;

    @PostConstruct
    public void postConstruct() {
        this.state = PedidoRecebido.builder().pedido(this).build();
    }

    @PostLoad
    public void postLoad() {
        this.state = mapState();
    }

    public void notificarCliente() {
        PedidoClienteEventDTO evento = PedidoClienteEventDTO.builder()
            .nome("João")
            .veiculo("CarroTop")
            .estabelecimento(this.estabelecimento.getNome())
            .build();
        this.dispararNotificarCliente(evento);
    }

    public void notificarEstabelecimento() {
        PedidoEstabelecimentoEventDTO evento = PedidoEstabelecimentoEventDTO.builder()
            .cliente(this.cliente.getNome())
            .entregador("João")
            .build();
        this.dispararNotificarEstabelecimento(evento);
    }

    private void dispararNotificarCliente(PedidoClienteEventDTO evento) {
        this.cliente.notificar(evento);
    }

    private void dispararNotificarEstabelecimento(PedidoEstabelecimentoEventDTO evento) {
        this.estabelecimento.notificar(evento);
    }

    private PedidoState mapState() {
        return switch (status) {
            case RECEBIDO -> new PedidoRecebido(this);
            case EM_PREPARO -> new PedidoEmPreparo(this);
            case PRONTO -> new PedidoPronto(this);
            case EM_ROTA -> new PedidoEmRota(this);
            case ENTREGUE -> new PedidoEntregue(this);
        };
    }
}