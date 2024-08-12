package com.ufcg.psoft.commerce.dto.endereco;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnderecoPostPutRequestDTO {

    @JsonProperty("rua")
    @NotBlank(message = "Rua obrigatoria")
    private String rua;

    @JsonProperty("numero")
    @NotBlank(message = "Número obrigatorio")
    private String numero;

    @JsonProperty("complemento")
    private String complemento;

    @JsonProperty("bairro")
    @NotBlank(message = "Bairro obrigatorio")
    private String bairro;

    @JsonProperty("cep")
    @NotBlank(message = "CEP obrigatorio")
    private String cep;
}
