package com.arqcalc.arqcalc.controller;

import com.arqcalc.arqcalc.dto.ProjetoRequest;
import com.arqcalc.arqcalc.dto.ProjetoResponse;
import com.arqcalc.arqcalc.dto.ResultadoCalculoDTO;
import com.arqcalc.arqcalc.service.ProjetoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projetos")
@CrossOrigin(origins = "*")
public class ProjetoController {

    private final ProjetoService projetoService;

    public ProjetoController(ProjetoService projetoService) {
        this.projetoService = projetoService;
    }

    @PostMapping
    public ResponseEntity<ProjetoResponse> criar(@Valid @RequestBody ProjetoRequest request) {
        ProjetoResponse criado = projetoService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<ProjetoResponse>> listar(@RequestParam(required = false) String busca) {
        return ResponseEntity.ok(projetoService.listar(busca));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjetoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(projetoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjetoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProjetoRequest request) {
        return ResponseEntity.ok(projetoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        projetoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/calculos")
    public ResponseEntity<ResultadoCalculoDTO> calcular(@PathVariable Long id) {
        return ResponseEntity.ok(projetoService.calcularIndices(id));
    }
}