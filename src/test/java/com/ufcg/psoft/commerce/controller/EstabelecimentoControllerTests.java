package com.ufcg.psoft.commerce.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Set;

import com.ufcg.psoft.commerce.dto.endereco.EnderecoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pagamento.PagamentoPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.pedido.PedidoResponseDTO;
import com.ufcg.psoft.commerce.dto.pizza.PizzaPostPutRequestDTO;
import com.ufcg.psoft.commerce.model.enums.*;
import com.ufcg.psoft.commerce.model.state.PedidoEmPreparo;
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
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoDetailResponseDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.exception.CustomErrorType;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Endereco;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.Pagamento;
import com.ufcg.psoft.commerce.model.Pedido;
import com.ufcg.psoft.commerce.model.Pizza;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.Veiculo;

import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes do controlador de Estabelecimentos")
public class EstabelecimentoControllerTests {

    final String URI_ESTABELECIMENTOS = "/estabelecimento";

    final String URI_CLIENTES = "/cliente";

    final String URI_ENTREGADOR = "/entregador";

    String URI_SABORES_ESTABELECIMENTO;

    String URI_PEDIDOS_ESTABELECIMENTO;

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

    SaborPostRequestDTO saborPostRequestDTO;

    SaborPutRequestDTO saborPutRequestDTO;

    SaborPostRequestDTO outroSaborPostRequestDTO;

    SaborPutRequestDTO outroSaborPutRequestDTO;

    @Autowired
    ClienteRepository clienteRepository;

    @Autowired
    PizzaRepository pizzaRepository;

    @Autowired
    PedidoRepository pedidoRepository;

    Cliente cliente;

    PizzaPostPutRequestDTO pizzaPostPutRequestDTO;

    EnderecoPostPutRequestDTO enderecoPostPutRequestDTO;

    Pedido pedidoEmPreparo;


    @BeforeEach
    void setup() {
        // Object Mapper suporte para LocalDateTime
        objectMapper.registerModule(new JavaTimeModule());

        estabelecimento = estabelecimentoRepository.save(Estabelecimento.builder()
                .codigoAcesso("123456")
                .nome("O melhor estabelecimento")
                .build());
        
        saborPostRequestDTO = SaborPostRequestDTO.builder()
                .nome("Calabresa")
                .tipo(TipoSaborEnum.SALGADA)
                .valorM(25.50)
                .valorG(32.5)
                .build();

        sabor = saborRepository.save(modelMapper.map(saborPostRequestDTO, Sabor.class));
        
        estabelecimento.addSabor(sabor);
        estabelecimentoRepository.save(estabelecimento);
        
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
                .codigoAcesso("123456")
                .build()
        );

        pizzaPostPutRequestDTO = PizzaPostPutRequestDTO.builder()
                .tamanho(TamanhoPizzaEnum.MEDIA)
                .saborUm(modelMapper.map(sabor, SaborResponseDTO.class))
                .build();

        enderecoPostPutRequestDTO = EnderecoPostPutRequestDTO.builder()
                .rua("Rua dos Testes")
                .numero("123")
                .complemento("Apt 1")
                .bairro("Centro")
                .cep("12345-678")
                .build();

        pedidoEmPreparo = pedidoRepository.save(Pedido.builder()
                .pizzas(List.of(Pizza.builder()
                .tamanho(TamanhoPizzaEnum.MEDIA)
                .saborUm(sabor)
                .build()))
                .pagamento(Pagamento.builder()
                        .metodoPagamento(MetodoPagamentoEnum.PIX)
                        .build())
                .cliente(cliente)
                .estabelecimento(estabelecimento)
                .state(new PedidoEmPreparo())
                .enderecoEntrega(modelMapper.map(enderecoPostPutRequestDTO, Endereco.class))
                .build());
        
