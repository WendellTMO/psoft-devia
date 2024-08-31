package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoCRUDService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        value = "/administrador",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class AdministradorController {

        @Autowired
        EstabelecimentoCRUDService estabelecimentoCRUDService;
    
        @PostMapping("/estabelecimento")
        public ResponseEntity<?> criarEstabelecimento(
                @RequestBody @Valid EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(estabelecimentoCRUDService.criar(estabelecimentoPostPutRequestDTO));
        }
    
        @PutMapping("/estabelecimento/{id}")
        public ResponseEntity<?> atualizarEstabelecimento(
                @PathVariable Long id,
                @RequestParam String codigoAcesso,
                @RequestBody @Valid EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(estabelecimentoCRUDService.alterar(id, codigoAcesso, estabelecimentoPostPutRequestDTO));
        }
    
        @DeleteMapping("/estabelecimento/{id}")
        public ResponseEntity<?> excluirEstabelecimento(
                @PathVariable Long id,
                @RequestParam String codigoAcesso) {
            estabelecimentoCRUDService.remover(id, codigoAcesso);
            return ResponseEntity
                    .status(HttpStatus.NO_CONTENT)
                    .body("");
        }
    }
    