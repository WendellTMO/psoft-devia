package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPostRequestDTO;
import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;
import com.ufcg.psoft.commerce.service.entregador.EntregadorService;
import jakarta.validation.Valid;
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
    EntregadorService entregadorService;
    @Autowired
    AssociacaoService associacaoService;

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarEntregador(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(entregadorService.recuperar(id));
    }

    @GetMapping("")
    public ResponseEntity<?> listarEntregadores() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(entregadorService.listar());
    }

    @PostMapping()
    public ResponseEntity<?> criarEntregador(
            @RequestBody @Valid EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(entregadorService.criar(entregadorPostPutRequestDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarEntregador(
            @PathVariable Long id,
            @RequestBody @Valid EntregadorPostPutRequestDTO entregadorPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(entregadorService.alterar(id, entregadorPostPutRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluirEntregador(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        entregadorService.remover(id, codigoAcesso);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }

    @PostMapping("/associar")
    public ResponseEntity<?> associarEntregador(
            @RequestBody @Valid AssociacaoPostRequestDTO associacaoPostRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(associacaoService.createAssociacao(associacaoPostRequestDTO));
    }

    @GetMapping("/{id}/associacoes")
    public ResponseEntity<?> listarAssociacoesEntregador(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(associacaoService.listarAssociacoesEntregador(id, codigoAcesso));
    }

    @GetMapping("/{id}/associacoes/{status}")
    public ResponseEntity<?> listarAssociacoesEntregador(
            @PathVariable Long id,
            @PathVariable AssociacaoStatusEnum status,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(associacaoService.listarAssociacoesEntregador(id, status, codigoAcesso));
    }
}
