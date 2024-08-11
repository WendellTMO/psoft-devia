package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.sabor.SaborRequestDTO;
import com.ufcg.psoft.commerce.dto.sabor.SaborResponseDTO;
import com.ufcg.psoft.commerce.model.enums.TipoSabor;
import com.ufcg.psoft.commerce.service.sabor.SaborService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping(value = "/sabor", produces = MediaType.APPLICATION_JSON_VALUE)
public class SaborController {

    @Autowired
    private SaborService saborService;

    @PostMapping
    public ResponseEntity<SaborResponseDTO> criarSabor(@RequestBody SaborRequestDTO saborRequestDTO) {
        SaborResponseDTO saborResponseDTO = saborService.criar(saborRequestDTO);
        return new ResponseEntity<>(saborResponseDTO, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SaborResponseDTO> alterarSabor(@PathVariable Long id, @RequestBody SaborRequestDTO saborRequestDTO) {
        SaborResponseDTO saborResponseDTO = saborService.alterar(id, saborRequestDTO);
        return new ResponseEntity<>(saborResponseDTO, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerSabor(@PathVariable Long id) {
        saborService.remover(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/estabelecimento/{estabelecimentoId}")
    public ResponseEntity<Set<SaborResponseDTO>> getSaboresByEstabelecimento(@PathVariable Long estabelecimentoId) {
        Set<SaborResponseDTO> sabores = saborService.getSaboresByEstabelecimento(estabelecimentoId);
        return new ResponseEntity<>(sabores, HttpStatus.OK);
    }

    @GetMapping("/estabelecimento/{estabelecimentoId}/tipo/{tipoSabor}")
    public ResponseEntity<Set<SaborResponseDTO>> getSaboresByEstabelecimentoAndTipo(
            @PathVariable Long estabelecimentoId, @PathVariable TipoSabor tipoSabor) {
        Set<SaborResponseDTO> sabores = saborService.getSaboresByEstabelecimentoAndSabor(estabelecimentoId, tipoSabor);
        return new ResponseEntity<>(sabores, HttpStatus.OK);
    }

    @GetMapping("/{id}/estabelecimento/{estabelecimentoId}")
    public ResponseEntity<SaborResponseDTO> getSaborByIdAndEstabelecimento(
            @PathVariable Long id, @PathVariable Long estabelecimentoId) {
        return saborService.getSaborByIdAndEstabelecimento(id, estabelecimentoId)
                .map(sabor -> new ResponseEntity<>(sabor, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PatchMapping("/{id}/disponibilidade")
    public ResponseEntity<SaborResponseDTO> mudarDisponibilidade(@PathVariable Long id) {
        SaborResponseDTO saborResponseDTO = saborService.mudarDisponibilidade(id);
        return new ResponseEntity<>(saborResponseDTO, HttpStatus.OK);
    }
}