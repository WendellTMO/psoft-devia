package com.ufcg.psoft.commerce.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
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

    EntregadorPostPutRequestDTO entregadorPostPutRequestDTO;

    @Autowired
    VeiculoRepository veiculoRepository;

    Veiculo veiculo;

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
            .nome("José Entregas")
            .veiculo(veiculo)
            .codigo("000000")
            .build()
        );
        entregadorPostPutRequestDTO = EntregadorPostPutRequestDTO.builder()
            .nome(entregador.getNome())
            .veiculo(entregador.getVeiculo())
            .codigoAcesso(entregador.getCodigo())
            .build();        
    }

    @AfterEach
    void tearDown() {
        entregadorRepository.deleteAll();
        veiculoRepository.deleteAll();
    }

}
