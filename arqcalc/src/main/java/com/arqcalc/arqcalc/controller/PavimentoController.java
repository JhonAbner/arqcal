package com.arqcalc.arqcalc.controller;

import com.arqcalc.arqcalc.dto.PavimentoRequest;
import com.arqcalc.arqcalc.dto.PavimentoResponse;
import com.arqcalc.arqcalc.service.PavimentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class PavimentoController {

    private final PavimentoService pavimentoService;

    public PavimentoController(PavimentoService pavimentoService) {
        this.pavimentoService = pavimentoService;
    }

    @PostMapping("/api/edificacoes/{edificacaoId}/pavimentos")
    public ResponseEntity<PavimentoResponse> criar(
            @PathVariable Long edificacaoId,
            @Valid @RequestBody PavimentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pavimentoService.criar(edificacaoId, request));
    }

    @GetMapping("/api/edificacoes/{edificacaoId}/pavimentos")
    public ResponseEntity<List<PavimentoResponse>> listar(@PathVariable Long edificacaoId) {
        return ResponseEntity.ok(pavimentoService.listarPorEdificacao(edificacaoId));
    }

    @PutMapping("/api/pavimentos/{id}")
    public ResponseEntity<PavimentoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PavimentoRequest request) {
        return ResponseEntity.ok(pavimentoService.atualizar(id, request));
    }

    @DeleteMapping("/api/pavimentos/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pavimentoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}