package com.ufcg.psoft.commerce.controller;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import com.ufcg.psoft.commerce.model.*;
import com.ufcg.psoft.commerce.model.enums.*;
import com.ufcg.psoft.commerce.model.state.PedidoEmPreparo;
import com.ufcg.psoft.commerce.model.state.PedidoEmRota;
import com.ufcg.psoft.commerce.model.state.PedidoEntregue;
import com.ufcg.psoft.commerce.model.state.PedidoPronto;
import com.ufcg.psoft.commerce.model.state.PedidoRecebido;
import com.ufcg.psoft.commerce.repository.*;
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
import com.ufcg.psoft.commerce.dto.cliente.ClienteDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteListResponseDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClientePostPutRequestDTO;

import jakarta.transaction.Transactional;

import com.ufcg.psoft.commerce.dto.endereco.EnderecoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.dto.pizza.PizzaPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.CustomErrorType;

import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes do controlador de Clientes")
public class ClienteControllerTests {

    private final String URI_CLIENTES = "/cliente";

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    private final PrintStream originalOut = System.out;

    @Autowired
    private MockMvc driver;

    @Autowired
    private ClienteRepository clienteRepository;

    private ModelMapper modelMapper = new ModelMapper();

    private ObjectMapper objectMapper = new ObjectMapper();

    private Cliente cliente;

    private ClientePostPutRequestDTO clientePostPutRequestDTO;

    private EnderecoPostPutRequestDTO enderecoPostPutRequestDTO;

    @BeforeEach
    void setup() {
        // Object Mapper suporte para LocalDateTime
        objectMapper.registerModule(new JavaTimeModule());

        enderecoPostPutRequestDTO = EnderecoPostPutRequestDTO.builder()
            .rua("Rua dos Testes")
            .numero("123")
            .complemento("Apt 1")
            .bairro("Centro")
            .cep("12345-678")
            .build();

        clientePostPutRequestDTO = ClientePostPutRequestDTO.builder()
            .nome("Cliente Um da Silva")
            .endereco(enderecoPostPutRequestDTO)
            .codigoAcesso("123456")
            .build();

        cliente = clienteRepository.save(modelMapper.map(clientePostPutRequestDTO, Cliente.class));
    }

    @AfterEach
    void tearDown() {
        clienteRepository.deleteAll();
    }

    @Nested
    @DisplayName("Conjunto de casos de verificação de nome")
    class ClienteVerificacaoNome {

        @Test
        @DisplayName("Quando alteramos o nome do cliente com dados válidos")
        void quandoAlteramosNomeDoClienteValido() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setNome("Cliente Um Alterado");

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            Cliente resultado = objectMapper.readValue(responseJsonString, Cliente.ClienteBuilder.class).build();

            // Assert
            assertEquals("Cliente Um Alterado", resultado.getNome());
        }

        @Test
        @DisplayName("Quando alteramos o nome do cliente nulo")
        void quandoAlteramosNomeDoClienteNulo() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setNome(null);

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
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
        @DisplayName("Quando alteramos o nome do cliente vazio")
        void quandoAlteramosNomeDoClienteVazio() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setNome("");

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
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
    @DisplayName("Conjunto de casos de verificação do endereço")
    class ClienteVerificacaoEndereco {

        @Test
        @DisplayName("Quando alteramos o endereço do cliente com dados válidos")
        void quandoAlteramosEnderecoDoClienteValido() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setEndereco(
                EnderecoPostPutRequestDTO.builder()
                .rua("Rua Nova")
                .numero("456")
                .complemento("Apt 2")
                .bairro("Novo Bairro")
                .cep("87654-321")
                .build()
            );

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            ClienteDetailResponseDTO resultado = objectMapper.readValue(responseJsonString, ClienteDetailResponseDTO.class);

            // Assert
            assertEquals("Rua Nova", resultado.getEndereco().getRua());
            assertEquals("456", resultado.getEndereco().getNumero());
            assertEquals("Apt 2", resultado.getEndereco().getComplemento());
            assertEquals("Novo Bairro", resultado.getEndereco().getBairro());
            assertEquals("87654-321", resultado.getEndereco().getCep());
        }

