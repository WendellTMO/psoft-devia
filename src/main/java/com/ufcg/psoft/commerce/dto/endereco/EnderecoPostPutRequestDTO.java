package com.ufcg.psoft.commerce.dto.endereco;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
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
    @NotBlank(message = "Rua nao pode ser vazio")
    private String rua;

    @JsonProperty("numero")
    @NotBlank(message = "Numero nao pode ser vazio")
    private String numero;

    @JsonProperty("complemento")
    private String complemento;

    @JsonProperty("bairro")
    @NotBlank(message = "Bairro nao pode ser vazio")
    private String bairro;

    @JsonProperty("cep")
    @NotBlank(message = "CEP nao pode ser vazio")
    private String cep;
}
