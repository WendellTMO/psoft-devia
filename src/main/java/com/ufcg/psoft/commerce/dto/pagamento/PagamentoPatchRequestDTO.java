package com.ufcg.psoft.commerce.dto.pagamento;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagamentoPatchRequestDTO {
    @JsonProperty("metodoPagamento")
    @Builder.Default
    private MetodoPagamentoEnum metodoPagamento = MetodoPagamentoEnum.CREDITO;
}
