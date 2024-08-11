package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufcg.psoft.commerce.dto.sabor.SaborRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.Sabor;
import com.ufcg.psoft.commerce.model.enums.TipoSabor;
import com.ufcg.psoft.commerce.repository.SaborRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SaborControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SaborRepository saborRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @AfterEach
    void tearDown() {
        saborRepository.deleteAll();
    }

    @Test
    @DisplayName("Criar sabor")
    void criarSabor() throws Exception {
        SaborRequestDTO saborRequestDTO = new SaborRequestDTO("Chocolate", TipoSabor.DOCE, 10.0, 8.0, 1L);

        MvcResult mvcResult = mockMvc.perform(post("/sabor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(saborRequestDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        SaborResponseDTO resultado = objectMapper.readValue(jsonResponse, SaborResponseDTO.class);


        assertEquals("Chocolate", resultado.getNome());
        Sabor sabor = saborRepository.findAll().stream()
                .filter(s -> "Chocolate".equals(s.getNome()))
                .findFirst()
                .orElse(null);

        assertEquals("Chocolate", sabor.getNome());
        assertEquals(TipoSabor.DOCE, sabor.getTipo());
        assertEquals(10.0, sabor.getValorG());
        assertEquals(8.0, sabor.getValorM());
    }

    @Test
    @DisplayName("Deletar sabor")
    void deleteSabor() throws Exception {
        Sabor sabor = Sabor.builder()
                .nome("Chocolate")
                .tipo(TipoSabor.DOCE)
                .valorG(10.0)
                .valorM(8.0)
                .estabelecimentoId(1L)
                .build();

        sabor = saborRepository.save(sabor);
        boolean exists = saborRepository.findById(sabor.getId()).isPresent();
        assertEquals(exists, true);

        mockMvc.perform(delete("/sabor/{id}", sabor.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent())
                .andReturn();

        exists = saborRepository.findById(sabor.getId()).isPresent();
        assertEquals(exists, false);
    }

    @Test
    @DisplayName("Obter sabor por ID")
    void obterSaborPorId() throws Exception {
        // Arrange
        Sabor sabor = saborRepository.save(Sabor.builder()
                .nome("Chocolate")
                .tipo(TipoSabor.DOCE)
                .valorG(10.0)
                .valorM(8.0)
                .estabelecimentoId(1L)
                .build());

        Long saborId = sabor.getId(), estabelecimentoId = sabor.getEstabelecimentoId();

        MvcResult mvcResult = mockMvc.perform(get("/sabor/{id}/estabelecimento/{estabelecimentoId}", saborId, estabelecimentoId))
                .andExpect(status().isOk())
                .andReturn();

        String jsonResponse = mvcResult.getResponse().getContentAsString();
        SaborResponseDTO resultado = objectMapper.readValue(jsonResponse, SaborResponseDTO.class);

        assertEquals("Chocolate", resultado.getNome());
    }
}