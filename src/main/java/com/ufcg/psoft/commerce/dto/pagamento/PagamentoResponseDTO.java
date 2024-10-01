package com.ufcg.psoft.commerce.dto.pagamento;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.Pagamento;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagamentoResponseDTO {
    @JsonProperty("metodoPagamento")
    private MetodoPagamentoEnum metodoPagamento;

    @JsonProperty("dataPagamento")
    private LocalDateTime dataPagamento;

    public PagamentoResponseDTO(Pagamento pagamento) {
        if(pagamento == null)
            return;

        metodoPagamento = pagamento.getMetodoPagamento();
        dataPagamento = pagamento.getDataPagamento();
    }
}
