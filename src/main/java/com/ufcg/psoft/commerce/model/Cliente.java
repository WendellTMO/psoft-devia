package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ufcg.psoft.commerce.dto.sabor.SaborDisponivelEvent;
import com.fasterxml.jackson.annotation.JsonProperty;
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
public class Cliente implements SaborDisponivelListener {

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
    public void notificar(SaborDisponivelEvent evento) {
        String mensagem = "[Notificacao enviada para cliente '" + evento.getClienteNome() + "' (id: " + evento.getClienteId() + ")]" 
        +": O sabor '" + evento.getSaborNome() + "'' esta disponivel no estabelecimento '" +evento.getEstabelecimentoNome()+ "'!";
        
        System.out.println(mensagem);
    }
}