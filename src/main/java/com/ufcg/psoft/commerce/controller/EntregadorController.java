package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.service.entregador.EntregadorAssociacaoService;
import com.ufcg.psoft.commerce.service.entregador.EntregadorCRUDService;
import jakarta.validation.Valid;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        value = "/entregador",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class EntregadorController {

    @Autowired
    private EntregadorCRUDService entregadorCRUDService;

    @Autowired
    private EntregadorAssociacaoService entregadorAssociacaoService;

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarEntregador(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(entregadorCRUDService.recuperar(id));
    }

    @GetMapping
    public ResponseEntity<?> listarEntregadores() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(entregadorCRUDService.listar());
    }

    @PostMapping
    public ResponseEntity<?> criarEntregador(
            @RequestBody @Valid EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(entregadorCRUDService.criar(entregadorPostPutRequestDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarEntregador(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(entregadorCRUDService.alterar(id, codigoAcesso, entregadorPostPutRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluirEntregador(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        entregadorCRUDService.remover(id, codigoAcesso);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }

    @PostMapping("/associacoes")
    public ResponseEntity<?> associarEntregador(
            @RequestParam String codigoAcesso,
            @RequestBody @Valid AssociacaoPostRequestDTO associacaoPostRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(entregadorAssociacaoService.requisitarAssociacao(codigoAcesso, associacaoPostRequestDTO));
    }

    @GetMapping("/{id}/associacoes")
    public ResponseEntity<?> listarAssociacoesEntregador(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestParam Optional<AssociacaoStatusEnum> status) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(entregadorAssociacaoService.listarAssociacoesEntregador(id, codigoAcesso, status));
    }

    @PatchMapping("/{id}/{estabelecimentoId}")
    public ResponseEntity<?> alterarDisponibilidadeEntregador(
            @PathVariable Long id,
            @PathVariable Long estabelecimentoId,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid EntregadorPatchRequestDTO entregadorPatchRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(entregadorAssociacaoService.alterarDisponibilidade(id, estabelecimentoId, codigoAcesso, entregadorPatchRequestDTO));
    }
}
