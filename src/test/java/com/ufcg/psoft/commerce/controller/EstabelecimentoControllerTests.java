package com.ufcg.psoft.commerce.controller;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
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
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.CustomErrorType;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Endereco;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.Veiculo;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.model.enums.TipoVeiculoEnum;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.repository.SaborRepository;

import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes do controlador de Estabelecimentos")
public class EstabelecimentoControllerTests {

    final String URI_ESTABELECIMENTOS = "/estabelecimento";
    
    String URI_SABORES_ESTABELECIMENTO;

    @Autowired
    MockMvc driver;

    @Autowired
    EstabelecimentoRepository estabelecimentoRepository;
    
    @Autowired
    SaborRepository saborRepository;

    @Autowired
    EntregadorRepository entregadorRepository;

    @Autowired
    private ModelMapper modelMapper;

    ObjectMapper objectMapper = new ObjectMapper();

    Estabelecimento estabelecimento;

    Entregador entregador;

    Associacao associacao;

    @Autowired
    AssociacaoRepository associacaoRepository;

    EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO;

    Sabor sabor;
    Sabor outroSabor;

    SaborPostRequestDTO saborPostRequestDTO;

    SaborPutRequestDTO saborPutRequestDTO;

    SaborPostRequestDTO outroSaborPostRequestDTO;

    SaborPutRequestDTO outroSaborPutRequestDTO;

    @Autowired
    ClienteRepository clienteRepository;

    Cliente cliente;

    @BeforeEach
    void setup() {
        // Object Mapper suporte para LocalDateTime
       objectMapper.registerModule(new JavaTimeModule());

        estabelecimento = estabelecimentoRepository.save(Estabelecimento.builder()
                .codigoAcesso("123456")
                .build());

        sabor = saborRepository.save(Sabor.builder()
                .nome("Calabresa")
                .tipo(TipoSaborEnum.SALGADA)
                .valorM(25.50)
                .valorG(32.5)
                .estabelecimento(estabelecimento)
                .disponivel(false)
                .clientesInteressados(new ArrayList<>())
                .build());
        
        outroSaborPostRequestDTO = SaborPostRequestDTO.builder()
                .nome("Nutella")
                .tipo(TipoSaborEnum.DOCE)
                .valorM(30.50)
                .valorG(40.50)
                .build();
        
        estabelecimentoPostPutRequestDTO = modelMapper.map(estabelecimento, EstabelecimentoPostPutRequestDTO.class); 

        entregador = entregadorRepository.save(Entregador.builder()
                .nome("Jose Entregas")
                .veiculo(
                        Veiculo.builder()
                        .placa("WTMO65")
                        .tipo(TipoVeiculoEnum.CARRO)
                        .cor("vermelho")
                        .build()
                )
                .codigoAcesso("000000")
                .build());

        associacao = associacaoRepository.save(
                Associacao.builder()
                .entregador(entregador)
                .estabelecimento(estabelecimento)
                .build()
        );

        cliente = clienteRepository.save(Cliente.builder()
                .nome("Cliente Um da Silva")
                .endereco(
                        Endereco.builder()
                        .rua("Rua dos Testes")
                        .numero("123")
                        .complemento("Apt 1")
                        .bairro("Centro")
                        .cep("12345-678")
                        .build()
                )
                .saboresInteresse(new ArrayList<>())
                .codigoAcesso("123456")
                .build()
        );

        
       saborPostRequestDTO = modelMapper.map(sabor, SaborPostRequestDTO.class);
       saborPutRequestDTO = modelMapper.map(sabor, SaborPutRequestDTO.class);
       estabelecimentoPostPutRequestDTO = modelMapper.map(estabelecimento, EstabelecimentoPostPutRequestDTO.class);
       URI_SABORES_ESTABELECIMENTO = URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio";
    }

