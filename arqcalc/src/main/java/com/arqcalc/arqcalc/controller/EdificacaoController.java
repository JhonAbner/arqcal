package com.arqcalc.arqcalc.controller;

import com.arqcalc.arqcalc.dto.EdificacaoRequest;
import com.arqcalc.arqcalc.dto.EdificacaoResponse;
import com.arqcalc.arqcalc.service.EdificacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class EdificacaoController {

    private final EdificacaoService edificacaoService;

    public EdificacaoController(EdificacaoService edificacaoService) {
        this.edificacaoService = edificacaoService;
    }

    @PostMapping("/api/projetos/{projetoId}/edificacoes")
    public ResponseEntity<EdificacaoResponse> criar(
            @PathVariable Long projetoId,
            @Valid @RequestBody EdificacaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(edificacaoService.criar(projetoId, request));
    }

    @GetMapping("/api/projetos/{projetoId}/edificacoes")
    public ResponseEntity<List<EdificacaoResponse>> listar(@PathVariable Long projetoId) {
        return ResponseEntity.ok(edificacaoService.listarPorProjeto(projetoId));
    }

    @PutMapping("/api/edificacoes/{id}")
    public ResponseEntity<EdificacaoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EdificacaoRequest request) {
        return ResponseEntity.ok(edificacaoService.atualizar(id, request));
    }

    @DeleteMapping("/api/edificacoes/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        edificacaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}