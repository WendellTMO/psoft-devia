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

    @JsonIgnore
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("rua")
    @Column(nullable = false)   
    @NotBlank(message = "Rua nao pode ser vazio")
    private String rua;

    @JsonProperty("numero")
    @Column(nullable = false)
    @NotBlank(message = "Numero nao pode ser vazio")
    private String numero;

    @JsonProperty("complemento")
    @Column(nullable = false)
    private String complemento;

    @JsonProperty("bairro")
    @Column(nullable = false)
    @NotBlank(message = "Bairro nao pode ser vazio")
    private String bairro;

    @JsonProperty("cep")
    @Column(nullable = false)
    @NotBlank(message = "Cep nao pode ser vazio")
    private String cep;
}
