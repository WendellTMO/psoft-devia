package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "endereco")
public class Endereco {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("rua")
    @Column(nullable = false)   
    private String rua;

    @JsonProperty("numero")
    @Column(nullable = false)
    private String numero;

    @JsonProperty("complemento")
    @Column(nullable = false)
    private String complemento;

    @JsonProperty("bairro")
    @Column(nullable = false)
    private String bairro;

    @JsonProperty("cep")
    @Column(nullable = false)
    private String cep;
}
