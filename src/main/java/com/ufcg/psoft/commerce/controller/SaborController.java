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
    public ResponseEntity<Set<SaborResponseDTO>> getSaboresByEstabelecimentoId(@PathVariable Long estabelecimentoId) {
        Set<SaborResponseDTO> sabores = saborService.getSaboresByEstabelecimentoId(estabelecimentoId);
        return new ResponseEntity<>(sabores, HttpStatus.OK);
    }

    @GetMapping("/estabelecimento/{estabelecimentoId}/tipo/{tipoSabor}")
    public ResponseEntity<Set<SaborResponseDTO>> getSaboresByEstabelecimentoIdAndTipo(
            @PathVariable Long estabelecimentoId, @PathVariable TipoSabor tipoSabor) {
        Set<SaborResponseDTO> sabores = saborService.getSaboresByEstabelecimentoIdAndTipo(estabelecimentoId, tipoSabor);
        return new ResponseEntity<>(sabores, HttpStatus.OK);
    }

    @GetMapping("/{id}/estabelecimento/{estabelecimentoId}")
    public ResponseEntity<SaborResponseDTO> getSaborByIdAndEstabelecimentoId(
            @PathVariable Long id, @PathVariable Long estabelecimentoId) {
        return saborService.getSaborByIdAndEstabelecimentoId(id, estabelecimentoId)
                .map(sabor -> new ResponseEntity<>(sabor, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}