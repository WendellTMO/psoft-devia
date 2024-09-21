package com.ufcg.psoft.commerce.dto.entregador;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Veiculo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntregadorResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("nome")
    private String nome;

    @JsonProperty("veiculo")
    private Veiculo veiculo;

    @JsonProperty("disponivel")
    private boolean disponivel;

    @JsonProperty("disponivelDesde")
    private LocalDateTime disponivelDesde;

    public EntregadorResponseDTO(Entregador entregador) {
        this.id = entregador.getId();
        this.nome = entregador.getNome();
        this.veiculo = entregador.getVeiculo();
        this.disponivel = entregador.isDisponivel();
        this.disponivelDesde = entregador.getDisponivelDesde();
    }
}
