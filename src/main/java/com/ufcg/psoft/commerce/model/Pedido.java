package com.ufcg.psoft.commerce.model;

import java.time.LocalDateTime;
import java.util.List;

import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;
import com.ufcg.psoft.commerce.model.enums.PedidoStatusEnum;
import com.ufcg.psoft.commerce.model.state.PedidoRecebido;
import com.ufcg.psoft.commerce.model.state.PedidoState;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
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

    @JsonProperty("entregador")
    @ManyToOne(cascade = CascadeType.MERGE, optional = true)
    @JoinColumn(name = "entregador_id", nullable = true)
    private Entregador entregador;

    @JsonProperty("enderecoEntrega")
    @OneToOne(optional = false, cascade = CascadeType.ALL)
    @JoinColumn(name = "endereco_id")
    private Endereco enderecoEntrega;

    @JsonProperty("valorTotal")
    @Column(nullable = false)
    @Setter(value = AccessLevel.PRIVATE)
    private Double valorTotal;

    @JsonProperty("valorFinal")
    @Column(nullable = true)
    @Setter(value = AccessLevel.PRIVATE)
    private Double valorFinal;

    @JsonProperty("dataPedido")
    @Column(nullable = false, updatable = false)
    @Setter(value = AccessLevel.PRIVATE)
    @CreationTimestamp
    private LocalDateTime dataPedido;

    @JsonProperty("state")
    @Column(nullable = false)
    @Getter(value = AccessLevel.NONE)
    private PedidoState state;

    public void finalizarEtapa(){
        state.finalizarEtapa();
    }

    public PedidoStatusEnum getStatus(){
        return state.toEnum();
    }

    public void setState(PedidoState novoState){
        state = novoState;
    }
    
    @PostLoad
    private void onPostLoad(){
        state.setPedido(this);
    }

    @JsonProperty("pedidoProntoDesde")
    @Column(nullable = true)
    private LocalDateTime pedidoProntoDesde;

    @PrePersist
    private void onPrePersist(){
        if(state == null)
            state = PedidoRecebido.builder()
                    .pedido(this)
                    .build();
        if(enderecoEntrega == null)
            enderecoEntrega = Endereco.from(cliente.getEndereco());

        setValores();
    }

    @PreUpdate
    private void onPreUpdate(){
        setValores();
    }

    private double calcularValorTotal() {
        return pizzas.stream()
                .reduce(0.0, (subtotal, pizza) -> subtotal + pizza.calcularPrecoPizza(), Double::sum);
    }

    private double calcularValorFinal() {
        return pagamento.calcularValorFinal(valorTotal);
    }

    private void setValores(){
        setValorTotal(calcularValorTotal());
        if(pagamento != null)
            setValorFinal(calcularValorFinal());
    }

    public void notificarPedidoEmRota() {
        PedidoEvent evento = PedidoEvent.builder().source(this).build();
        this.dispararPedidoEmRota(evento);
    }

    public void notificarPedidoEntregue() {
        PedidoEvent evento = PedidoEvent.builder().source(this).build();
        this.dispararPedidoEntregue(evento);
    }

    public void notificarPedidoNaoPodeSerEnviado(){
        PedidoEvent evento = PedidoEvent.builder().source(this).build();
        this.dispararPedidoNaoPodeSerEnviado(evento);        
    }

    private void dispararPedidoNaoPodeSerEnviado(PedidoEvent evento) {
        this.cliente.notificarPedidoNaoPodeSerEnviado(evento);
    }

    private void dispararPedidoEmRota(PedidoEvent evento) {
        this.cliente.notificarPedidoEmRota(evento);
    }

    private void dispararPedidoEntregue(PedidoEvent evento) {
        this.estabelecimento.notificarPedidoEntregue(evento);
    }

}