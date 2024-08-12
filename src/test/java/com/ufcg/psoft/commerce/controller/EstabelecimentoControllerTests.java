package com.ufcg.psoft.commerce.controller;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.exception.CustomErrorType;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Veiculo;
import com.ufcg.psoft.commerce.model.enums.TipoVeiculoEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes do controlador de Estabelecimentos")
public class EstabelecimentoControllerTests {

    final String URI_ESTABELECIMENTOS = "/estabelecimento";

    @Autowired
    MockMvc driver;

    @Autowired
    EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    private ModelMapper modelMapper;

    ObjectMapper objectMapper = new ObjectMapper();

    Estabelecimento estabelecimento;

    EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO;

    @BeforeEach
    void setup() {
        // Object Mapper suporte para LocalDateTime
        objectMapper.registerModule(new JavaTimeModule());

        estabelecimento = estabelecimentoRepository.save(Estabelecimento.builder()
                .codigoAcesso("123456")
                .entregadores(new HashSet<>())
                // .sabores(new HashSet<>())
                .build());

        estabelecimentoPostPutRequestDTO = modelMapper.map(estabelecimento, EstabelecimentoPostPutRequestDTO.class);
    }

    @AfterEach
    void tearDown() {
        estabelecimentoRepository.deleteAll();
    }

    @Nested
    @DisplayName("Conjunto de casos de verificação de entregadores")
    class EstabelecimentoVerificacaoEntregadores {

        /*
         * @Test TODO:
         * 
         * @DisplayName("Quando alteramos os entregadores do estabelecimento com dados válidos"
         * )
         * void quandoAlteramosEntregadoresComDadosValidos() throws Exception {
         * // Arrange
         * 
         * EntregadorResponseDTO entregadorResponseDTO1 =
         * EntregadorResponseDTO.builder()
         * .nome("Rodolfo")
         * .id(1L)
         * .veiculo(
         * Veiculo.builder()
         * .placa("VEBR2014")
         * .tipo(TipoVeiculoEnum.CARRO)
         * .cor("Prata")
         * .build())
         * .build();
         * 
         * Set<EntregadorResponseDTO> entregadores = new HashSet<>();
         * entregadores.add(entregadorResponseDTO1);
         * 
         * estabelecimentoPostPutRequestDTO.setEntregadores(entregadores);
         * 
         * // Act
         * String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" +
         * estabelecimento.getId())
         * .contentType(MediaType.APPLICATION_JSON)
         * .param("codigoAcesso", estabelecimento.getCodigoAcesso())
         * .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
         * .andExpect(status().isOk())
         * .andDo(print())
         * .andReturn().getResponse().getContentAsString();
         * 
         * Estabelecimento resultado = objectMapper.readValue(responseJsonString,
         * Estabelecimento.EstabelecimentoBuilder.class).build();
         * 
         * // Assert
         * assertEquals("Estabelecimento Um Alterado", resultado.getEntregadores());
         * }
         */

        @Test
        @DisplayName("Quando alteramos os entregadores do estabelecimento para entregadores inexistentes.")
        void quandoAlteramosEntregadoresDoEstabelecimentoInexistentes() throws Exception {
            // Arrange
            EntregadorResponseDTO entregadorResponseDTO1 = EntregadorResponseDTO.builder()
                    .nome("Rodolfo")
                    .id(1L)
                    .veiculo(
                            Veiculo.builder()
                                    .placa("VEBR2014")
                                    .tipo(TipoVeiculoEnum.CARRO)
                                    .cor("Prata")
                                    .build())
                    .build();

            Set<EntregadorResponseDTO> entregadores = new HashSet<>();
            entregadores.add(entregadorResponseDTO1);
            
            estabelecimentoPostPutRequestDTO.setEntregadores(entregadores);

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);
            
            // Assert
            assertAll(
                    //TODO: Should this commented line happen?
                    //() -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("O entregador consultado nao existe!", resultado.getMessage()));
        }

