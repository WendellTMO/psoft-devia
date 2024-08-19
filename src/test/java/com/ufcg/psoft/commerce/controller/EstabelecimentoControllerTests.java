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
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.CustomErrorType;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.repository.SaborRepository;

import jakarta.transaction.Transactional;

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
    SaborRepository saborRepository;

    @Autowired
    private ModelMapper modelMapper;

    ObjectMapper objectMapper = new ObjectMapper();

    Estabelecimento estabelecimento;

    EstabelecimentoPostPatchRequestDTO estabelecimentoPostPutRequestDTO;

    Sabor sabor;
    Sabor outroSabor;

    SaborPostPutRequestDTO saborPostPutRequestDTO;
    SaborPostPutRequestDTO outroSaborPostPutRequestDTO;

    @BeforeEach
    void setup() {
        // Object Mapper suporte para LocalDateTime
        objectMapper.registerModule(new JavaTimeModule());

        estabelecimento = estabelecimentoRepository.save(Estabelecimento.builder()
                .codigoAcesso("123456")
                .build());

        saborPostPutRequestDTO = SaborPostPutRequestDTO.builder()
                .nome("Calabresa")
                .tipo(TipoSaborEnum.SALGADA)
                .valorM(25.50)
                .valorG(32.5)
                .disponivel(true)
                .build();
        estabelecimentoPostPutRequestDTO = modelMapper.map(estabelecimento, EstabelecimentoPostPatchRequestDTO.class);
        
        outroSaborPostPutRequestDTO = SaborPostPutRequestDTO.builder()
                .nome("Nutella")
                .tipo(TipoSaborEnum.DOCE)
                .valorM(30.50)
                .valorG(40.50)
                .disponivel(true)
                .build();
        estabelecimentoPostPutRequestDTO = modelMapper.map(estabelecimento, EstabelecimentoPostPatchRequestDTO.class);
    }

    @AfterEach
    void tearDown() {
        estabelecimentoRepository.deleteAll();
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
                    .sabores(new HashSet<>())
                    .build();
            Estabelecimento estabelecimento3 = Estabelecimento.builder()
                    .codigoAcesso("264892")
                    .entregadores(new HashSet<>())
                    .sabores(new HashSet<>())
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
                            "Os IDs deveriam ser iguais!")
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
                    () -> assertNotNull(resultado.getId(), "O id não deve ser nulo!"),
                    () -> assertEquals(estabelecimento.getCodigoAcesso(), 
                    estabelecimentoRepository.findById(resultado.getId()).get().getCodigoAcesso(), "Os códigos de acesso deveriam ser iguais!")
            );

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

        @Test
        @Transactional
        @DisplayName("Quando adicionamos um novo sabor com dados válidos")
        void quandoAdicionamosSaborValido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(post(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/sabor")
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(saborPostPutRequestDTO)))
                    .andExpect(status().isCreated()) // Codigo 201
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            EstabelecimentoResponseDTO resultado = objectMapper
                    .readValue(responseJsonString, EstabelecimentoResponseDTO.EstabelecimentoResponseDTOBuilder.class)
                    .build();
        
        
            // Assert
            assertAll(
                    () -> assertNotNull(resultado.getId(), "O id não deve ser nulo!"),
                    () -> assertEquals(estabelecimento.getCodigoAcesso(), 
                    estabelecimentoRepository.findById(resultado.getId()).get().getCodigoAcesso(), "Os códigos de acesso deveriam ser iguais!"),
                    () -> assertEquals(1, resultado.getSabores().size())
            );

        }
    }
    @Nested
    @DisplayName("Conjunto de casos de verificação da listagem dos sabores por meio do cardapio")
    class EstabelecimentoVerificacaoCardapio {

        void adicionaSabores() throws Exception {
                String saborSalgado = driver.perform(post(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/sabor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(saborPostPutRequestDTO)))
                        .andExpect(status().isCreated()) 
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
           
                String saborDoce = driver.perform(post(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/sabor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(outroSaborPostPutRequestDTO)))
                        .andExpect(status().isCreated()) 
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
        }

        @Test
        @Transactional
        @DisplayName("Quando listamos todos os sabores")
        void quandoListamosTodosSabores() throws Exception {

            adicionaSabores();

            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio")
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isOk()) 
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();
        
            List<SaborResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference<List<SaborResponseDTO>>() {});        

            assertEquals(2, resultado.size());
        }

        @Test
        @Transactional
        @DisplayName("Quando listamos todos os sabores salgados")
        void quandoListamosSaboresSalgados() throws Exception {

            adicionaSabores();

            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio/" + saborPostPutRequestDTO.getTipo())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isOk()) 
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();
        
            List<SaborResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference<List<SaborResponseDTO>>() {});        

            assertAll(
                () -> assertEquals(1, resultado.size()),
                () -> assertEquals("Calabresa", resultado.get(0).getNome()),
                () -> assertEquals(TipoSaborEnum.SALGADA, resultado.get(0).getTipo()),
                () -> assertEquals(25.50, resultado.get(0).getValorM()),
                () -> assertEquals(32.50, resultado.get(0).getValorG()),
                () -> assertTrue(resultado.get(0).isDisponivel())
            );
        }


        @Test
        @Transactional
        @DisplayName("Quando listamos todos os sabores doces")
        void quandoListamosSaboresDoces() throws Exception {

            adicionaSabores();

            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio/" + outroSaborPostPutRequestDTO.getTipo())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isOk()) 
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();
        
            List<SaborResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference<List<SaborResponseDTO>>() {});        

            assertAll(
                () -> assertEquals(1, resultado.size()),
                () -> assertEquals("Nutella", resultado.get(0).getNome()),
                () -> assertEquals(TipoSaborEnum.DOCE, resultado.get(0).getTipo()),
                () -> assertEquals(30.50, resultado.get(0).getValorM()),
                () -> assertEquals(40.50, resultado.get(0).getValorG()),
                () -> assertTrue(resultado.get(0).isDisponivel())
            );
        }

    }

}
