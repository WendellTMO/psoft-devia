package com.ufcg.psoft.commerce.dto.sabor;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.cliente.ClienteListResponseDTO;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaborResponseDTO {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("nome")
    private String nome;

    @JsonProperty("tipo")
    private TipoSaborEnum tipo;

    @JsonProperty("valorG")
    private double valorG;

    @JsonProperty("valorM")
    private double valorM;

    @JsonProperty("disponivel")
    private boolean disponivel;

    @JsonProperty("clientesInteressados")
    private List<ClienteListResponseDTO> clientesInteressados;

    public SaborResponseDTO(Sabor sabor) {
        this.id = sabor.getId();
        this.nome = sabor.getNome();
        this.tipo = sabor.getTipo();
        this.valorG = sabor.getValorG();
        this.valorM = sabor.getValorM();
        this.disponivel = sabor.isDisponivel();
        this.clientesInteressados = sabor.getClientesInteressados()
                .stream()
                .map(ClienteListResponseDTO::new)
                .toList();
    }
}
