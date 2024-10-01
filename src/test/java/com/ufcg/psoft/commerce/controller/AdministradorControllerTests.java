package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.exception.CustomErrorType;
import com.ufcg.psoft.commerce.model.*;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import org.junit.jupiter.api.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes do controlador de Estabelecimentos")
public class AdministradorControllerTests {

    private final String URI_ESTABELECIMENTOS = "/administrador/estabelecimento";
    
    @Autowired
    private MockMvc driver;

    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;

    @Autowired
    private ModelMapper modelMapper;

    private ObjectMapper objectMapper = new ObjectMapper();

    private Estabelecimento estabelecimento;

    private EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO;

    @BeforeEach
    void setup() {
        // Object Mapper suporte para LocalDateTime
        objectMapper.registerModule(new JavaTimeModule());

        estabelecimento = estabelecimentoRepository.save(Estabelecimento.builder()
                .codigoAcesso("123456")
                .nome("Estabelecimento dos Testes")
                .build());

        estabelecimentoPostPutRequestDTO = modelMapper.map(estabelecimento, EstabelecimentoPostPutRequestDTO.class);
    }

    @AfterEach
    void tearDown() {
        estabelecimentoRepository.deleteAll();
    }

    @Nested
    @DisplayName("Conjunto de casos de verificação do código de acesso")
    class EstabelecimentoVerificacaoCodigoAcesso {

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
                            resultado.getErrors().get(0))
                );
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
    @DisplayName("Conjunto de casos de verificação de nome")
    class EstabelecimentoVerificacaoNome {

        @Test
        @DisplayName("Quando alteramos o nome do estabelecimento com dados válidos")
        void quandoAlteramosNomeDoEstabelecimentoValido() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setNome("Estabelecimento alterado");

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            EstabelecimentoDetailResponseDTO resultado = objectMapper.readValue(responseJsonString, EstabelecimentoDetailResponseDTO.class);

            // Assert
            assertEquals("Estabelecimento alterado", resultado.getNome());
        }

        @Test
        @DisplayName("Quando alteramos o nome do estabelecimento nulo")
        void quandoAlteramosNomeDoEstabelecimentoNulo() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setNome(null);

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
                () -> assertEquals("Nome obrigatorio", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Quando alteramos o nome do estabelecimento vazio")
        void quandoAlteramosNomeDoEstabelecimentoVazio() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setNome("");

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
                () -> assertEquals("Nome obrigatorio", resultado.getErrors().get(0))
            );
        }
    }
    @Nested
    @DisplayName("Conjunto de casos de verificação dos fluxos básicos API Rest")
    class EstabelecimentoVerificacaoFluxosBasicosApiRest {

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

            EstabelecimentoDetailResponseDTO resultado = objectMapper
                    .readValue(responseJsonString, EstabelecimentoDetailResponseDTO.class);

            // Assert
            assertAll(
                    () -> assertNotNull(resultado.getId(), "O id não deve ser nulo!"),
                    () -> assertEquals(estabelecimento.getCodigoAcesso(), 
                    estabelecimentoRepository.findById(resultado.getId()).get().getCodigoAcesso(), "Os códigos de acesso deveriam ser iguais!")
            );

        }

        @Test
        @DisplayName("Quando criamos um novo estabelecimento com dados inválidos")
        void quandoCriamosEstabelecimentoInvalido() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setCodigoAcesso("12345");
            estabelecimentoPostPutRequestDTO.setNome("");

            // Act
            String responseJsonString = driver.perform(post(URI_ESTABELECIMENTOS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals(2, resultado.getErrors().size()),
                    () -> assertTrue(resultado.getErrors().contains("Codigo de acesso deve ter exatamente 6 digitos numericos")),
                    () -> assertTrue(resultado.getErrors().contains("Nome obrigatorio"))
            );

        }

        @Test
        @DisplayName("Quando alteramos um estabelecimento existente com dados válidos")
        void quandoAlteramosEstabelecimentoValido() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setNome("Estabelecimento alterado");
            estabelecimentoPostPutRequestDTO.setCodigoAcesso("974651");

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            EstabelecimentoDetailResponseDTO resultado = objectMapper
                    .readValue(responseJsonString, EstabelecimentoDetailResponseDTO.class);

            // Assert
            assertAll(
                    () -> assertEquals(estabelecimento.getId(), resultado.getId(), "Os ids devem ser iguais!"),
                    () -> assertEquals("Estabelecimento alterado", resultado.getNome()),
                    () -> assertEquals("974651", 
                    estabelecimentoRepository.findById(resultado.getId()).get().getCodigoAcesso(), "Os códigos de acesso deveriam ser iguais!")
            );

        }

        @Test
        @DisplayName("Quando alteramos um estabelecimento inexistente")
        void quandoAlteramosEstabelecimentoInexistente() throws Exception {
            // Arrange
            estabelecimentoPostPutRequestDTO.setNome("Estabelecimento alterado");

            // Act
            String responseJsonString = driver.perform(put(URI_ESTABELECIMENTOS + "/9894949")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O estabelecimento consultado nao existe!", resultado.getMessage(),
                "O estabelecimento não deveria existir!");

        }

        @Test
        @DisplayName("Quando excluímos um estabelecimento salvo")
        void quandoExcluimosEstabelecimentoValido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(delete(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON))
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
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O estabelecimento consultado nao existe!", resultado.getMessage(),
                    "O estabelecimento não deveria existir!");
        }
    }
}
