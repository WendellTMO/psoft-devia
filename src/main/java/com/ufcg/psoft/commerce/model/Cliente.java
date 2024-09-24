package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ufcg.psoft.commerce.dto.sabor.SaborDisponivelEvent;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.pedido.PedidoEvent;
import com.ufcg.psoft.commerce.model.observers.EnvioPedidoListener;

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
@Table(name = "cliente")
public class Cliente implements SaborDisponivelListener, EnvioPedidoListener {
    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("nome")
    @Column(nullable = false)
    private String nome;

    @JsonProperty("endereco")
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "endereco_id", referencedColumnName = "id", nullable = false)
    private Endereco endereco;

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;

    @Override
    public void notificarPedidoEmRota(PedidoEvent evento) {
        Pedido p = evento.getSource();
        String msg =    "[O Pedido-" + p.getId() + " realizado pelo " + p.getCliente().getNome() + "-" + p.getCliente().getId() + 
                        " no Estabelecimento "+ p.getEstabelecimento().getNome() +"-"+ p.getEstabelecimento().getId() + 
                        ", está em rota e será entregue pelo Entregador " + p.getEntregador().getNome() +"-"+ p.getEntregador().getId()+
                        " em um(a) " + p.getEntregador().getVeiculo().getTipo() + " de cor " + p.getEntregador().getVeiculo().getCor() + 
                        " e placa "+ p.getEntregador().getVeiculo().getPlaca() +"]";
        System.out.println(msg);
    }

    @Override
    public void notificarPedidoNaoPodeSerEnviado(PedidoEvent evento) {
        Pedido p = evento.getSource();
        String msg =    "[O Pedido-" + p.getId() + " realizado pelo " + p.getCliente().getNome() + "-" + p.getCliente().getId() + 
                        " no Estabelecimento "+ p.getEstabelecimento().getNome() +"-"+ p.getEstabelecimento().getId() + 
                        ", não pode ser Entregue pois não há Entregadores disponíveis nesse Estabelecimento]";
        System.out.println(msg);
    }

    @Override
    public void notificar(SaborDisponivelEvent evento) {
        String mensagem = "[Notificacao enviada para cliente '" + nome + "' (id: " + id + ")]"
                + ": O sabor '" + evento.getSabor().getNome() + "'' esta disponivel no estabelecimento '"
                + evento.getSabor().getEstabelecimento().getNome() + "'!";

        System.out.println(mensagem);
    }
}