        saborPostRequestDTO = modelMapper.map(sabor, SaborPostRequestDTO.class);
        saborPutRequestDTO = modelMapper.map(sabor, SaborPutRequestDTO.class);
        estabelecimentoPostPutRequestDTO = modelMapper.map(estabelecimento, EstabelecimentoPostPutRequestDTO.class);
        URI_SABORES_ESTABELECIMENTO = URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/cardapio";
        URI_PEDIDOS_ESTABELECIMENTO = URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos";
    }

    @AfterEach
    void tearDown() {
        associacaoRepository.deleteAll();
        pizzaRepository.deleteAll();
        saborRepository.deleteAll();
        pedidoRepository.deleteAll();
        estabelecimentoRepository.deleteAll();
        entregadorRepository.deleteAll();
        clienteRepository.deleteAll();
    }

    @Nested
    @DisplayName("Conjunto de casos de verificação dos fluxos básicos API Rest")
    class EstabelecimentoVerificacaoFluxosBasicosApiRest {

        @Test
        @DisplayName("Quando buscamos por todos os estabelecimentos salvos")
        void quandoBuscamosPorTodosEstabelecimentoSalvos() throws Exception {
            // Arrange
            // Vamos ter 3 estabelecimentos no bancos
            Estabelecimento estabelecimento2 = Estabelecimento.builder()
                    .codigoAcesso("542136")
                    .nome("Pizzaria do chefe")
                    .build();
            Estabelecimento estabelecimento3 = Estabelecimento.builder()
                    .codigoAcesso("264892")
                    .nome("Pizzaria sísmica")
                    .build();

            estabelecimentoRepository.saveAll(List.of(estabelecimento2, estabelecimento3));

            // Act
            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS)
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            List<EstabelecimentoDetailResponseDTO> resultado = objectMapper.readValue(responseJsonString,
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
            SaborResponseDTO saborResponseDTO = modelMapper.map(sabor, SaborResponseDTO.class);

            // Act
            String responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId())
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk()) // Codigo 200
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            EstabelecimentoDetailResponseDTO resultado = objectMapper.readValue(responseJsonString, EstabelecimentoDetailResponseDTO.class);

            Set<SaborResponseDTO> sabores = Set.of(saborResponseDTO);

            Set<EntregadorResponseDTO> entregadores = objectMapper.readValue(objectMapper.writeValueAsString(estabelecimento.getEntregadores()),
            new TypeReference<>() {});

            // Assert
            assertAll(
                () -> assertEquals(estabelecimento.getId().longValue(), resultado.getId().longValue(),
                            "Os IDs deveriam ser iguais!"),
                () -> assertEquals(estabelecimento.getNome(), resultado.getNome()),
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
                    () -> assertNotNull(resultado.getId()),
                    () -> assertNotEquals(sabor.getId(), resultado.getId()),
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
        @Transactional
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

        @Test
        @DisplayName("Quando excluímos um sabor de outro estabelecimento")
        void quandoExcluimosSaborDeOutroEstabelecimento() throws Exception {
            // Arrange
            Estabelecimento estabelecimento2 = modelMapper.map(estabelecimentoPostPutRequestDTO, Estabelecimento.class);
            Sabor saborEstabelecimento2 = modelMapper.map(saborPostRequestDTO, Sabor.class);
            
            estabelecimento2.addSabor(saborEstabelecimento2);
            estabelecimentoRepository.save(estabelecimento2);

            // Act
            String responseJsonString = driver.perform(delete(URI_SABORES_ESTABELECIMENTO + "/" + saborEstabelecimento2.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isBadRequest()) // Codigo 400
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O sabor consultado nao esta registrado nesse estabelecimento!", resultado.getMessage());
        }
    }
    @Nested
    @DisplayName("Verificações de associações")
    class AssociacaoVerificacao{

        @Test
        @DisplayName("Aceitar Associação de Entregador")
        void aceitarEntregador() throws Exception {
            // Arrange
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                .associacaoStatus(AssociacaoStatusEnum.APROVADO)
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
                () -> assertEquals(AssociacaoStatusEnum.APROVADO, resultado.getAssociacaoStatus()),
                () -> assertEquals(resultado.getAssociacaoStatus(), associacaoRepository.findById(associacao.getId()).get().getAssociacaoStatus()),
                () -> assertEquals(EntregadorStatusEnum.DESCANSO, resultado.getEntregadorStatus())
            );
        }

        @Test
        @DisplayName("Quando tentamos dar um veredito para a associação utilizando EM_ANALISE, no lugar de APROVADO ou REPROVADO")
        void decidirAssociacaoInvalida() throws Exception {
            // Arrange
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                .associacaoStatus(AssociacaoStatusEnum.EM_ANALISE)
                .build();

            // Act
            String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();
            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Associacao com decisao invalida", resultado.getMessage());
        }

        @Test
        @DisplayName("Recusar Associação de Entregador")
        void recusarEntregador() throws Exception {
            // Arrange
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                .associacaoStatus(AssociacaoStatusEnum.REPROVADO)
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
                () -> assertEquals(AssociacaoStatusEnum.REPROVADO, resultado.getAssociacaoStatus()),
                () -> assertEquals(resultado.getAssociacaoStatus(), associacaoRepository.findById(associacao.getId()).get().getAssociacaoStatus())
            );
        }

        @Test
        @DisplayName("Recusar Associação de Id Nulo")
        void recusarAssociacaoNulo() throws Exception {
            // Arrange
            AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                .associacaoStatus(AssociacaoStatusEnum.REPROVADO)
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
                .associacaoStatus(AssociacaoStatusEnum.REPROVADO)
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
                .associacaoStatus(AssociacaoStatusEnum.REPROVADO)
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


    @Nested
    @DisplayName("Verificações de pedidos")
    class PedidoVerificacao {

        private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        private final PrintStream originalOut = System.out;

        @BeforeEach
        void setupPedido(){
            System.setOut(new PrintStream(outContent));
        }

        @AfterEach
        void tearDownPedido(){
            System.setOut(originalOut);
        }


        @Test
        @DisplayName("Quando finalizamos a preparação do pedido de um cliente com dados válidos")
        void quandoFinalizamosPreparoPedidoValido() throws Exception {
            // Arrange
            Long pedidoEmPreparoId = pedidoEmPreparo.getId();

            String responseJsonString = driver.perform(patch(URI_PEDIDOS_ESTABELECIMENTO + "/" + pedidoEmPreparoId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            PedidoResponseDTO resultado = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

            assertAll(
                () -> assertEquals(pedidoEmPreparo.getId(), resultado.getId()),
                () -> assertEquals(PedidoStatusEnum.PRONTO, resultado.getStatus())
            );
        }

        @Test
        @DisplayName("Deixar pedido pronto quando ele não está em preparo")
        void DeixarPedidoProntoNaoEstaEmPreparo() throws Exception {
            PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                    .pizzas(List.of(pizzaPostPutRequestDTO))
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


            responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/" + resultado.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultadoError = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertEquals("O pedido nao esta sendo preparado!", resultadoError.getMessage());
        }

        @Test
        @DisplayName("Enviar pedido para entrega")
        void EnviarPedidoParaEntrega() throws Exception {
                AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                    .associacaoStatus(AssociacaoStatusEnum.APROVADO)
                    .build();

                String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString, new TypeReference<>() {
                });

                EntregadorPatchRequestDTO entregadorPatchRequestDTOAtivo = EntregadorPatchRequestDTO.builder().entregadorStatus(EntregadorStatusEnum.ATIVO).build();

                responseJsonString = driver.perform(patch(URI_ENTREGADOR + "/" + entregador.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", entregador.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(entregadorPatchRequestDTOAtivo)))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();
    
                responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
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
    
                responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/" + resultado.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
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
                        () -> assertEquals(PedidoStatusEnum.EM_ROTA, resultado2.getStatus()),
                        () -> assertTrue(outContent.toString().contains(expectedMsg))
                );
        }

        @Test
        @DisplayName("Enviar pedido para entrega com ID de pedido inexistente")
        void EnviarPedidoParaEntregaComPedidoInexistente() throws Exception {
                AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                        .associacaoStatus(AssociacaoStatusEnum.APROVADO)
                        .build();

                String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString, new TypeReference<>() {
                });

                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();

                responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(pedidoPostPutRequestDTO)))
                        .andExpect(status().isCreated()) // Codigo 201
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado2 = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                PagamentoPatchRequestDTO pagamentoPatchRequestDTO = PagamentoPatchRequestDTO.builder()
                        .metodoPagamento(MetodoPagamentoEnum.PIX)
                        .build();

                driver.perform(patch(URI_CLIENTES + "/" + cliente.getId() + "/pedidos/" + resultado2.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", cliente.getCodigoAcesso())
                                .content(objectMapper.writeValueAsString(pagamentoPatchRequestDTO)))
                        .andExpect(status().isOk()) // Codigo 200
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/10")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isBadRequest())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                        
                CustomErrorType resultadoError = objectMapper.readValue(responseJsonString, CustomErrorType.class);

                assertEquals("O pedido consultado nao existe!", resultadoError.getMessage());
        }

        @Test
        @DisplayName("Enviar pedido para entrega com ID e usar o entregador que esta disponivel a mais tempo")
        void EnviarPedidoParaEntregaComEntregadorMaisAntigo() throws Exception {
                AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                        .associacaoStatus(AssociacaoStatusEnum.APROVADO)
                        .build();

                String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString, new TypeReference<>() {
                });

                Entregador entregador2 = entregadorRepository.save(Entregador.builder()
                .nome("Outro Entregador")
                .veiculo(
                        Veiculo.builder()
                        .placa("WTMO62")
                        .tipo(TipoVeiculoEnum.MOTO)
                        .cor("azul")
                        .build()
                )
                .codigoAcesso("000001")
                .build());

                Associacao associacao2 = associacaoRepository.save(
                        Associacao.builder()
                        .entregador(entregador2)
                        .estabelecimento(estabelecimento)
                        .build()
                );

                responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao2.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString, new TypeReference<>() {
                });

                EntregadorPatchRequestDTO entregadorPatchRequestDTOAtivo = EntregadorPatchRequestDTO.builder().entregadorStatus(EntregadorStatusEnum.ATIVO).build();

                responseJsonString = driver.perform(patch(URI_ENTREGADOR + "/" + entregador2.getId())
                               .contentType(MediaType.APPLICATION_JSON)
                               .param("codigoAcesso", entregador2.getCodigoAcesso())
                               .param("estabelecimentoId", estabelecimento.getId().toString())
                               .content(objectMapper.writeValueAsString(entregadorPatchRequestDTOAtivo)))
                       .andExpect(status().isOk())
                       .andDo(print())
                       .andReturn().getResponse().getContentAsString();

                responseJsonString = driver.perform(patch(URI_ENTREGADOR + "/" + entregador.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", entregador.getCodigoAcesso())
                                .param("estabelecimentoId", estabelecimento.getId().toString())
                                .content(objectMapper.writeValueAsString(entregadorPatchRequestDTOAtivo)))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

        
                responseJsonString = driver.perform(get(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes")
                                .contentType(MediaType.APPLICATION_JSON)
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString, new TypeReference<>() {
                });



                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();
    
                responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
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
    
                 responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/" + resultado.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado2 = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                String expectedMsg =    "[O Pedido-" + resultado2.getId() + " realizado pelo " + cliente.getNome() + "-" + cliente.getId() + 
                                        " no Estabelecimento "+ estabelecimento.getNome() +"-"+ estabelecimento.getId() + 
                                        ", está em rota e será entregue pelo Entregador " + entregador2.getNome() +"-"+ entregador2.getId()+
                                        " em um(a) " + entregador2.getVeiculo().getTipo() + " de cor " + entregador2.getVeiculo().getCor() + 
                                        " e placa "+ entregador2.getVeiculo().getPlaca() +"]";                                        


                EntregadorResponseDTO entregadorResponseDTO = modelMapper.map(entregador2, EntregadorResponseDTO.class);
                assertAll(
                        () -> assertEquals(PedidoStatusEnum.EM_ROTA, resultado2.getStatus()),
                        () -> assertTrue(outContent.toString().contains(expectedMsg)),
                        () -> assertEquals(resultado2.getEntregador(), entregadorResponseDTO)
                );
        }

        @Test
        @DisplayName("Enviar pedido para entrega quando um entregador fica ativo")
        void EnviarPedidoParaEntregaEntregadorAtivo() throws Exception {
                AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                    .associacaoStatus(AssociacaoStatusEnum.APROVADO)
                    .build();

                String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString, new TypeReference<>() {
                });

                EntregadorPatchRequestDTO entregadorPatchRequestDTOAtivo = EntregadorPatchRequestDTO.builder().entregadorStatus(EntregadorStatusEnum.ATIVO).build();


                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();
    
                responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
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
    
                responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/" + resultado.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado2 = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                String expectedMsg =    "[O Pedido-" + resultado2.getId() + " realizado pelo " + cliente.getNome() + "-" + cliente.getId() + 
                                        " no Estabelecimento "+ estabelecimento.getNome() +"-"+ estabelecimento.getId() + 
                                        ", está em rota e será entregue pelo Entregador " + entregador.getNome() +"-"+ entregador.getId()+
                                        " em um(a) " + entregador.getVeiculo().getTipo() + " de cor " + entregador.getVeiculo().getCor() + 
                                        " e placa "+ entregador.getVeiculo().getPlaca() +"]";                                        

                responseJsonString = driver.perform(patch(URI_ENTREGADOR + "/" + entregador.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("codigoAcesso", entregador.getCodigoAcesso())
                        .param("estabelecimentoId", estabelecimento.getId().toString())
                        .content(objectMapper.writeValueAsString(entregadorPatchRequestDTOAtivo)))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

                AssociacaoResponseDTO comp = objectMapper.readValue(responseJsonString, AssociacaoResponseDTO.class);

                assertAll(
                        () -> assertEquals(comp.getEntregadorStatus(), EntregadorStatusEnum.DESCANSO),
                        () -> assertTrue(outContent.toString().contains(expectedMsg))
                );
        }

        @Test
        @DisplayName("Enviando pedido para Cliente sem Entregador Disponível")
        void EnviandoPedidoParaClienteSemEntregadorDisponivel() throws Exception {
                AssociacaoPatchRequestDTO associacaoPatchRequestDTO = AssociacaoPatchRequestDTO.builder()
                    .associacaoStatus(AssociacaoStatusEnum.APROVADO)
                    .build();

                String responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/associacoes/" + associacao.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(associacaoPatchRequestDTO))
                                .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();
                objectMapper.readValue(responseJsonString, new TypeReference<>() {
                });

                PedidoPostPutRequestDTO pedidoPostPutRequestDTO = PedidoPostPutRequestDTO.builder()
                        .pizzas(List.of(pizzaPostPutRequestDTO))
                        .enderecoEntrega(enderecoPostPutRequestDTO)
                        .build();
    
                responseJsonString = driver.perform(post(URI_CLIENTES + "/" + cliente.getId() + "/pedidos")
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
    
                responseJsonString = driver.perform(patch(URI_ESTABELECIMENTOS + "/" + estabelecimento.getId() + "/pedidos/" + resultado.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigoAcesso", estabelecimento.getCodigoAcesso()))
                        .andExpect(status().isOk())
                        .andDo(print())
                        .andReturn().getResponse().getContentAsString();

                PedidoResponseDTO resultado2 = objectMapper.readValue(responseJsonString, PedidoResponseDTO.class);

                String expectedMsg =    "[O Pedido-" + resultado2.getId() + " realizado pelo " + cliente.getNome() + "-" + cliente.getId() + 
                " no Estabelecimento "+ estabelecimento.getNome() +"-"+ estabelecimento.getId() + 
                ", não pode ser Entregue pois não há Entregadores disponíveis nesse Estabelecimento]";                                       

                assertAll(
                        () -> assertTrue(outContent.toString().contains(expectedMsg))
                );
        }
    }
}
