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

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.associacao.AssociacaoResponseDTO;
import com.ufcg.psoft.commerce.model.Associacao;
import com.ufcg.psoft.commerce.model.Estabelecimento;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.repository.AssociacaoRepository;
import com.ufcg.psoft.commerce.repository.EstabelecimentoRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorResponseDTO;
import com.ufcg.psoft.commerce.dto.veiculo.VeiculoPostPutRequestDTO;
import com.ufcg.psoft.commerce.exception.CustomErrorType;
import com.ufcg.psoft.commerce.model.Entregador;
import com.ufcg.psoft.commerce.model.Veiculo;
import com.ufcg.psoft.commerce.model.enums.TipoVeiculoEnum;
import com.ufcg.psoft.commerce.repository.EntregadorRepository;
import com.ufcg.psoft.commerce.repository.VeiculoRepository;
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes do controlador de Entregador")
public class EntregadorControllerTests {
    final String URL_ENTREGADOR = "/entregador";

    @Autowired
    MockMvc driver;

    @Autowired
    EntregadorRepository entregadorRepository;
    
    ObjectMapper objectMapper = new ObjectMapper();

    Entregador entregador;
    Estabelecimento estabelecimento;

    EntregadorPostPutRequestDTO entregadorPostPutRequestDTO;
    AssociacaoPostRequestDTO associacaoPostRequestDTO;

    @Autowired
    VeiculoRepository veiculoRepository;

    Veiculo veiculo;
    @Autowired
    private EstabelecimentoRepository estabelecimentoRepository;
    @Autowired
    private AssociacaoRepository associacaoRepository;

    @BeforeEach
    void setup() {
        objectMapper.registerModule(new JavaTimeModule());
        veiculo = veiculoRepository.save(Veiculo.builder()
            .placa("WTMO3435")
            .tipo(TipoVeiculoEnum.MOTO)
            .cor("vermelho")
            .build()
        );
        entregador = entregadorRepository.save(Entregador.builder()
            .nome("Jose Entregas")
            .veiculo(
                Veiculo.builder()
                .placa("WTMO65")
                .tipo(TipoVeiculoEnum.CARRO)
                .cor("vermelho")
                .build()
            )
            .codigo("000000")
            .build()
        );
        entregadorPostPutRequestDTO = EntregadorPostPutRequestDTO.builder()
            .nome(entregador.getNome())
            .veiculo(
                VeiculoPostPutRequestDTO.builder()
                .placa(entregador.getVeiculo().getPlaca())
                .tipo(entregador.getVeiculo().getTipo())
                .cor(entregador.getVeiculo().getCor())
                .build()
            )
            .codigoAcesso(entregador.getCodigo())
            .build();
        estabelecimento = estabelecimentoRepository.save(Estabelecimento.builder()
                .entregadores(new HashSet<>())
                .sabores(new HashSet<>())
                .codigoAcesso("000000")
                .build());
        associacaoPostRequestDTO = AssociacaoPostRequestDTO.builder()
                .entregadorId(entregador.getId())
                .estabelecimentoId(estabelecimento.getId())
                .codigoAcesso("000000")
                .build();
    }

    @AfterEach
    void tearDown() {
        associacaoRepository.deleteAll();
        entregadorRepository.deleteAll();
        veiculoRepository.deleteAll();
        estabelecimentoRepository.deleteAll();
    }

    @Nested
    @DisplayName("Verificações de nome do entregador")
    class EntregadorVerificacaoNome {

        @Test
        @DisplayName("Alteração de nome do entregador com dados válidos")
        void alteracaoNomeDoEntregadorValido() throws Exception {
            entregadorPostPutRequestDTO.setNome("Jose Entregas Rapidas");
            
            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            Entregador resultado = objectMapper.readValue(responseJsonString, Entregador.EntregadorBuilder.class).build();

            assertEquals("Jose Entregas Rapidas", resultado.getNome());
        }

