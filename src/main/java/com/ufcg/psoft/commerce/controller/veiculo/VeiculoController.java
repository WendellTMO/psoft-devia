package com.ufcg.psoft.commerce.controller.veiculo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ufcg.psoft.commerce.service.veiculo.VeiculoService;

import com.ufcg.psoft.commerce.dto.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.veiculo.VeiculoPostPutRequestDTO;
import com.ufcg.psoft.commerce.service.veiculo.VeiculoService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping(
    value = "/veiculo",
    produces = MediaType.APPLICATION_JSON_VALUE
)
public class VeiculoController {

    @Autowired
    VeiculoService veiculoService;

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarVeiculo(@PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(veiculoService.recuperar(id));
    }

    @PostMapping()
    public ResponseEntity<?> criarVeiculo(
            @RequestBody @Valid VeiculoPostPutRequestDTO veiculoPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(veiculoService.criar(veiculoPostPutRequestDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarVeiculo(
            @PathVariable Long id,
            @RequestBody @Valid VeiculoPostPutRequestDTO veiculoPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(veiculoService.alterar(id, veiculoPostPutRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluirVeiculo(
            @PathVariable Long id) {
        veiculoService.remover(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }
    
}
