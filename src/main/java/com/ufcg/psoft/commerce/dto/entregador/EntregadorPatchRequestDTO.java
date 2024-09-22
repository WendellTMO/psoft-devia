package com.ufcg.psoft.commerce.dto.entregador;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.EntregadorStatusEnum;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntregadorPatchRequestDTO {

    @JsonProperty("entregadorStatus")
    @NotNull(message = "Status do entregador obrigatorio")
    private EntregadorStatusEnum entregadorStatus;
}
