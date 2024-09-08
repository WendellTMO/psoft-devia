package com.ufcg.psoft.commerce.dto.associacao;

import org.modelmapper.ModelMapper;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoDetailResponseDTO;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssociacaoResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("estabelecimento")
    private EstabelecimentoDetailResponseDTO estabelecimento;

    @JsonProperty("entregador")
    private EntregadorResponseDTO entregador;

    @JsonProperty("status")
    private AssociacaoStatusEnum status;

    public AssociacaoResponseDTO(Associacao associacao) {
        this.id = associacao.getId();
        this.estabelecimento = new ModelMapper().map(associacao.getEstabelecimento(), EstabelecimentoDetailResponseDTO.class);
        this.entregador = new ModelMapper().map(associacao.getEntregador(), EntregadorResponseDTO.class);
        this.status = associacao.getStatus();
    }
}
