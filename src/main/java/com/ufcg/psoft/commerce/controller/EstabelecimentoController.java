package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.entregador.EntregadorPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPatchRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostPutRequestDTO;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        value = "/estabelecimento",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class EstabelecimentoController {

    @Autowired
    EstabelecimentoService estabelecimentoService;

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarEstabelecimento(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.recuperar(id));
    }

    @GetMapping("")
    public ResponseEntity<?> listarEstabelecimentoes() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.listar());
    }

    @PostMapping()
    public ResponseEntity<?> criarEstabelecimento(
            @RequestBody @Valid EstabelecimentoPostPatchRequestDTO estabelecimentoPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(estabelecimentoService.criar(estabelecimentoPostPutRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluirEstabelecimento(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        estabelecimentoService.remover(id, codigoAcesso);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }

    @GetMapping("/{id}/cardapio")
    public ResponseEntity<?> listarSabores(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.listarSabores(id, codigoAcesso));
    }

    @GetMapping("/{id}/cardapio/{tipo}")
    public ResponseEntity<?> listarSaboresPorTipo(
            @PathVariable Long id,
            @PathVariable TipoSaborEnum tipo,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.listarSaboresPorTipo(id, tipo, codigoAcesso));
    }

    @PostMapping("/{id}/sabor")
    public ResponseEntity<?> adicionarSabor(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid SaborPostPutRequestDTO saborPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(estabelecimentoService.adicionarSabor(id, codigoAcesso, saborPostPutRequestDTO));
    }

    @DeleteMapping("/{id}/sabor/{idSabor}")
    public ResponseEntity<?> excluirSabor(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @PathVariable Long idSabor) {
        estabelecimentoService.removerSabor(id, codigoAcesso, idSabor);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }

    @PutMapping("/{id}/sabor/{idSabor}")
    public ResponseEntity<?> atualizarSabor(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @PathVariable Long idSabor,
            @RequestBody @Valid SaborPostPutRequestDTO saborPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.alterarSabor(id, codigoAcesso, idSabor, saborPostPutRequestDTO));
    }

}
