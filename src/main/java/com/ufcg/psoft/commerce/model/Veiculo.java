package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.TipoVeiculoEnum;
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
@Table(name = "veiculo")
public class Veiculo {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("placa")
    @Column(nullable = false)
    private String placa;

    @JsonProperty("tipo")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoVeiculoEnum tipo;

    @JsonProperty("cor")
    @Column(nullable = false)
    private String cor;
}
