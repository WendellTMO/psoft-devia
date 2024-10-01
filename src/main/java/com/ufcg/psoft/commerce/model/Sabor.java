package com.ufcg.psoft.commerce.model;

import java.util.LinkedList;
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
import lombok.ToString;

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
    @Enumerated(EnumType.STRING)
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
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estabelecimento_id")
    private Estabelecimento estabelecimento;

    @JsonProperty("disponivel")
    @Builder.Default
    private boolean disponivel = true;

    @ManyToMany
    @JoinTable(
        name = "sabor_cliente", 
        joinColumns = @JoinColumn(name = "sabor_id"),
        inverseJoinColumns = @JoinColumn(name = "cliente_id")
    )
    @Builder.Default
    private List<Cliente> clientesInteressados = new LinkedList<>();

    public Boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean novoDisponivel) {
        SaborDisponivelEvent evento = new SaborDisponivelEvent(this);

        if (disponivel == false && novoDisponivel == true) {
            dispararEvento(evento);
        }

        disponivel = novoDisponivel;
    }

    public void setEstabelecimento(Estabelecimento estabelecimento) {
        estabelecimento.getSabores().add(this);
        this.estabelecimento = estabelecimento;
    }

    public void addClienteInteressado(Cliente novoListener) {
        clientesInteressados.add(novoListener);
    }

    public void removeClienteInteressado(Cliente listenerASerRemovido) {
        clientesInteressados.remove(listenerASerRemovido);
    }

    private void dispararEvento(SaborDisponivelEvent evento){
        for(Cliente listener : clientesInteressados) {
            listener.notificarSaborDisponivel(evento);
        }
    }
}