        @Test
        @DisplayName("Quando alteramos o endereço do cliente nulo")
        void quandoAlteramosEnderecoDoClienteNulo() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setEndereco(null);

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertEquals("Endereco obrigatorio", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Quando alteramos o endereço do cliente vazio")
        void quandoAlteramosEnderecoDoClienteVazio() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setEndereco(
                EnderecoPostPutRequestDTO.builder()
                .rua("")
                .numero("")
                .complemento("")
                .bairro("")
                .cep("")
                .build()
            );

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertTrue(resultado.getErrors().get(0).contains("nao pode ser vazio"))
            );
        }
    }

    @Nested
    @DisplayName("Conjunto de casos de verificação do código de acesso")
    class ClienteVerificacaoCodigoAcesso {

        @Test
        @DisplayName("Quando alteramos o código de acesso do cliente nulo")
        void quandoAlteramosCodigoAcessoDoClienteNulo() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setCodigoAcesso(null);

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertEquals("Codigo de acesso obrigatorio", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Quando alteramos o código de acesso do cliente mais de 6 digitos")
        void quandoAlteramosCodigoAcessoDoClienteMaisDe6Digitos() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setCodigoAcesso("1234567");

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Quando alteramos o código de acesso do cliente menos de 6 digitos")
        void quandoAlteramosCodigoAcessoDoClienteMenosDe6Digitos() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setCodigoAcesso("12345");

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Quando alteramos o código de acesso do cliente caracteres não numéricos")
        void quandoAlteramosCodigoAcessoDoClienteCaracteresNaoNumericos() throws Exception {
            // Arrange
            clientePostPutRequestDTO.setCodigoAcesso("a*c4e@");

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos", resultado.getErrors().get(0))
            );
        }
    }

    @Nested
    @DisplayName("Conjunto de casos de verificação dos fluxos básicos API Rest")
    class ClienteVerificacaoFluxosBasicosApiRest {

        @Test
        @DisplayName("Quando buscamos por todos clientes salvos")
        void quandoBuscamosPorTodosClienteSalvos() throws Exception {
            // Arrange
            Endereco enderecoCliente1 = Endereco.builder()
                .rua("Rua dos Lobos")
                .numero("100")
                .complemento("Apt 1")
                .bairro("Bairro das Colinas")
                .cep("87654-321")
                .build();

            Endereco enderecoCliente2 = Endereco.builder()
                .rua("Rua das Ovelhas")
                .numero("200")
                .complemento("Apt 2")
                .bairro("Bairro da Planice")
                .cep("45678-123")
                .build();


            // Vamos ter 3 clientes no banco
            Cliente cliente2 = Cliente.builder()
                .nome("Cliente Dois Almeida")
                .endereco(enderecoCliente1)
                .codigoAcesso("246810")
                .build();
            Cliente cliente3 = Cliente.builder()
                .nome("Cliente Três Lima")
                .endereco(enderecoCliente2)
                .codigoAcesso("135790")
                .build();
            clienteRepository.saveAll(List.of(cliente2, cliente3));

            // Act
            String responseJsonString = driver.perform(get(URI_CLIENTES)
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // Codigo 200
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            List<ClienteListResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference <> () {});

            // Assert
            assertEquals(3, resultado.size());
        }

        @Test
        @DisplayName("Quando buscamos um cliente salvo pelo id")
        void quandoBuscamosPorUmClienteSalvo() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // Codigo 200
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            ClienteDetailResponseDTO resultado = objectMapper.readValue(responseJsonString, ClienteDetailResponseDTO.class);

            // Assert
            assertAll(
                () -> assertEquals(cliente.getId().longValue(), resultado.getId().longValue()),
                () -> assertEquals(cliente.getNome(), resultado.getNome())
            );
        }

        @Test
        @DisplayName("Quando buscamos um cliente inexistente")
        void quandoBuscamosPorUmClienteInexistente() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + 999999999)
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest()) // Codigo 400
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O cliente consultado nao existe!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando criamos um novo cliente com dados válidos")
        void quandoCriarClienteValido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(post(URI_CLIENTES)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isCreated()) // Codigo 201
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            ClienteDetailResponseDTO resultado = objectMapper.readValue(responseJsonString, ClienteDetailResponseDTO.class);

            // Assert
            assertAll(
                () -> assertNotNull(resultado.getId()),
                () -> assertEquals(clientePostPutRequestDTO.getNome(), resultado.getNome())
            );

        }

        @Test
        @DisplayName("Quando alteramos o cliente com dados válidos")
        void quandoAlteramosClienteValido() throws Exception {
            // Arrange
            Long clienteId = cliente.getId();

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isOk()) // Codigo 200
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            ClienteDetailResponseDTO resultado = objectMapper.readValue(responseJsonString, ClienteDetailResponseDTO.class);

            // Assert
            assertAll(
                () -> assertEquals(resultado.getId().longValue(), clienteId),
                () -> assertEquals(clientePostPutRequestDTO.getNome(), resultado.getNome())
            );
        }

        @Test
        @DisplayName("Quando alteramos o cliente inexistente")
        void quandoAlteramosClienteInexistente() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + 99999L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso())
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isBadRequest()) // Codigo 400
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O cliente consultado nao existe!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando alteramos o cliente passando código de acesso inválido")
        void quandoAlteramosClienteCodigoAcessoInvalido() throws Exception {
            // Arrange
            Long clienteId = cliente.getId();

            // Act
            String responseJsonString = driver.perform(put(URI_CLIENTES + "/" + clienteId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", "invalido")
                    .content(objectMapper.writeValueAsString(clientePostPutRequestDTO)))
                .andExpect(status().isBadRequest()) // Codigo 400
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Codigo de acesso invalido!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando excluímos um cliente salvo")
        void quandoExcluimosClienteValido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(delete(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso()))
                .andExpect(status().isNoContent()) // Codigo 204
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            // Assert
            assertTrue(responseJsonString.isBlank());
        }

        @Test
        @DisplayName("Quando excluímos um cliente inexistente")
        void quandoExcluimosClienteInexistente() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(delete(URI_CLIENTES + "/" + 999999)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", cliente.getCodigoAcesso()))
                .andExpect(status().isBadRequest()) // Codigo 400
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O cliente consultado nao existe!", resultado.getMessage());
        }

        @Test
        @DisplayName("Quando excluímos um cliente salvo passando código de acesso inválido")
        void quandoExcluimosClienteCodigoAcessoInvalido() throws Exception {
            // Arrange
            // nenhuma necessidade além do setup()

            // Act
            String responseJsonString = driver.perform(delete(URI_CLIENTES + "/" + cliente.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", "invalido"))
                .andExpect(status().isBadRequest()) // Codigo 400
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Codigo de acesso invalido!", resultado.getMessage());
        }
    }

    @Nested
    @DisplayName("Conjunto de casos de verificação das ações feitas por um cliente para estabelecimento")
    class ClienteVerificacaoIntegracaoEstabelecimento {

        private final String URI_ESTABELECIMENTOS = "/estabelecimento";

        private String URI_SABORES_ESTABELECIMENTO;

        private Estabelecimento estabelecimento;

        private Sabor sabor;

        private SaborPostRequestDTO saborPostRequestDTO;

        private SaborPutRequestDTO saborPutRequestDTO;

        private SaborPostRequestDTO outroSaborPostRequestDTO;

        @Autowired
        EstabelecimentoRepository estabelecimentoRepository;

        @Autowired
        SaborRepository saborRepository;

        @BeforeEach
        void setupEstabelecimento() {
            // Object Mapper suporte para LocalDateTime
            estabelecimento = estabelecimentoRepository.save(Estabelecimento.builder()
                .nome("O melhor estabelecimento")
                .codigoAcesso("123456")
                .build());

            sabor = saborRepository.save(Sabor.builder()
                .nome("Calabresa")
                .tipo(TipoSaborEnum.SALGADA)
                .valorM(25.50)
                .valorG(32.5)
                .estabelecimento(estabelecimento)
                .disponivel(false)
                .build());

            outroSaborPostRequestDTO = SaborPostRequestDTO.builder()
                .nome("Nutella")
                .tipo(TipoSaborEnum.DOCE)
                .valorM(30.50)
                .valorG(40.50)
                .build();
       
            saborPostRequestDTO = modelMapper.map(sabor, SaborPostRequestDTO.class);
            saborPutRequestDTO = modelMapper.map(sabor, SaborPutRequestDTO.class);
            URI_SABORES_ESTABELECIMENTO = URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio";
        }

        @AfterEach
        void tearDownEstabelecimento() {
            saborRepository.deleteAll();
            estabelecimentoRepository.deleteAll();
        }


        @Nested
        @DisplayName("Conjunto de casos de verificação dos pedidos feitos por um cliente")
        class ClienteVerificacaoPedidos {

            SaborResponseDTO saborResponseDTO;

            SaborResponseDTO saborResponseDTO2;

            SaborResponseDTO saborResponseDTO3;

            Pedido pedido;

            Pedido pedidoEntregue;

            List<Pizza> pizzasPedido;

            @Autowired
            PedidoRepository pedidoRepository;

            @Autowired
            PizzaRepository pizzaRepository;

            PizzaPostPutRequestDTO pizzaPostPutRequestDTO;

            PizzaPostPutRequestDTO pizzaPostPutRequestDTO2;

            private Entregador entregador;

            private Associacao associacao;

            @Autowired
            private EntregadorRepository entregadorRepository;
        
            @Autowired
            private AssociacaoRepository associacaoRepository;

            @BeforeEach
            void setupInteresse(){
                System.setOut(new PrintStream(outContent));
            }

            @AfterEach
            void tearDownInteresse(){
                System.setOut(originalOut);
            }

            @BeforeEach
            void setupPedido() {
                Estabelecimento estabelecimento2 = estabelecimentoRepository.save(Estabelecimento.builder()
                    .codigoAcesso("654321")
                    .nome("O outro estabelecimento")
                    .build());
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

                saborResponseDTO = modelMapper.map(sabor, SaborResponseDTO.class);

                Sabor sabor2 = saborRepository.save(Sabor.builder()
                    .nome("Nutella")
                    .tipo(TipoSaborEnum.DOCE)
                    .valorM(24.50)
                    .valorG(31.5)
                    .estabelecimento(estabelecimento)
                    .build());

                saborResponseDTO2 = modelMapper.map(sabor2, SaborResponseDTO.class);

                Sabor sabor3 = saborRepository.save(Sabor.builder()
                    .nome("Banoffe")
                    .tipo(TipoSaborEnum.DOCE)
                    .valorM(35.50)
                    .valorG(40)
                    .estabelecimento(estabelecimento2)
                    .build());

                saborResponseDTO3 = modelMapper.map(sabor3, SaborResponseDTO.class);

                PizzaPostPutRequestDTO pizzaPedidoPostPutRequestDTO = PizzaPostPutRequestDTO.builder()
                    .tamanho(TamanhoPizzaEnum.GRANDE)
                    .saborUm(saborResponseDTO)
                    .build();
                
                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                    .metodoPagamento(MetodoPagamentoEnum.PIX)
                    .build();

                pedido = pedidoRepository.save(Pedido.builder()
                    .pizzas(List.of(modelMapper.map(pizzaPedidoPostPutRequestDTO, Pizza.class)))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build());
                
                pedidoEntregue = pedidoRepository.save(Pedido.builder()
                    .pizzas(List.of(modelMapper.map(pizzaPedidoPostPutRequestDTO, Pizza.class)))
                    .pagamento(modelMapper.map(pagamentoPatchRequestDTO, Pagamento.class))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .entregador(entregador)
                    .state(new PedidoEntregue())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build());

                pizzaPostPutRequestDTO = PizzaPostPutRequestDTO.builder()
                    .tamanho(TamanhoPizzaEnum.MEDIA)
                    .saborUm(saborResponseDTO)
                    .build();

                pizzaPostPutRequestDTO2 = PizzaPostPutRequestDTO.builder()
                    .tamanho(TamanhoPizzaEnum.GRANDE)
                    .saborUm(saborResponseDTO)
                    .saborDois(saborResponseDTO2)
                    .build();
                
            }

            @AfterEach
            void tearDownPedido() {
                associacaoRepository.deleteAll();
                pizzaRepository.deleteAll();
                pedidoRepository.deleteAll();
                estabelecimentoRepository.deleteAll();
                entregadorRepository.deleteAll();
            }

            @Test
            @DisplayName("Quando criamos um pedido, verificamos o status igual a pedido recebido")
            void quandoCriamosPedidoStatusInicial() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                // Assert
                assertEquals(PedidoStatusEnum.RECEBIDO, resultado.getStatus());
            }

            @Test
            @DisplayName("Quando confirmamos pedido")
            void quandoConfirmamosPedido() throws Exception {
                AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                    .associacaoStatus(AssociacaoStatusEnum.APROVADO)
                    .build();

                String responseJsonString0 = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString0, new TypeReference<>() {
                });

                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                        .metodoPagamento(MetodoPagamentoEnum.PIX)
                        .build();

                responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                        .andExpect(status().isOk()) // Codigo 200
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                //assertEquals(entregador.getId(), estabelecimento.getEntregadores().get(0));
                driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/enviar/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("entregadorId", entregador.getId().toString())
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/receber/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado2 = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                String expectedMsg =    "[O Pedido-" + resultado2.getId() + " realizado pelo " + cliente.getNome() + "-" + cliente.getId() + 
                " no Estabelecimento "+ estabelecimento.getNome() +"-"+ estabelecimento.getId() + 
                ", está em rota e será entregue pelo Entregador " + entregador.getNome() +"-"+ entregador.getId()+
                " em um(a) " + entregador.getVeiculo().getTipo() + " de cor " + entregador.getVeiculo().getCor() + 
                " e placa "+ entregador.getVeiculo().getPlaca() +"]";

                assertAll(
                    () -> assertEquals(PedidoStatusEnum.ENTREGUE, resultado2.getStatus()),
                    () -> assertTrue(outContent.toString().contains(expectedMsg))
                );
            }

            @Test
            @DisplayName("Quando confirmamos a entrega de um pedido que já foi entregue")
            void quandoConfirmamosEntregaPedidoEntregue() throws Exception {

                String responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/receber/" + pedidoEntregue.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso()))
                        .andExpect(status().isBadRequest()) // Codigo 400
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                CustomErrorType resultadoError = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("Pedido ja esta entregue!", resultadoError.getMessage());
            }

            @Test
            @DisplayName("Quando confirmamos um pagamento de pedido, verificamos o status igual a pedido em preparo")
            void quandoConfirmamosPagamentoStatusPedidoEmPreparo() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                        .metodoPagamento(MetodoPagamentoEnum.PIX)
                        .build();

                responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                        .andExpect(status().isOk()) // Codigo 200
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                // Assert
                assertEquals(PedidoStatusEnum.EM_PREPARO, resultado.getStatus());
            }

            @Test
            @DisplayName("Quando tentamos confirmar um pagamento de pedido mais de uma vez")
            void quandoTentamosConfirmarPagamentoMaisDeUmaVez() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                        .metodoPagamento(MetodoPagamentoEnum.PIX)
                        .build();

                driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                        .andExpect(status().isOk()) // Codigo 200
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                        .andExpect(status().isBadRequest()) // Codigo 400
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                CustomErrorType resultadoError = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("Pagamento ja confirmado!", resultadoError.getMessage());
            }

            @Test
            @DisplayName("Quando cancelamos em preparo")
            void quandoCancelamosPedidoEmPreparo() throws Exception {
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                        .metodoPagamento(MetodoPagamentoEnum.PIX)
                        .build();

                responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                        .andExpect(status().isOk()) // Codigo 200
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                // Act
                String responseJsonString2 = driver.perform(delete(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isNoContent()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                assertTrue(responseJsonString2.isBlank());
            }

            @Test
            @DisplayName("Quando cancelamos recebido")
            void quandoCancelamosPedidoRecebido() throws Exception {
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                // Act
                String responseJsonString2 = driver.perform(delete(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isNoContent()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                assertTrue(responseJsonString2.isBlank());
            }

            @Test
            @DisplayName("Quando cancelamos pedido pronto")
            void quandoCancelamosPedidoPronto() throws Exception {
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                        .metodoPagamento(MetodoPagamentoEnum.PIX)
                        .build();

                responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                        .andExpect(status().isOk()) // Codigo 200
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                // Act
                String responseJsonString2 = driver.perform(delete(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isBadRequest()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                CustomErrorType resultadoError = objectMapper.readValue(responseJsonString2, CustomErrorType.class);

                assertEquals("O pedido nao pode ser cancelado!", resultadoError.getMessage());
            }

            @Test
            @DisplayName("Quando cancelamos pedido em rota")
            void quandoCancelamosPedidoEmRota() throws Exception {
                AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                    .associacaoStatus(AssociacaoStatusEnum.APROVADO)
                    .build();

                String responseJsonString0 = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString0, new TypeReference<>() {
                });

                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                        .metodoPagamento(MetodoPagamentoEnum.PIX)
                        .build();

                responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                        .andExpect(status().isOk()) // Codigo 200
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/enviar/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("entregadorId", entregador.getId().toString())
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                // Act
                String responseJsonString2 = driver.perform(delete(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isBadRequest()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                CustomErrorType resultadoError = objectMapper.readValue(responseJsonString2, CustomErrorType.class);

                assertEquals("O pedido nao pode ser cancelado!", resultadoError.getMessage());
            }

            @Test
            @DisplayName("Quando cancelamos pedido entregue")
            void quandoCancelamosPedidoEntregue() throws Exception {
                AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                    .associacaoStatus(AssociacaoStatusEnum.APROVADO)
                    .build();

                String responseJsonString0 = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString0, new TypeReference<>() {
                });

                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                        .metodoPagamento(MetodoPagamentoEnum.PIX)
                        .build();

                responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                        .andExpect(status().isOk()) // Codigo 200
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/enviar/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("entregadorId", entregador.getId().toString())
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/receber/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                // Act
                String responseJsonString2 = driver.perform(delete(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isBadRequest()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                CustomErrorType resultadoError = objectMapper.readValue(responseJsonString2, CustomErrorType.class);

                assertEquals("O pedido nao pode ser cancelado!", resultadoError.getMessage());
            }

            @Test
            @DisplayName("Quando fazemos um novo pedido com dados válidos usando PIX como método de pagamento")
            void quandoRealizamosPedidoValidoNoPix() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                    .enderecoEntrega(enderecoPostPutRequestDTO)
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isCreated()) // Codigo 201
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);
                ClienteDetailResponseDTO clienteResponse = modelMapper.map(cliente, ClienteDetailResponseDTO.class);

                EnderecoPostPutRequestDTO enderecoResponseSemId = modelMapper.map(resultado.getEnderecoEntrega(), EnderecoPostPutRequestDTO.class);

                // Assert
                assertAll(
                    () -> assertNotNull(resultado.getId()),
                    () -> assertEquals(clienteResponse, resultado.getCliente()),
                    () -> assertEquals(enderecoPostPutRequestDTO, enderecoResponseSemId),
                    () -> assertEquals(57.5, resultado.getValorTotal()),
                    () -> assertEquals(null, resultado.getValorFinal())
                );

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                    .metodoPagamento(MetodoPagamentoEnum.PIX)
                    .build();

                // Act
                String confirmarPagamentoResponse = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultadoConfirmacaoPagamento = objectMapper.readValue(confirmarPagamentoResponse, PedidoResponseDTO.class);

                assertAll(
                    () -> assertEquals(resultado.getId(), resultadoConfirmacaoPagamento.getId()),
                    () -> assertEquals(57.5, resultadoConfirmacaoPagamento.getValorTotal()),
                    () -> assertEquals(57.5 * 0.95, resultadoConfirmacaoPagamento.getValorFinal())
                );
            }

            @Test
            @DisplayName("Quando fazemos um novo pedido com dados válidos usando cartão de crédito como método de pagamento")
            void quandoRealizamosPedidoValidoNoCredito() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                    .enderecoEntrega(enderecoPostPutRequestDTO)
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isCreated()) // Codigo 201
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                // Assert
                assertAll(
                    () -> assertEquals(57.5, resultado.getValorTotal()),
                    () -> assertEquals(null, resultado.getValorFinal())
                );

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                    .metodoPagamento(MetodoPagamentoEnum.CREDITO)
                    .build();

                // Act
                String confirmarPagamentoResponse = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultadoConfirmacaoPagamento = objectMapper.readValue(confirmarPagamentoResponse, PedidoResponseDTO.class);

                assertAll(
                    () -> assertEquals(resultado.getId(), resultadoConfirmacaoPagamento.getId()),
                    () -> assertEquals(57.5, resultadoConfirmacaoPagamento.getValorTotal()),
                    () -> assertEquals(resultadoConfirmacaoPagamento.getValorTotal(), resultadoConfirmacaoPagamento.getValorFinal())
                );

            }

            @Test
            @DisplayName("Quando fazemos um novo pedido com dados válidos usando cartão de débito como método de pagamento")
            void quandoRealizamosPedidoValidoNoDebito() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                    .enderecoEntrega(enderecoPostPutRequestDTO)
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isCreated()) // Codigo 201
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                // Assert
                assertAll(
                    () -> assertEquals(57.5, resultado.getValorTotal()),
                    () -> assertEquals(null, resultado.getValorFinal())
                );

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                    .metodoPagamento(MetodoPagamentoEnum.DEBITO)
                    .build();

                // Act
                String confirmarPagamentoResponse = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultadoConfirmacaoPagamento = objectMapper.readValue(confirmarPagamentoResponse, PedidoResponseDTO.class);

                assertAll(
                    () -> assertEquals(resultado.getId(), resultadoConfirmacaoPagamento.getId()),
                    () -> assertEquals(57.5, resultadoConfirmacaoPagamento.getValorTotal()),
                    () -> assertEquals(57.5 * 0.975, resultadoConfirmacaoPagamento.getValorFinal())
                );

            }

            @Test
            @DisplayName("Quando o cliente tenta confirmar pagamento de um pedido de outro cliente")
            void quandoTentamosConfirmarPagamentoDeOutroCliente() throws Exception {
                // Arrange
                Endereco endereco = modelMapper.map(enderecoPostPutRequestDTO, Endereco.class);
                Cliente cliente2 = clienteRepository.save(Cliente.builder()
                    .nome("Cliente Dois da Silva")
                    .endereco(endereco)
                    .codigoAcesso("123456")
                    .build()
                );

                // Act
                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                    .metodoPagamento(MetodoPagamentoEnum.DEBITO)
                    .build();

                // Act
                String confirmarPagamentoResponse = driver.perform(patch(URI_CLIENTES + "/" + cliente2.getId() + "/pedidos/" + pedido.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();



                CustomErrorType resultado = objectMapper.readValue(confirmarPagamentoResponse, CustomErrorType.class);

                // Assert
                assertEquals("Nao foi encontrado registro do pedido consultado para este cliente!", resultado.getMessage());

            }

            @Test
            @DisplayName("Quando fazemos um novo pedido com dados válidos sem passar um endereço de entrega")
            void quandoRealizamosPedidoValidoSemEnderecoEntrega() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isCreated()) // Codigo 201
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);
                ClienteDetailResponseDTO clienteResponse = modelMapper.map(cliente, ClienteDetailResponseDTO.class);

                EnderecoPostPutRequestDTO enderecoResponseSemId = modelMapper.map(resultado.getEnderecoEntrega(), EnderecoPostPutRequestDTO.class);
                EnderecoPostPutRequestDTO enderecoClienteSemId = modelMapper.map(clienteResponse.getEndereco(), EnderecoPostPutRequestDTO.class);

                // Assert
                assertAll(
                    () -> assertNotNull(resultado.getId()),
                    () -> assertEquals(clienteResponse, resultado.getCliente()),
                    () -> assertEquals(57.5, resultado.getValorTotal()),
                    () -> assertEquals(null, resultado.getValorFinal()),
                    () -> assertEquals(enderecoClienteSemId, enderecoResponseSemId)
                );

            }

            @Test
            @DisplayName("Quando fazemos um novo pedido com código de acesso do cliente inválido")
            void quandoRealizamosPedidoComCodigoAcessoInvalido() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                    .enderecoEntrega(enderecoPostPutRequestDTO)
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", "invalido")
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("Codigo de acesso invalido!", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando fazemos um novo pedido para um estabelecimento inexistente")
            void quandoRealizamosPedidoParaUmEstabelecimentoInexistente() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                    .enderecoEntrega(enderecoPostPutRequestDTO)
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("estabelecimentoId", "99999999")
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("O estabelecimento consultado nao existe!", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando fazemos um novo pedido com um sabor de pizza inexistente")
            void quandoRealizamosPedidoComSaborInexistente() throws Exception {
                // Arrange
                pizzaPostPutRequestDTO.setSaborUm(SaborResponseDTO.builder()
                    .id(39L)
                    .nome("Sabor Inexistente")
                    .tipo(TipoSaborEnum.DOCE)
                    .valorG(50)
                    .valorM(10)
                    .disponivel(true)
                    .build());
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                    .enderecoEntrega(enderecoPostPutRequestDTO)
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("O sabor 'Sabor Inexistente' com id 39" +
                    " nao eh oferecido pelo estabelecimento com id " + estabelecimento.getId() + ".", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando fazemos um novo pedido para um estabelecimento com um sabor que só existe em outro estabelecimento")
            void quandoRealizamosPedidoComSaborDeOutroEstabelecimento() throws Exception {
                // Arrange
                pizzaPostPutRequestDTO.setSaborUm(saborResponseDTO3);
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of(pizzaPostPutRequestDTO, pizzaPostPutRequestDTO2))
                    .enderecoEntrega(enderecoPostPutRequestDTO)
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("O sabor '" + saborResponseDTO3.getNome() + "' com id " + saborResponseDTO3.getId() +
                    " nao eh oferecido pelo estabelecimento com id " + estabelecimento.getId() + ".", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando fazemos um novo pedido sem montar nenhuma pizza")
            void quandoRealizamosPedidoSemMontarPizzas() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .enderecoEntrega(enderecoPostPutRequestDTO)
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);
                // Assert
                assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("O pedido deve conter ao menos uma pizza.", resultado.getErrors().get(0))
                );
            }

            @Test
            @DisplayName("Quando fazemos um novo pedido passando uma lista de pizzas vazia")
            void quandoRealizamosPedidoListaPizzasVazia() throws Exception {
                // Arrange
                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of())
                    .enderecoEntrega(enderecoPostPutRequestDTO)
                    .build();

                // Act
                String responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);
                // Assert
                assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("O pedido deve conter ao menos uma pizza.", resultado.getErrors().get(0))
                );
            }

            @Test
            @DisplayName("Quando visualizamos o pedido de um cliente com dados válidos")
            void quandoVisualizamosPedidoValido() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + pedido.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso()))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                
                PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);
                
                // Assert
                assertAll(
                    () -> assertEquals(pedido.getId(), resultado.getId()),
                    () -> assertEquals(cliente.getId(), resultado.getCliente().getId())
                );
            }

            @Test
            @DisplayName("Quando tentamos visualizar um pedido de um cliente com código de acesso inválido")
            void quandoVisualizamosPedidoCodigoAcessoInvalido() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + pedido.getId())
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
            @DisplayName("Quando tentamos visualizar um pedido de um cliente inexistente")
            void quandoVisualizamosPedidoClienteInexistente() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + 999999 + "/pedidos/" + pedido.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", "999999"))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);
                
                // Assert
                assertEquals("O cliente consultado nao existe!", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando tentamos visualizar um pedido cujo id ainda não foi registrado")
            void quandoVisualizamosPedidoInexistente() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso()))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);
                
                // Assert
                assertEquals("Nao foi encontrado registro do pedido consultado para este cliente!", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando tentamos visualizar um pedido de outro cliente")
            void quandoVisualizamosPedidoCriadoPorOutroCliente() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()
                Cliente cliente2 = modelMapper.map(clientePostPutRequestDTO, Cliente.class);
                clienteRepository.save(cliente2);

                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + cliente2.getId() + "/pedidos/" + pedido.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente2.getCodigoAcesso()))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);
                
                // Assert
                assertEquals("Nao foi encontrado registro do pedido consultado para este cliente!", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando visualizamos histórico de pedidos")
            void quandoVisualizamosHistoricoPedidoValido() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()
                Pedido pedidoRecebido = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                            .tamanho(TamanhoPizzaEnum.MEDIA)
                            .saborUm(sabor)
                            .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoRecebido())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoRecebido2 = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                            .tamanho(TamanhoPizzaEnum.MEDIA)
                            .saborUm(sabor)
                            .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoRecebido())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoEntregue = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoEntregue())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoEmPreparo = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoEmPreparo())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoRecebido3 = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                            .tamanho(TamanhoPizzaEnum.MEDIA)
                            .saborUm(sabor)
                            .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoRecebido())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoPronto = pedidoRepository.save(Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoPronto())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build());
                
                Pedido pedidoEmRota = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoEmRota())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoEntregue2 = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoEntregue())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                pedidoRepository.saveAll(List.of(pedidoEntregue2, pedidoRecebido, pedidoEmRota, pedidoRecebido3,
                    pedidoEmPreparo, pedidoPronto, pedidoRecebido2, pedidoEntregue));

                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso()))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                List<PedidoResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});

                // Assert
                assertAll(
                    () -> assertEquals(resultado.size(), 10),
                    () -> assertEquals(resultado.get(0).getStatus(), PedidoStatusEnum.ENTREGUE),
                    () -> assertEquals(resultado.get(1).getStatus(), PedidoStatusEnum.ENTREGUE),
                    () -> assertTrue(resultado.get(0).getDataPedido().isAfter(resultado.get(1).getDataPedido()))
                );
            }

            @Test
            @DisplayName("Quando visualizamos histórico de pedidos com código de acesso do cliente inválido")
            void quandoVisualizamosHistoricoPedidoCodigoAcessoInvalido() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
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
            @DisplayName("Quando visualizamos histórico de pedidos com código de acesso do cliente inexistente")
            void quandoVisualizamosHistoricoPedidoClienteInexistente() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + "99999" + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", "999999"))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("O cliente consultado nao existe!", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando visualizamos histórico de pedidos filtrando os com estado RECEBIDO")
            void quandoVisualizamosHistoricoPedidoValidoFiltrandoRecebido() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()
                Pedido pedidoRecebido = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                            .tamanho(TamanhoPizzaEnum.MEDIA)
                            .saborUm(sabor)
                            .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoRecebido())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoRecebido2 = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                            .tamanho(TamanhoPizzaEnum.MEDIA)
                            .saborUm(sabor)
                            .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoRecebido())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoEntregue = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoEntregue())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoEmPreparo = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoEmPreparo())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoRecebido3 = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                            .tamanho(TamanhoPizzaEnum.MEDIA)
                            .saborUm(sabor)
                            .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoRecebido())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoPronto = pedidoRepository.save(Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoPronto())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build());
                
                Pedido pedidoEmRota = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoEmRota())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                Pedido pedidoEntregue2 = Pedido.builder()
                    .pizzas(List.of(Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.MEDIA)
                        .saborUm(sabor)
                        .build()))
                    .cliente(cliente)
                    .estabelecimento(estabelecimento)
                    .state(new PedidoEntregue())
                    .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                    .build();
                
                pedidoRepository.saveAll(List.of(pedidoEntregue2, pedidoRecebido, pedidoEmRota, pedidoRecebido3,
                    pedidoEmPreparo, pedidoPronto, pedidoRecebido2, pedidoEntregue));

                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso())
                        .param("status", PedidoStatusEnum.RECEBIDO.name()))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                List<PedidoResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});
                System.out.println(resultado);
                
                // Assert
                assertAll(
                    () -> assertEquals(resultado.size(), 4),
                    () -> assertEquals(resultado.get(0).getStatus(), PedidoStatusEnum.RECEBIDO),
                    () -> assertEquals(resultado.get(1).getStatus(), PedidoStatusEnum.RECEBIDO),
                    () -> assertTrue(resultado.get(0).getDataPedido().isAfter(resultado.get(1).getDataPedido()))
                );
            }

        }
        @Nested
        @DisplayName("Conjunto de casos de verificação de interesse")
        class ClienteVerificacaoInteresse {

            @BeforeEach
            void setupInteresse(){
                System.setOut(new PrintStream(outContent));
            }

            @AfterEach
            void tearDownInteresse(){
                System.setOut(originalOut);
            }

            @Test
            @Transactional
            @DisplayName("Quando o cliente se interessa por um sabor")
            void quandoClienteInteressaSabor() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/interesses/" + sabor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso()))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                SaborResponseDTO resultado = objectMapper.readValue(responseJsonString, SaborResponseDTO.class);
                
                // Assert
                assertAll(
                    () -> assertTrue(sabor.getClientesInteressados().contains(cliente)),
                    () -> assertEquals(1, resultado.getClientesInteressados().size())
                );
            }

            @Test
            @DisplayName("Quando o cliente se interessa por um sabor e sabor é apagado")
            void quandoClienteInteressaSaborQuePosteriormenteEapagado() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/interesses/" + sabor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso()))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                String deleteSaborResponseJsonString = driver.perform(delete("/estabelecimento/" + estabelecimento.getId() + "/cardapio/" + sabor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isNoContent()) // Codigo 204
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                // Assert
                assertAll(
                    () -> assertFalse(sabor.getClientesInteressados().contains(cliente)),
                    () -> assertTrue(deleteSaborResponseJsonString.isBlank())
                );
            }

            @Test
            @DisplayName("Quando o cliente se interessa por um sabor inexistente")
            void quandoClienteInteressaSaborInexistente() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/interesses/" + 1001)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso()))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("O sabor consultado nao existe!", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando o cliente inexistente se interessa por um sabor")
            void quandoClienteInexistenteInteressaSabor() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + 1001 + "/interesses/" + sabor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso()))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("O cliente consultado nao existe!", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando o cliente com codigo de acesso invalido se interessa por um sabor")
            void quandoClienteCodigoInvalidoInteressaSabor() throws Exception {
                // Arrange
                // nenhuma necessidade além do setup()

                // Act
                String responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/interesses/" + sabor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", "codigoInvalido"))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("Codigo de acesso invalido!", resultado.getMessage());
            }

            @Test
            @Transactional
            @DisplayName("Quando o cliente se interessa por um sabor disponivel")
            void quandoClienteInteressaSaborDisponivel() throws Exception {
                // Arrange
                sabor.setDisponivel(true);

                // Act
                String responseJsonString = driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/interesses/" + sabor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso()))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                // Assert
                assertEquals("Sabor disponivel!\n", resultado.getMessage());
            }

            @Test
            @DisplayName("Quando o sabor fica disponivel")
            void quandoSaborInteressadoFicaDisponivel() throws Exception {
                // Arrange

                // Act
                driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/interesses/" + sabor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", cliente.getCodigoAcesso()))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

                SaborPutRequestDTO novoSaborPutRequestDTO = SaborPutRequestDTO.builder()
                    .nome("Calabresa")
                    .tipo(TipoSaborEnum.SALGADA)
                    .valorM(25.50)
                    .valorG(32.5)
                    .disponivel(true)
                    .build();

                driver.perform(put("/estabelecimento" + "/" + estabelecimento.getId() + "/cardapio" + "/" + sabor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(novoSaborPutRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andReturn().getResponse().getContentAsString();

                String textoEsperado = "[Notificacao enviada para cliente '" + cliente.getNome() + "' (id: " + cliente.getId() + ")]" 
                    + ": O sabor '" + sabor.getNome() + "'' esta disponivel no estabelecimento '" + sabor.getEstabelecimento().getNome() + "'!";

                // Assert
                assertTrue(outContent.toString().contains(textoEsperado));
            }
        }

        @Nested
        @DisplayName("Conjunto de casos de verificação da listagem dos sabores por meio do cardapio")
        class EstabelecimentoVerificacaoCardapio {

            void adicionaSabores() throws Exception {
                driver.perform(post(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(saborPostRequestDTO)))
                    .andExpect(status().isCreated())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                driver.perform(post(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(outroSaborPostRequestDTO)))
                    .andExpect(status().isCreated())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();
            }

            @Test
            @DisplayName("Quando listamos todos os sabores")
            void quandoListamosTodosSabores() throws Exception {
                adicionaSabores();

                Long saborId = sabor.getId();
                SaborPutRequestDTO novoSaborPutRequestDTO = SaborPutRequestDTO.builder()
                    .nome("Catupiry")
                    .tipo(TipoSaborEnum.SALGADA)
                    .valorM(25)
                    .valorG(35)
                    .disponivel(false)
                    .build();

                // Act
                driver.perform(put(URI_SABORES_ESTABELECIMENTO + "/" + saborId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(novoSaborPutRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                String responseJsonString = driver.perform(get(URI_CLIENTES + "/visualizar-cardapio/" + estabelecimento.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                List<SaborResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});
                assertAll(
                    () -> assertEquals(3, resultado.size()),
                    () -> assertTrue(resultado.get(0).isDisponivel()),
                    () -> assertTrue(resultado.get(1).isDisponivel()),
                    () -> assertFalse(resultado.get(2).isDisponivel()),
                    () -> assertEquals("Catupiry", resultado.get(2).getNome())
                );
            }

            @Test
            @DisplayName("Quando listamos todos os sabores salgados")
            void quandoListamosSaboresSalgados() throws Exception {

                adicionaSabores();

                String responseJsonString = driver.perform(get(URI_CLIENTES + "/visualizar-cardapio/" + estabelecimento.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("tipo", saborPostRequestDTO.getTipo().toString()))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                List<SaborResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});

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
            @DisplayName("Quando listamos todos os sabores doces")
            void quandoListamosSaboresDoces() throws Exception {

                adicionaSabores();

                String responseJsonString = driver.perform(get(URI_CLIENTES + "/visualizar-cardapio/" + estabelecimento.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("tipo", outroSaborPostRequestDTO.getTipo().name()))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                List<SaborResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference <> () {});

                assertAll(
                    () -> assertEquals(1, resultado.size()),
                    () -> assertEquals("Nutella", resultado.get(0).getNome()),
                    () -> assertEquals(TipoSaborEnum.DOCE, resultado.get(0).getTipo()),
                    () -> assertEquals(30.50, resultado.get(0).getValorM()),
                    () -> assertEquals(40.50, resultado.get(0).getValorG()),
                    () -> assertTrue(resultado.get(0).isDisponivel())
                );
            }

            @Test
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
                    .andExpect(status().isCreated()) // Codigo 201
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                driver.perform(post(URI_SABORES_ESTABELECIMENTO)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", estabelecimento.getCodigoAcesso())
                        .content(objectMapper.writeValueAsString(saborPostRequestDTO3)))
                    .andExpect(status().isCreated()) // Codigo 201
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();



                // Act
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/visualizar-cardapio/" + estabelecimento.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saborPostRequestDTO)))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                List<SaborResponseDTO> resultado = objectMapper.readValue(responseJsonString, new TypeReference <> () {});

                // Assert
                assertEquals(3, resultado.size());
            }

            @Test
            @DisplayName("Quando listamos sabores de estabelecimento inexistente")
            void quandoBuscamosPorTodosSaboresSalvosEstabelecimentoInexistente() throws Exception {
                String responseJsonString = driver.perform(get(URI_CLIENTES + "/visualizar-cardapio/" + 999)
                        .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

                CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                assertEquals("O estabelecimento consultado nao existe!", resultado.getMessage(),
                    "As mensagens de exceção deveriam ser iguais!");
            }
        }
    }
}