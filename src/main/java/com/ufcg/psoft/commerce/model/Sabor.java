package com.ufcg.psoft.commerce.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.sabor.SaborDisponivelEvent;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "sabor")
public class Sabor {
    @Id
    @JsonProperty("id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("nome")
    @Column(nullable = false)
    private String nome;

    @JsonProperty("tipo")
    @Column(nullable = false)
    private TipoSaborEnum tipo;

    @JsonProperty("valorG")
    @Column(nullable = false)
    @PositiveOrZero
    private double valorG;

    @JsonProperty("valorM")
    @PositiveOrZero
    @Column(nullable = false)
    private double valorM;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estabelecimento_id", nullable = false) 
    private Estabelecimento estabelecimento;

    @JsonProperty("disponivel")
    @Builder.Default
    private boolean disponivel = true;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
        name = "sabor_cliente", 
        joinColumns = @JoinColumn(name = "sabor_id"),
        inverseJoinColumns = @JoinColumn(name = "cliente_id")
    )
    private List<Cliente> listenerNotificacaoDisponivel;

    public Boolean isDisponivel() {
        return this.disponivel;
    }

    public void setDisponivel(boolean statusAnterior, boolean statusAtual){
        SaborDisponivelEvent evento = new SaborDisponivelEvent();
        evento.setSaborNome(this.nome);
        evento.setEstabelecimentoNome(this.nome);

        if(statusAnterior == false && statusAtual == true){
            dispararEvento(evento);
        }

       this.disponivel = statusAtual;
    }

    private void dispararEvento(SaborDisponivelEvent evento){
        for(Cliente listener : listenerNotificacaoDisponivel) {
            evento.setClienteId(listener.getId());
            evento.setClienteNome(listener.getNome());

            listener.notificar(evento);
        }
    }
}