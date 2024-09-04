package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.dto.cliente.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.cliente.ClienteResponseDTO;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import com.ufcg.psoft.commerce.repository.PedidoRepository;
import com.ufcg.psoft.commerce.repository.SaborRepository;

import jakarta.transaction.Transactional;

import com.ufcg.psoft.commerce.model.Endereco;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pagamento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.Pizza;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.MetodoPagamentoEnum;
import com.ufcg.psoft.commerce.model.enums.TamanhoPizzaEnum;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.dto.endereco.EnderecoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoResponseDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.dto.pizza.PizzaPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.CustomErrorType;
import org.junit.jupiter.api.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes do controlador de Clientes")
public class ClienteControllerTests {

    final String URI_CLIENTES = "/cliente";

    @Autowired
    MockMvc driver;

    @Autowired
    ClienteRepository clienteRepository;

    ModelMapper modelMapper = new ModelMapper();

    ObjectMapper objectMapper = new ObjectMapper();

    Cliente cliente;

    ClientePostPutRequestDTO clientePostPutRequestDTO;

    EnderecoPostPutRequestDTO enderecoPostPutRequestDTO;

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

        Endereco endereco = modelMapper.map(enderecoPostPutRequestDTO, Endereco.class);

        cliente = clienteRepository.save(Cliente.builder()
                .nome("Cliente Um da Silva")
                .endereco(endereco)
                .codigoAcesso("123456")
                .build()
        );

        
        clientePostPutRequestDTO = modelMapper.map(cliente, ClientePostPutRequestDTO.class);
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

            ClienteResponseDTO resultado = objectMapper.readValue(responseJsonString, ClienteResponseDTO.ClienteResponseDTOBuilder.class).build();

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

            List<Cliente> resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {
            });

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

            ClienteResponseDTO resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});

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

            Cliente resultado = objectMapper.readValue(responseJsonString, Cliente.ClienteBuilder.class).build();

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

            Cliente resultado = objectMapper.readValue(responseJsonString, Cliente.ClienteBuilder.class).build();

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
    @DisplayName("Conjunto de casos de verificação dos pedidos feitos por um cliente")
    class ClienteVerificacaoPedidos {

        Estabelecimento estabelecimento;

        EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO;

        SaborResponseDTO saborResponseDTO;

        SaborResponseDTO saborResponseDTO2;

        SaborResponseDTO saborResponseDTO3;

        Pedido pedido;

        List<Pizza> pizzasPedido;

        @Autowired
        EstabelecimentoRepository estabelecimentoRepository;

        @Autowired
        SaborRepository saborRepository;

        @Autowired
        PedidoRepository pedidoRepository;

        PizzaPostPutRequestDTO pizzaPostPutRequestDTO;

        PizzaPostPutRequestDTO pizzaPostPutRequestDTO2;

        @BeforeEach
        void setupPedido() {
                estabelecimento = estabelecimentoRepository.save(Estabelecimento.builder()
                                .codigoAcesso("123456")
                                .nome("O melhor estabelecimento")
                                .build());

                Estabelecimento estabelecimento2 = estabelecimentoRepository.save(Estabelecimento.builder()
                                .codigoAcesso("654321")
                                .nome("O outro estabelecimento")
                                .build());
                
                estabelecimentoPostPutRequestDTO = modelMapper.map(estabelecimento, EstabelecimentoPostPutRequestDTO.class);
                

                Sabor sabor = saborRepository.save(Sabor.builder()
                                .nome("Calabresa")
                                .tipo(TipoSaborEnum.SALGADA)
                                .valorM(25.50)
                                .valorG(32.5)
                                .estabelecimento(estabelecimento)
                                .build());
                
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

                Pizza pizza = Pizza.builder()
                        .tamanho(TamanhoPizzaEnum.GRANDE)
                        .saborUm(sabor)
                        .build();

                pedido = pedidoRepository.save(Pedido.builder()
                        .pizzas(List.of(pizza))
                        .cliente(cliente)
                        .estabelecimento(estabelecimento)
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
                pedidoRepository.deleteAll();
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
            ClienteResponseDTO clienteResponse = modelMapper.map(cliente, ClienteResponseDTO.class);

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
                    () -> assertTrue(resultadoConfirmacaoPagamento.getPagamento().isRealizado()),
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
                    () -> assertTrue(resultadoConfirmacaoPagamento.getPagamento().isRealizado()),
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
                    () -> assertTrue(resultadoConfirmacaoPagamento.getPagamento().isRealizado()),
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
            ClienteResponseDTO clienteResponse = modelMapper.map(cliente, ClienteResponseDTO.class);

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
            assertEquals("O sabor 'Sabor Inexistente' com id 39"
                        + " nao eh oferecido pelo estabelecimento com id " + estabelecimento.getId() + ".", resultado.getMessage());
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
            assertEquals("O sabor '" + saborResponseDTO3.getNome() + "' com id " + saborResponseDTO3.getId()
                                + " nao eh oferecido pelo estabelecimento com id " + estabelecimento.getId() + ".", resultado.getMessage());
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
    }
}
