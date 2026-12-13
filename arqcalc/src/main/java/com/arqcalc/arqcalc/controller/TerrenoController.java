package com.arqcalc.arqcalc.controller;

import com.arqcalc.arqcalc.dto.TerrenoRequest;
import com.arqcalc.arqcalc.dto.TerrenoResponse;
import com.arqcalc.arqcalc.service.TerrenoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projetos/{projetoId}/terreno")
@CrossOrigin(origins = "*")
public class TerrenoController {

    private final TerrenoService terrenoService;

    public TerrenoController(TerrenoService terrenoService) {
        this.terrenoService = terrenoService;
    }

    @PostMapping
    public ResponseEntity<TerrenoResponse> salvar(
            @PathVariable Long projetoId,
            @Valid @RequestBody TerrenoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(terrenoService.salvarOuAtualizar(projetoId, request));
    }

    @PutMapping
    public ResponseEntity<TerrenoResponse> atualizar(
            @PathVariable Long projetoId,
            @Valid @RequestBody TerrenoRequest request) {
        return ResponseEntity.ok(terrenoService.salvarOuAtualizar(projetoId, request));
    }

    @GetMapping
    public ResponseEntity<TerrenoResponse> buscar(@PathVariable Long projetoId) {
        return ResponseEntity.ok(terrenoService.buscarPorProjetoId(projetoId));
    }

    @DeleteMapping
    public ResponseEntity<Void> excluir(@PathVariable Long projetoId) {
        terrenoService.excluirPorProjetoId(projetoId);
        return ResponseEntity.noContent().build();
    }
}