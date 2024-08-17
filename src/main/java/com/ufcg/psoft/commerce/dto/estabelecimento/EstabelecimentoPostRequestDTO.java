package com.ufcg.psoft.commerce.dto.estabelecimento;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostPutRequestDTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstabelecimentoPostRequestDTO {

    @JsonProperty("entregadores")
    @NotNull(message = "O estabelecimento deve ter entregadores.")
    private Set<EntregadorResponseDTO> entregadores;

    @JsonProperty("sabores")
    @NotNull(message = "O estabelecimento deve ser capaz de oferecer sabores.")
    private Set<SaborPostPutRequestDTO> sabores;

    @JsonProperty("codigoAcesso")
    @NotNull(message = "Codigo de acesso obrigatorio")
    @Pattern(regexp = "^\\d{6}$", message = "Codigo de acesso deve ter exatamente 6 digitos numericos")
    private String codigoAcesso;
}
