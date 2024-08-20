package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.model.enums.AssociacaoDecisaoEnum;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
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
    @Autowired
    AssociacaoService associacaoService;

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarEstabelecimento(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.recuperar(id));
    }

    @GetMapping("")
    public ResponseEntity<?> listarEstabelecimentos() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.listar());
    }

    @PostMapping()
    public ResponseEntity<?> criarEstabelecimento(
            @RequestBody @Valid EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(estabelecimentoService.criar(estabelecimentoPostPutRequestDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarEstabelecimento(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.alterar(id, codigoAcesso, estabelecimentoPostPutRequestDTO));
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

    @GetMapping("/{id}/sabor/{idSabor}")
    public ResponseEntity<?> recuperarSabor(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @PathVariable Long idSabor) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.recuperarSabor(id, codigoAcesso, idSabor));
    }

    @GetMapping("/{id}/sabor")
    public ResponseEntity<?> listarSabores(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.listarSabores(id, codigoAcesso));
    }

    @PostMapping("/{id}/sabor")
    public ResponseEntity<?> adicionarSabor(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid SaborPostRequestDTO saborPostRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(estabelecimentoService.adicionarSabor(id, codigoAcesso, saborPostRequestDTO));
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
            @RequestBody @Valid SaborPutRequestDTO saborPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoService.alterarSabor(id, codigoAcesso, idSabor, saborPutRequestDTO));
    }

    @GetMapping("/{id}/associacoes")
    public ResponseEntity<?> listarAssociacoesEstabelecimento(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(associacaoService.listarAssociacoesEstabelecimento(id, codigoAcesso));
    }

    @GetMapping("/{id}/associacoes/{status}")
    public ResponseEntity<?> listarAssociacoesEstabelecimento(
            @PathVariable Long id,
            @PathVariable AssociacaoStatusEnum status,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(associacaoService.listarAssociacoesEstabelecimento(id, status, codigoAcesso));
    }

    @PatchMapping("/{id}/associacoes/{idAssociacao}")
    public ResponseEntity<?> decidirAssociacaoEntregador(
            @PathVariable Long id,
            @PathVariable Long idAssociacao,
            @RequestBody @Valid AssociacaoPatchRequestDTO associacaoPatchRequestDTO,
            @RequestParam AssociacaoDecisaoEnum decisao) {
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(associacaoService.decidirStatusAssociacao(associacaoPatchRequestDTO, decisao));
    }       
}
