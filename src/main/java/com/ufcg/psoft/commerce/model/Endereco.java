package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "endereco")
public class Endereco {

    @JsonIgnore
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("rua")
    @NotNull
    private String rua;

    @JsonProperty("numero")
    @NotNull
    private String numero;

    @JsonProperty("complemento")
    @NotNull
    private String complemento;

    @JsonProperty("bairro")
    @NotNull
    private String bairro;

    @JsonProperty("cep")
    @NotNull
    private String cep;
}
