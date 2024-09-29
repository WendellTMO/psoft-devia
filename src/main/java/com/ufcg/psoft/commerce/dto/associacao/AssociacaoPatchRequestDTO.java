package com.ufcg.psoft.commerce.dto.associacao;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssociacaoPatchRequestDTO {
    
    @JsonProperty("associacaoStatus")
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Fornecer um novo status é obrigatorio")
    private AssociacaoStatusEnum associacaoStatus;
}