        @Test
        @DisplayName("Quando alteramos os entregadores do estabelecimento para um nulo")
        void quandoAlteramosEntregadoresDoEstabelecimentoNulo() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setEntregadores(null);

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("O estabelecimento deve ter entregadores.", resultado.getErrors().get(0)));
        }

        @Test
        @DisplayName("Quando alteramos os entregadores do estabelecimento para um conjunto vazio")
        void quandoAlteramosEntregadoresDoEstabelecimentoVazio() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setEntregadores(new HashSet<>());

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            EstabelecimentoResponseDTO resultado = objectMapper
                    .readValue(responseJsonString, EstabelecimentoResponseDTO.EstabelecimentoResponseDTOBuilder.class)
                    .build();

            // Assert
            assertAll(
                    () -> assertEquals(estabelecimentoPostPutRequestDTO.getEntregadores().size(),
                            resultado.getEntregadores().size()),
                    () -> assertEquals(0, resultado.getEntregadores().size()));
        }
    }

    @Nested
    @DisplayName("Conjunto de casos de verificação do código de acesso")
    class EstabelecimentoVerificacaoCodigoAcesso {

        @Test
        @DisplayName("Quando alteramos o código de acesso do estabelecimento para um valor nulo")
        void quandoAlteramosCodigoAcessoDoEstabelecimentoNulo() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setCodigoAcesso(null);

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("Codigo de acesso obrigatorio", resultado.getErrors().get(0)));
        }

        @Test
        @DisplayName("Quando alteramos o código de acesso do estabelecimento para ter mais de 6 digitos")
        void quandoAlteramosCodigoAcessoDoEstabelecimentoMaisDe6Digitos() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setCodigoAcesso("1234567");

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos",
                            resultado.getErrors().get(0)));
        }

        @Test
        @DisplayName("Quando alteramos o código de acesso do estabelecimento para ter menos de 6 digitos")
        void quandoAlteramosCodigoAcessoDoEstabelecimentoMenosDe6Digitos() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setCodigoAcesso("12345");

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos",
                            resultado.getErrors().get(0)));
        }

        @Test
        @DisplayName("Quando alteramos o código de acesso do estabelecimento para possuir caracteres não numéricos")
        void quandoAlteramosCodigoAcessoDoEstabelecimentoCaracteresNaoNumericos() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setCodigoAcesso("a*c4e@");

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos",
                            resultado.getErrors().get(0)));
        }
    }

    @Nested
    @DisplayName("Conjunto de casos de verificação dos fluxos básicos API Rest")
    class EstabelecimentoVerificacaoFluxosBasicosApiRest {

        @Test
        @DisplayName("Quando buscamos por todos os estabelecimentos salvos")
        void quandoBuscamosPorTodosEstabelecimentoSalvos() throws Exception {
            // Arrange
            // Vamos ter 3 estabelecimentos no banco
            Estabelecimento estabelecimento2 = Estabelecimento.builder()
                    .codigoAcesso("542136")
                    .entregadores(new HashSet<>())
                    // .sabores(new HashSet<>())
                    .build();
            Estabelecimento estabelecimento3 = Estabelecimento.builder()
                    .codigoAcesso("264892")
                    .entregadores(new HashSet<>())
                    // .sabores(new HashSet<>())
                    .build();
            estabelecimentoRepository.saveAll(Arrays.asList(estabelecimento2, estabelecimento3));

            // Act
            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            List<EstabelecimentoResponseDTO> resultado = objectMapper.readValue(responseJsonString,
                    new TypeReference<>() {
                    });

            // Assert
            assertAll(
                    () -> assertEquals(3, resultado.size(), "Deveriam existir 3 estabelecimentos registrados!"));
        }

        @Test
        @DisplayName("Quando buscamos um estabelecimento salvo pelo id")
        void quandoBuscamosPorUmEstabelecimentoSalvo() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            EstabelecimentoResponseDTO resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {
            });

            // Assert
            assertAll(
                    () -> assertEquals(estabelecimento.getId().longValue(), resultado.getId().longValue(),
                            "Os IDs deveriam ser iguais!"),
                    () -> assertEquals(estabelecimentoPostPutRequestDTO.getEntregadores().size(),
                            resultado.getEntregadores().size(),
                            "Os conjuntos de entregadores deveriam possuir tamanhos iguais!"),
                    () -> assertTrue(
                            estabelecimentoPostPutRequestDTO.getEntregadores().containsAll(resultado.getEntregadores()),
                            "Os conjuntos de entregadores deveriam possuir o mesmo conteúdo!")
            // () -> assertEquals(estabelecimento.getSabores().size(),
            // resultado.getSabores().size()),
            // () ->
            // assertTrue(estabelecimento.getSabores().containsAll(resultado.getSabores()))
            );
        }

        @Test
        @DisplayName("Quando buscamos um estabelecimento inexistente")
        void quandoBuscamosPorUmEstabelecimentoInexistente() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + 999999999)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O estabelecimento consultado nao existe!", resultado.getMessage(),
                    "As mensagens de exceção deveriam ser iguais!");
        }

        @Test
        @DisplayName("Quando criamos um novo estabelecimento com dados válidos")
        void quandoCriamosEstabelecimentoValido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(post(URI_ESTABELECIMENTOS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isCreated()) // Codigo 201
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            EstabelecimentoResponseDTO resultado = objectMapper
                    .readValue(responseJsonString, EstabelecimentoResponseDTO.EstabelecimentoResponseDTOBuilder.class)
                    .build();

            // Assert
            assertAll(
                    () -> assertNotNull(resultado.getId(), "O id gerado não deve ser nulo!"),
                    () -> assertEquals(estabelecimentoPostPutRequestDTO.getEntregadores().size(),
                            resultado.getEntregadores().size(),
                            "O tamanho dos conjuntos de entregadores devem ser iguais!"),
                    () -> assertTrue(
                            estabelecimentoPostPutRequestDTO.getEntregadores().containsAll(resultado.getEntregadores()),
                            "Os conjuntos devem possuir os mesmos entregadores.")
            // () -> assertEquals(estabelecimentoPostPutRequestDTO.getSabores().size(),
            // resultado.getSabores().size()),
            // () ->
            // assertTrue(estabelecimentoPostPutRequestDTO.getSabores().containsAll(resultado.getSabores()))
            );

        }

        @Test
        @DisplayName("Quando alteramos o estabelecimento com dados válidos")
        void quandoAlteramosEstabelecimentoValido() throws Exception {
            // Arrange
            Long estabelecimentoId = estabelecimento.getId();

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            EstabelecimentoResponseDTO resultado = objectMapper
                    .readValue(responseJsonString, EstabelecimentoResponseDTO.EstabelecimentoResponseDTOBuilder.class)
                    .build();

            // Assert TODO: assertEntregadores and Sabores
            assertAll(
                    () -> assertEquals(resultado.getId().longValue(), estabelecimentoId,
                            "Os ids deveriam ser iguais!"));
        }

        @Test
        @DisplayName("Quando alteramos o estabelecimento inexistente")
        void quandoAlteramosEstabelecimentoInexistente() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + 99999L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                    () -> assertEquals("O estabelecimento consultado nao existe!", resultado.getMessage(),
                            "As mensagens de exceção deveriam ser iguais!"));
        }

        @Test
        @DisplayName("Quando alteramos o estabelecimento passando código de acesso inválido")
        void quandoAlteramosEstabelecimentoCodigoAcessoInvalido() throws Exception {
            // Arrange
            Long estabelecimentoId = estabelecimento.getId();

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimentoId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", "invalido")
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Codigo de acesso invalido!", resultado.getMessage(),
                    "Os códigos de acesso deveriam ser iguais!");
        }

        @Test
        @DisplayName("Quando excluímos um estabelecimento salvo")
        void quandoExcluimosEstabelecimentoValido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(delete(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isNoContent()) // Codigo 204
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            // Assert
            assertTrue(responseJsonString.isBlank(), "A resposta deveria ter sido vazia!");
        }

        @Test
        @DisplayName("Quando excluímos um estabelecimento inexistente")
        void quandoExcluimosEstabelecimentoInexistente() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(delete(URI_ESTABELECIMENTOS + "/" + 999999)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O estabelecimento consultado nao existe!", resultado.getMessage(),
                    "O estabelecimento não deveria existir!");
        }

        @Test
        @DisplayName("Quando excluímos um estabelecimento salvo passando código de acesso inválido")
        void quandoExcluimosEstabelecimentoCodigoAcessoInvalido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(delete(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", "invalido"))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Codigo de acesso invalido!", resultado.getMessage(),
                    "Não deveria existir esse código de acesso para estabelecimentos!");
        }
    }
}
