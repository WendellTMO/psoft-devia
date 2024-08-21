package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.associacao.AssociacaoPatchRequestDTO;
import com.ufcg.psoft.commerce.model.enums.AssociacaoDecisaoEnum;
import com.ufcg.psoft.commerce.model.enums.AssociacaoStatusEnum;
import com.ufcg.psoft.commerce.model.enums.TipoSaborEnum;
import com.ufcg.psoft.commerce.service.associacao.AssociacaoService;
import com.ufcg.psoft.commerce.dto.estabelecimento.EstabelecimentoPostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPostRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborPutRequestDTO;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoCRUDService;
import com.ufcg.psoft.commerce.service.estabelecimento.EstabelecimentoSaborService;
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
    EstabelecimentoCRUDService estabelecimentoCRUDService;

    @Autowired
    EstabelecimentoSaborService estabelecimentoSaborService;

    @Autowired
    AssociacaoService associacaoService;

    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarEstabelecimento(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoCRUDService.recuperar(id));
    }

    @GetMapping("")
    public ResponseEntity<?> listarEstabelecimentos() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoCRUDService.listar());
    }

    @PostMapping()
    public ResponseEntity<?> criarEstabelecimento(
            @RequestBody @Valid EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(estabelecimentoCRUDService.criar(estabelecimentoPostPutRequestDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarEstabelecimento(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid EstabelecimentoPostPutRequestDTO estabelecimentoPostPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoCRUDService.alterar(id, codigoAcesso, estabelecimentoPostPutRequestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluirEstabelecimento(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        estabelecimentoCRUDService.remover(id, codigoAcesso);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }

    @GetMapping("/{id}/cardapio/{saborId}")
    public ResponseEntity<?> recuperarSabor(
            @PathVariable Long id,
            @PathVariable Long saborId,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoSaborService.recuperarSabor(id, codigoAcesso, saborId));
    }

    @GetMapping("/{id}/cardapio")
    public ResponseEntity<?> listarSabores(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoSaborService.listarSabores(id, codigoAcesso));
    }

    @GetMapping("/{id}/cardapio/tipo")
    public ResponseEntity<?> listarSaboresPorTipo(
            @PathVariable Long id,
            @RequestParam TipoSaborEnum tipo,
            @RequestParam String codigoAcesso) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoSaborService.listarSaboresPorTipo(id, tipo, codigoAcesso));
    }

    @PostMapping("/{id}/cardapio")
    public ResponseEntity<?> adicionarSabor(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid SaborPostRequestDTO saborPostRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(estabelecimentoSaborService.adicionarSabor(id, codigoAcesso, saborPostRequestDTO));
    }

    @DeleteMapping("/{id}/cardapio/{saborId}")
    public ResponseEntity<?> excluirSabor(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @PathVariable Long saborId) {
        estabelecimentoSaborService.removerSabor(id, codigoAcesso, saborId);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }

    @PutMapping("/{id}/cardapio/{saborId}")
    public ResponseEntity<?> atualizarSabor(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @PathVariable Long saborId,
            @RequestBody @Valid SaborPutRequestDTO saborPutRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(estabelecimentoSaborService.alterarSabor(id, codigoAcesso, saborId, saborPutRequestDTO));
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

    @PatchMapping("/{id}/associacoes/{associacaoId}")
    public ResponseEntity<?> decidirAssociacaoEntregador(
            @PathVariable Long id,
            @PathVariable Long associacaoId,
            @RequestBody @Valid AssociacaoPatchRequestDTO associacaoPatchRequestDTO,
            @RequestParam AssociacaoDecisaoEnum decisao) {
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(associacaoService.decidirStatusAssociacao(associacaoPatchRequestDTO, decisao));
    }       
}