    @AfterEach
    void tearDown() {
        associacaoRepository.deleteAll();
        saborRepository.deleteAll();
        entregadorRepository.deleteAll();
        estabelecimentoRepository.deleteAll();
        clienteRepository.deleteAll();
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
        @Transactional
        @DisplayName("Quando buscamos por todos os estabelecimentos salvos")
        void quandoBuscamosPorTodosEstabelecimentoSalvos() throws Exception {
            // Arrange
            // Vamos ter 3 estabelecimentos no bancos
            Estabelecimento estabelecimento2 = Estabelecimento.builder()
                    .codigoAcesso("542136")
                    .build();
            Estabelecimento estabelecimento3 = Estabelecimento.builder()
                    .codigoAcesso("264892")
                    .build();

            estabelecimentoRepository.saveAll(List.of(estabelecimento2, estabelecimento3));

            // Act
            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS)
                    .contentType(MediaType.APPLICATION_JSON))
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
        @Transactional
        @DisplayName("Quando buscamos um estabelecimento salvo pelo id")
        void quandoBuscamosPorUmEstabelecimentoSalvo() throws Exception {
            // Arrange
            SaborResponseDTO saborResponseDTO = modelMapper.map(sabor, SaborResponseDTO.class);

            // Act
            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(estabelecimentoPostPutRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            EstabelecimentoResponseDTO resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {
            });

            Set<SaborResponseDTO> sabores = Set.of(saborResponseDTO);

            Set<EntregadorResponseDTO> entregadores = objectMapper.readValue(objectMapper.writeValueAsString(estabelecimento.getEntregadores()),
            new TypeReference<>() {});

            // Assert
            assertAll(
                () -> assertEquals(estabelecimento.getId().longValue(), resultado.getId().longValue(),
                            "Os IDs deveriam ser iguais!"),
                () -> assertEquals(sabores.size(), resultado.getSabores().size(), "Os conjuntos de sabores deveriam possuir o mesmo tamanho!"),
                () -> assertTrue(sabores.containsAll(resultado.getSabores()), "Os conjuntos de sabores deveriam ser iguais!"),
                () -> assertEquals(estabelecimento.getEntregadores().size(), resultado.getEntregadores().size(), "Os conjuntos de entregadores deveriam possuir o mesmo tamanho!"),
                () -> assertTrue(entregadores.containsAll(resultado.getEntregadores()), "Os conjuntos de entregadores deveriam ser iguais!")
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
        @Transactional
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
        @DisplayName("Quando buscamos por todos sabores salvos do estabelecimento")
        void quandoBuscamosPorTodosSaboresSalvosEstabelecimento() throws Exception {
            // Arrange
            // Vamos ter 3 sabores nesse estabelecimento
            SaborPostRequestDTO saborPostRequestDTO2 = SaborPostRequestDTO.builder()
                    .nome("Nutella")
                    .tipo(TipoSaborEnum.DOCE)
                    .valorM(25.0)
                    .valorG(30.0)
                    .build();
            SaborPostRequestDTO saborPostRequestDTO3 = SaborPostRequestDTO.builder()
                    .nome("Banoffe")
                    .tipo(TipoSaborEnum.DOCE)
                    .valorM(15.0)
                    .valorG(20.0)
                    .build();

                driver.perform(post(URI_SABORES_ESTABELECIMENTO)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(saborPostRequestDTO2)))
                    .andExpect(status().isCreated()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();
                
                driver.perform(post(URI_SABORES_ESTABELECIMENTO)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(saborPostRequestDTO3)))
                    .andExpect(status().isCreated()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();


            
            // Act
            String responseJsonString = driver.perform(get(URI_SABORES_ESTABELECIMENTO)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(saborPostRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            List<SaborResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});

            // Assert
            assertEquals(3, resultado.size());
        }

        @Test
        @DisplayName("Quando buscamos um sabor salvo em um estabelecimento pelo id")
        void quandoBuscamosPorUmSaborSalvoEstabelecimento() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(get(URI_SABORES_ESTABELECIMENTO + "/" + sabor.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            SaborResponseDTO resultado = objectMapper.readValue(responseJsonString, SaborResponseDTO.SaborResponseDTOBuilder.class).build();

            // Assert
            assertAll(
                    () -> assertEquals(sabor.getId().longValue(), resultado.getId().longValue()),
                    () -> assertEquals(sabor.getNome(), resultado.getNome()),
                    () -> assertEquals(sabor.getTipo(), resultado.getTipo()),
                    () -> assertEquals(sabor.getValorM(), resultado.getValorM()),
                    () -> assertEquals(sabor.getValorG(), resultado.getValorG()),
                    () -> assertEquals(sabor.isDisponivel(), resultado.isDisponivel())
            );
        }

        @Test
        @DisplayName("Quando buscamos um sabor inexistente")
        void quandoBuscamosPorUmSaborInexistente() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(get(URI_SABORES_ESTABELECIMENTO + "/999999")
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O sabor consultado nao existe!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando buscamos um sabor com código de acesso inválido")
        void quandoBuscamosPorUmSaborComCodigoInvalido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(get(URI_SABORES_ESTABELECIMENTO + "/" + sabor.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", "999999"))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Codigo de acesso invalido!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando adicionamos um novo sabor ao estabelecimento com dados válidos")
        void quandoAdicionamosSaborValido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(post(URI_SABORES_ESTABELECIMENTO)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(saborPostRequestDTO)))
                    .andExpect(status().isCreated()) // Codigo 201
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            SaborResponseDTO resultado = objectMapper
                    .readValue(responseJsonString, SaborResponseDTO.SaborResponseDTOBuilder.class)
                    .build();
        
            // Assert
            assertAll(
                    () -> assertEquals(saborPostRequestDTO.getNome(), resultado.getNome()),
                    () -> assertEquals(saborPostRequestDTO.getTipo(), resultado.getTipo()),
                    () -> assertEquals(saborPostRequestDTO.getValorM(), resultado.getValorM()),
                    () -> assertEquals(saborPostRequestDTO.getValorG(), resultado.getValorG()),
                    () -> assertEquals(true, resultado.isDisponivel())
            );

        }

        @Test
        @DisplayName("Quando adicionamos um novo sabor ao estabelecimento com código de acesso inválido")
        void quandoAdicionamosSaborComCodigoAcessoInvalido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(post(URI_SABORES_ESTABELECIMENTO)
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", "944675")
                            .content(objectMapper.writeValueAsString(saborPostRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Codigo de acesso invalido!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando adicionamos um novo sabor a um estabelecimento inexistente")
        void quandoAdicionamosSaborEstabelecimentoInexistente() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(post(URI_ESTABELECIMENTOS + "/94564/cardapio")
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                            .content(objectMapper.writeValueAsString(saborPostRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O estabelecimento consultado nao existe!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando alteramos o sabor de um estabelecimento com dados válidos")
        void quandoAlteramosSaborValido() throws Exception {
            // Arrange
            Long saborId = sabor.getId();

            SaborPutRequestDTO novoSaborPutRequestDTO = SaborPutRequestDTO.builder()
                        .nome("Catupiry")
                        .tipo(TipoSaborEnum.SALGADA)
                        .valorM(25)
                        .valorG(35)
                        .disponivel(true)
                        .build();

            // Act
            String responseJsonString = driver.perform(put(URI_SABORES_ESTABELECIMENTO + "/" + saborId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                            .content(objectMapper.writeValueAsString(novoSaborPutRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            SaborResponseDTO resultado = objectMapper.readValue(responseJsonString, SaborResponseDTO.SaborResponseDTOBuilder.class).build();

            // Assert
            assertAll(
                    () -> assertEquals(resultado.getId().longValue(), saborId),
                    () -> assertEquals(novoSaborPutRequestDTO.getNome(), resultado.getNome()),
                    () -> assertEquals(novoSaborPutRequestDTO.getTipo(), resultado.getTipo()),
                    () -> assertEquals(novoSaborPutRequestDTO.getValorM(), resultado.getValorM()),
                    () -> assertEquals(novoSaborPutRequestDTO.getValorG(), resultado.getValorG()),
                    () -> assertEquals(novoSaborPutRequestDTO.getDisponivel(), resultado.isDisponivel())
            );
        }

        @Test
        @DisplayName("Quando disponibilizamos um sabor em um estabelecimento com dados válidos")
        void quandoDisponibilizamosSaborValido() throws Exception {
        //     Arrange
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            System.setOut(new PrintStream(outputStream));

            sabor.getClientesInteressados().add(cliente);

            SaborPutRequestDTO novoSaborPutRequestDTO = SaborPutRequestDTO.builder()
                .nome("Calabresa")
                .tipo(TipoSaborEnum.SALGADA)
                .valorM(25.50)
                .valorG(32.5)
                .disponivel(true)
                .build();

            // Act
            String responseJsonString = driver.perform(put(URI_SABORES_ESTABELECIMENTO + "/" + sabor.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                            .content(objectMapper.writeValueAsString(novoSaborPutRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            SaborResponseDTO resultado = objectMapper.readValue(responseJsonString, SaborResponseDTO.SaborResponseDTOBuilder.class).build();

            // Assert
            String notificacao = "[Notificacao enviada para cliente '" + cliente.getNome() + "' (id: " + cliente.getId() + ")]" 
            +": O sabor '" + sabor.getNome() + "'' esta disponivel no estabelecimento '" + sabor.getEstabelecimento() +"'!";
            
            assertAll(
                    () -> assertTrue(outputStream.toString().contains(notificacao)),
                    () -> assertEquals(novoSaborPutRequestDTO.getDisponivel(), resultado.isDisponivel())
            );
        }

        @Test
        @DisplayName("Quando alteramos um sabor inexistente")
        void quandoAlteramosSaborInexistente() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(put(URI_SABORES_ESTABELECIMENTO + "/999999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                            .content(objectMapper.writeValueAsString(saborPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 404
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O sabor consultado nao existe!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando alteramos um sabor de um estabelecimento com código de acesso inválido")
        void quandoAlteramosSaborEstabelecimentoComCodigoAcessoInvalido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(put(URI_SABORES_ESTABELECIMENTO + "/" + sabor.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", "999999")
                            .content(objectMapper.writeValueAsString(saborPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Codigo de acesso invalido!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando excluímos um sabor salvo de um estabelecimento")
        void quandoExcluimosSaborEstabelecimentoValido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(delete(URI_SABORES_ESTABELECIMENTO + "/" + sabor.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isNoContent()) // Codigo 204
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            // Assert
            assertTrue(responseJsonString.isBlank());
        }

        @Test
        @DisplayName("Quando excluímos um sabor de um estabelecimento com código de acesso inválido")
        void quandoExcluimosSaborEstabelecimentoComCodigoAcessoInvalido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(delete(URI_SABORES_ESTABELECIMENTO + "/" + sabor.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", "999999"))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Codigo de acesso invalido!", resultado.getMessage());
        }
    }
    @Nested
    @DisplayName("Conjunto de casos de verificação da listagem dos sabores por meio do cardapio")
    class EstabelecimentoVerificacaoCardapio {

        void adicionaSabores() throws Exception {
                String saborSalgado = driver.perform(post(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(saborPostRequestDTO)))
                        .andExpect(status().isCreated()) 
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
           
                String saborDoce = driver.perform(post(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(outroSaborPostRequestDTO)))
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

            assertEquals(3, resultado.size());
        }

        @Test
        @Transactional
        @DisplayName("Quando listamos todos os sabores salgados")
        void quandoListamosSaboresSalgados() throws Exception {

            adicionaSabores();

            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio/tipo")
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("tipo", saborPostRequestDTO.getTipo().toString())
                    .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isOk()) 
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();
        
            List<SaborResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference<List<SaborResponseDTO>>() {});        

            assertAll(
                () -> assertEquals(2, resultado.size()),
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

            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio/tipo")
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("tipo", outroSaborPostRequestDTO.getTipo().name())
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
    @Nested
    @DisplayName("Verificações de associações")
    class AssociacaoVerificacao{

        @Test
        @DisplayName("Aceitar Associação de Entregador")
        @Transactional
        void aceitarEntregador() throws Exception {
            // Arrange
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                .status(AssociacaoStatusEnum.APROVADO)
                .build();

            // Act
            String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();
            AssociacaoResponseDTO resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});
            
            // Assert
            assertAll(
                () -> assertEquals(AssociacaoStatusEnum.APROVADO, resultado.getStatus()),
                () -> assertEquals(resultado.getStatus(), associacaoRepository.findById(associacao.getId()).get().getStatus())
            );
        }

        @Test
        @Transactional
        @DisplayName("Recusar Associação de Entregador")
        void recusarEntregador() throws Exception {
            // Arrange
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                .status(AssociacaoStatusEnum.REPROVADO)
                .build();

            // Act
            String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            AssociacaoResponseDTO resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});

            // Assert
            assertAll(
                () -> assertEquals(AssociacaoStatusEnum.REPROVADO, resultado.getStatus()),
                () -> assertEquals(resultado.getStatus(), associacaoRepository.findById(associacao.getId()).get().getStatus())
            );
        }

        @Test
        @DisplayName("Recusar Associação de Id Nulo")
        void recusarAssociacaoNulo() throws Exception {
            // Arrange
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                .status(AssociacaoStatusEnum.REPROVADO)
                .build();

            // Act
            String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + null)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();
        
            // The request above failed because it cannot parse null to java.lang.Long, it wasn't a CustomError
            assertTrue(responseJsonString.isBlank(), "A mensagem deveria ter sido vazia!");
        }

        @Test
        @DisplayName("Recusar Associação com Id Inexistente")
        void recusarAssociacaoInexistente() throws Exception {
            // Arrange
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                .status(AssociacaoStatusEnum.REPROVADO)
                .build();

            // Act
            String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/100001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

           CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

           // Assert
           assertEquals(resultado.getMessage(), "A associacao nao existe.");
        }

        @Test
        @DisplayName("Recusar Associação com Código de Acesso Inválido")
        void recusarAssociacaoCodigoInvalido() throws Exception {
            // Arrange
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                .status(AssociacaoStatusEnum.REPROVADO)
                .build();

            // Act
            String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                .param("codigoAcesso", "100001"))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals(resultado.getMessage(), "Codigo de acesso invalido!");
        }
    }        
}