        @Test
        @DisplayName("Alteração de nome do entregador com valor vulo")
        void alteracaoNomeDoEntregadorNulo() throws Exception {
            entregadorPostPutRequestDTO.setNome(null);

            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();
            
            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertEquals("Nome obrigatorio", resultado.getErrors().get(0))
            );       
        }

        @Test
        @DisplayName("Alteração de nome do entregador com string vazia")
        void alteracaoNomeDoEntregadorVazio() throws Exception {
            entregadorPostPutRequestDTO.setNome("");

            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertEquals("Nome obrigatorio", resultado.getErrors().get(0))
            );
        }
    }

    @Nested
    @DisplayName("Verificações de código de acesso do entregador")
    class EntregadorVerificacaoCodigoDeAcesso {

        @Test
        @DisplayName("Alteração de código de acesso do entregador com valor nulo")
        void alteracaoEntregadorCodigoDeAcessoNulo() throws Exception {
            entregadorPostPutRequestDTO.setCodigoAcesso(null);

            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertEquals("Codigo de acesso obrigatorio", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Alteracao de código de acesso do entregador com mais de 6 digitos")
        void alteracaoEntregadorCodigoDeAcessoMais6() throws Exception {
            entregadorPostPutRequestDTO.setCodigoAcesso("1234567");

            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Alteracao de código de acesso do entregador com menos de 6 digitos")
        void alteracaoEntregadorCodigoDeAcessoMenos6() throws Exception {
            entregadorPostPutRequestDTO.setCodigoAcesso("12345");

            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Alteracao de código de acesso do entregador com caracteres especiais")
        void alteracaoEntregadorCodigoDeAcessoCaracteresEspeciais() throws Exception {
            entregadorPostPutRequestDTO.setCodigoAcesso("#$%*(@");

            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Alteracao de código de acesso do entregador com caracteres alfabéticos")
        void alteracaoEntregadorCodigoDeAcessoCaracteresAlfa() throws Exception {
            entregadorPostPutRequestDTO.setCodigoAcesso("abcdef");

            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertAll(
                    () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                    () -> assertEquals("Codigo de acesso deve ter exatamente 6 digitos numericos", resultado.getErrors().get(0))
            );
        }
    }

    @Nested
    @DisplayName("Verificacao de alteracao do veiculo")
    class VeiculoVerificacaoVeiculo {
        @Test
        @DisplayName("Alteração de veiculo do entregador com dados válidos")
        void alteracaoVeiculoEntregadorValido() throws Exception {
            entregadorPostPutRequestDTO.setVeiculo(
                VeiculoPostPutRequestDTO.builder()
                .placa("OUTRA90")
                .tipo(TipoVeiculoEnum.CARRO)
                .cor("rosa")
                .build()
            );
            
            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            Entregador resultado = objectMapper.readValue(responseJsonString, Entregador.EntregadorBuilder.class).build();

            assertAll(
                () -> assertEquals("OUTRA90", resultado.getVeiculo().getPlaca()),
                () -> assertEquals(TipoVeiculoEnum.CARRO, resultado.getVeiculo().getTipo()),
                () -> assertEquals("rosa", resultado.getVeiculo().getCor())
            );
        }

        @Test
        @DisplayName("Alteracao de veiculo do entregador com valor nulo")
        void alteracaoVeiculoEntregadorNulo() throws Exception {
            entregadorPostPutRequestDTO.setVeiculo(null);
            
            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertEquals("Veiculo obrigatorio", resultado.getErrors().get(0))
            );
        }

        @Test
        @DisplayName("Alteracao de veiculo do entregador com valores vazio")
        void alteracaoVeiculoEntregadorVazio() throws Exception {
            entregadorPostPutRequestDTO.setVeiculo(
                VeiculoPostPutRequestDTO.builder()
                .placa("")
                .tipo(null)
                .cor("")
                .build()
            );
            
            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);
            List<String> rs = Arrays.asList(
                resultado.getErrors().get(0),
                resultado.getErrors().get(1),
                resultado.getErrors().get(2));

            assertAll(
                () -> assertEquals("Erros de validacao encontrados", resultado.getMessage()),
                () -> assertTrue(rs.contains("Placa obrigatoria")),
                () -> assertTrue(rs.contains("Tipo precisa ser MOTO ou CARRO")),
                () -> assertTrue(rs.contains("Cor obrigatoria"))
            );
        }
    }

    @Nested
    @DisplayName("Verficação de bluxo básico de API Rest")
    class EntregadorVerificacaoFluxo {

        @Test
        @DisplayName("Buscar por todos entregadores")
        void buscandoPorTodosEntregadores() throws Exception{
            Entregador e1 = Entregador.builder()
                .nome("Usain Bolt")
                .veiculo(Veiculo.builder()
                    .placa("FAST01")
                    .tipo(TipoVeiculoEnum.MOTO)
                    .cor("Vermelho")
                    .build()
                )
                .codigo("123456")
                .build();
            Entregador e2 = Entregador.builder()
                .nome("Tião das Entregas")
                .veiculo(Veiculo.builder()
                    .placa("XAB02")
                    .tipo(TipoVeiculoEnum.CARRO)
                    .cor("Azul")
                    .build()
                )
                .codigo("654321")            
                .build();
            entregadorRepository.saveAll(Arrays.asList(e1, e2));
            
            String responseJsonString = driver.perform(get(URL_ENTREGADOR)
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();
            
            List<Entregador> resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});

            assertEquals(3, resultado.size());
        }

        @Test
        @DisplayName("Buscar por um entregador salvo pelo id")
        void buscandoPorEntregadorComID() throws Exception {
            String responseJsonString = driver.perform(get(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            EntregadorResponseDTO resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});

            assertAll(
                    () -> assertEquals(entregador.getId().longValue(), resultado.getId().longValue()),
                    () -> assertEquals(entregador.getNome(), resultado.getNome())
            );       
        }

        @Test
        @DisplayName("Buscar por entregador inexistente")
        void buscandoPorEntregadoInexistente() throws Exception {
            String responseJsonString = driver.perform(get(URL_ENTREGADOR + "/" + 100)
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertEquals("O entregador consultado nao existe!", resultado.getMessage());
        }

        @Test
        @DisplayName("Alterando entregador com codigo de acesso inválido")
        void alterandoEntregadorCodigoAcessoInvalido() throws Exception {
            entregadorPostPutRequestDTO.setCodigoAcesso("111111");

            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isBadRequest()) 
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertEquals("Codigo de acesso invalido!", resultado.getMessage());
        }

        @Test
        @DisplayName("Excluindo entregador salvo")
        void excluindoEntregadoValido() throws Exception {
            Long id = entregador.getId();

            // Verificando se está registrado
            String responseJsonString1 = driver.perform(get(URL_ENTREGADOR + "/" + id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            EntregadorResponseDTO resultado1 = objectMapper.readValue(responseJsonString1, new TypeReference<>() {});

            assertAll(
                    () -> assertEquals(id, resultado1.getId().longValue()),
                    () -> assertEquals(entregador.getNome(), resultado1.getNome())
            );                   

            // deletando
            String responseJsonString2 = driver.perform(delete(URL_ENTREGADOR + "/" + id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", entregador.getCodigo()))
                .andExpect(status().isNoContent()) 
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            // Tentando recuperar
            String responseJsonString3 = driver.perform(get(URL_ENTREGADOR + "/" + id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado2 = objectMapper.readValue(responseJsonString3, CustomErrorType.class);
        
            assertAll(
                () -> assertTrue(responseJsonString2.isBlank()),
                () -> assertEquals("O entregador consultado nao existe!", resultado2.getMessage())
            );
        }

        @Test
        @DisplayName("Excluindo um entregador inexistente")
        void excluindoEntregadorInexistente() throws Exception {
            String responseJsonString = driver.perform(delete(URL_ENTREGADOR + "/" + 100)
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", entregador.getCodigo()))
                .andExpect(status().isBadRequest())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertEquals("O entregador consultado nao existe!", resultado.getMessage());
        }

        @Test
        @DisplayName("Excluindo entregador com codigo de acesso invalido")
        void excluindoEntregadorCodigoDeAcessoInvalido() throws Exception {
            String responseJsonString = driver.perform(delete(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .param("codigoAcesso", "111111"))
                .andExpect(status().isBadRequest()) 
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertEquals("Codigo de acesso invalido!", resultado.getMessage());
        }

        @Test
        @DisplayName("Criando um entregador valido")
        void criandoEntregadorValido() throws Exception {
            String responseJsonString1 = driver.perform(post(URL_ENTREGADOR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isCreated())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            Entregador resultado1 = objectMapper.readValue(responseJsonString1, Entregador.EntregadorBuilder.class).build();

            String responseJsonString2 = driver.perform(get(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isOk())
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            EntregadorResponseDTO resultado2 = objectMapper.readValue(responseJsonString2, new TypeReference<>() {});        
            
            assertAll(
                    () -> assertNotNull(resultado1.getId()),
                    () -> assertEquals(entregadorPostPutRequestDTO.getNome(), resultado1.getNome()),
                    () -> assertEquals(entregador.getId(), resultado2.getId().longValue()),
                    () -> assertEquals(entregador.getNome(), resultado2.getNome())
            );            
        }

        @Test
        @DisplayName("Alterando entregador com dados validos")
        void alterandoEntregadorValido() throws Exception {
            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + entregador.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isOk()) 
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            Entregador resultado = objectMapper.readValue(responseJsonString, Entregador.EntregadorBuilder.class).build();

            assertAll(
                    () -> assertEquals(entregador.getId(), resultado.getId().longValue()),
                    () -> assertEquals(entregadorPostPutRequestDTO.getNome(), resultado.getNome())
            );
        }

        @Test
        @DisplayName("Alterando o entregador inexistente")
        void alterandoEntregadorInexistente() throws Exception {
            String responseJsonString = driver.perform(put(URL_ENTREGADOR + "/" + 100)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(entregadorPostPutRequestDTO)))
                .andExpect(status().isBadRequest()) 
                .andDo(print())
                .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            assertEquals("O entregador consultado nao existe!", resultado.getMessage());
        }

        @Test
        @DisplayName("Associando entregador a estabelecimento")
        void associandoEntregadorEstabelecimento() throws Exception{
            String responseJsonString = driver.perform(post(URL_ENTREGADOR + "/associar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(associacaoPostRequestDTO)))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            AssociacaoResponseDTO resultado = objectMapper.readValue(responseJsonString, new TypeReference<>() {});

            assertAll(
                    () -> assertEquals(entregador.getId(), resultado.getEntregador().getId()),
                    () -> assertEquals(estabelecimento.getId(), resultado.getEstabelecimento().getId()),
                    () -> assertEquals(AssociacaoStatusEnum.EM_ANALISE, resultado.getStatus())
            );
        }

        @Test
        @DisplayName("Associando entregador a estabelecimento, id estabelecimento invalido")
        void associandoEntregadorEstabelecimentoIdEstabelecimentoInvalido() throws Exception{
            AssociacaoPostRequestDTO associacaoPostRequestDTOErrado = AssociacaoPostRequestDTO.builder()
                    .entregadorId(associacaoPostRequestDTO.getEntregadorId())
                    .estabelecimentoId(0L)
                    .codigoAcesso(associacaoPostRequestDTO.getCodigoAcesso())
                    .build();

            String responseJsonString = driver.perform(post(URL_ENTREGADOR + "/associar")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(associacaoPostRequestDTOErrado)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O estabelecimento consultado nao existe!", resultado.getMessage(),
                    "As mensagens de exceção deveriam ser iguais!");
        }

        @DirtiesContext
        @Test
        @DisplayName("Associando entregador a estabelecimento, id entregador invalido")
        void associandoEntregadorEstabelecimentoIdEntregadorInvalido() throws Exception{
            AssociacaoPostRequestDTO associacaoPostRequestDTOErrado = AssociacaoPostRequestDTO.builder()
                    .entregadorId(0L)
                    .estabelecimentoId(associacaoPostRequestDTO.getEstabelecimentoId())
                    .codigoAcesso(associacaoPostRequestDTO.getCodigoAcesso())
                    .build();

            String responseJsonString = driver.perform(post(URL_ENTREGADOR + "/associar")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(associacaoPostRequestDTOErrado)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("O entregador consultado nao existe!", resultado.getMessage(),
                    "As mensagens de exceção deveriam ser iguais!");
        }

        @Test
        @DisplayName("Associando entregador a estabelecimento, codigo invalido")
        void associandoEntregadorEstabelecimentoCodigoInvalido() throws Exception{
            AssociacaoPostRequestDTO associacaoPostRequestDTOErrado = AssociacaoPostRequestDTO.builder()
                    .entregadorId(associacaoPostRequestDTO.getEntregadorId())
                    .estabelecimentoId(associacaoPostRequestDTO.getEstabelecimentoId())
                    .codigoAcesso("123456")
                    .build();

            String responseJsonString = driver.perform(post(URL_ENTREGADOR + "/associar")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(associacaoPostRequestDTOErrado)))
                    .andExpect(status().isBadRequest())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            CustomErrorType resultado = objectMapper.readValue(responseJsonString, CustomErrorType.class);

            // Assert
            assertEquals("Codigo de acesso invalido!", resultado.getMessage(),
                    "As mensagens de exceção deveriam ser iguais!");
        }

        @Test
        @DisplayName("Recuperando associacoes do entregador")
        void recuperandoAssociacoesDoEntregador() throws Exception{
            String responseJsonStringAssociacao = driver.perform(post(URL_ENTREGADOR + "/associar")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(associacaoPostRequestDTO)))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            String responseJsonStringAssociacoes = driver.perform(get(URL_ENTREGADOR + "/" + entregador.getId() + "/associacoes")
                            .param("codigoAcesso", entregador.getCodigo())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            Associacao associacao = objectMapper.readValue(responseJsonStringAssociacao, Associacao.class);
            List<Associacao> associacoes = objectMapper.readValue(responseJsonStringAssociacoes, new TypeReference<>() {});

            assertAll(
                    () -> assertEquals(1, associacoes.size()),
                    () -> assertEquals(associacao.getId(), associacoes.get(0).getId())
            );
        }

        @Test
        @DisplayName("Recuperando associacoes do entregador sem associacoes")
        void recuperandoAssociacoesDoEntregadorSemAssociacaoes() throws Exception{
            String responseJsonStringAssociacoes = driver.perform(get(URL_ENTREGADOR + "/" + entregador.getId() + "/associacoes")
                            .param("codigoAcesso", entregador.getCodigo())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            List<Associacao> associacoes = objectMapper.readValue(responseJsonStringAssociacoes, new TypeReference<>() {});

            assertEquals(0, associacoes.size());
        }

        @Test
        @DisplayName("Recuperando associacoes do entregador filtrando")
        void recuperandoAssociacoesDoEntregadorFiltrando() throws Exception{
            String responseJsonStringAssociacao = driver.perform(post(URL_ENTREGADOR + "/associar")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(associacaoPostRequestDTO)))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            String responseJsonStringAssociacoes = driver.perform(get(URL_ENTREGADOR + "/" + entregador.getId() + "/associacoes/" + AssociacaoStatusEnum.EM_ANALISE)
                            .param("codigoAcesso", entregador.getCodigo())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn().getResponse().getContentAsString();

            Associacao associacao = objectMapper.readValue(responseJsonStringAssociacao, Associacao.class);
            List<Associacao> associacoes = objectMapper.readValue(responseJsonStringAssociacoes, new TypeReference<>() {});

            assertAll(
                    () -> assertEquals(1, associacoes.size()),
                    () -> assertEquals(associacao.getId(), associacoes.get(0).getId()),
                    () -> assertEquals(AssociacaoStatusEnum.EM_ANALISE, associacoes.get(0).getStatus())
            );
        }
    }
}
