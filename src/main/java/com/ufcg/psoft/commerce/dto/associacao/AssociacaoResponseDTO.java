package com.ufcg.psoft.commerce.dto.associacao;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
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
    private Estabelecimento estabelecimento;

    @JsonProperty("entregador")
    private Entregador entregador;

    @JsonProperty("status")
    private AssociacaoStatusEnum status;

    public AssociacaoResponseDTO(Associacao associacao) {
        this.id = associacao.getId();
        this.estabelecimento = associacao.getEstabelecimento();
        this.entregador = associacao.getEntregador();
        this.status = associacao.getStatus();
    }
}
