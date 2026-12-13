package com.arqcalc.arqcalc.service;

import com.arqcalc.arqcalc.dto.ProjetoRequest;
import com.arqcalc.arqcalc.dto.ProjetoResponse;
import com.arqcalc.arqcalc.dto.ResultadoCalculoDTO;
import com.arqcalc.arqcalc.exception.RecursoNaoEncontradoException;
import com.arqcalc.arqcalc.model.Projeto;
import com.arqcalc.arqcalc.repository.ProjetoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final CalculoUrbanisticoService calculoUrbanisticoService;

    @Transactional
    public ProjetoResponse criar(ProjetoRequest request) {
        Projeto projeto = Projeto.builder()
                .nome(request.getNome().trim())
                .cliente(normalizarTexto(request.getCliente()))
                .tipo(normalizarTexto(request.getTipo()))
                .endereco(normalizarTexto(request.getEndereco()))
                .descricao(normalizarTexto(request.getDescricao()))
                .status(resolverStatus(request.getStatus()))
                .build();

        Projeto salvo = projetoRepository.save(projeto);
        return ProjetoResponse.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public List<ProjetoResponse> listar(String busca) {
        List<Projeto> projetos;
        if (busca != null && !busca.isBlank()) {
            String termo = busca.trim();
            projetos = projetoRepository
                    .findByNomeContainingIgnoreCaseOrClienteContainingIgnoreCaseOrderByDataCriacaoDesc(termo, termo);
        } else {
            projetos = projetoRepository.findAllByOrderByDataCriacaoDesc();
        }
        return projetos.stream()
                .map(ProjetoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjetoResponse buscarPorId(Long id) {
        Projeto projeto = buscarEntidadePorId(id);
        return ProjetoResponse.fromEntity(projeto);
    }

    @Transactional
    public ProjetoResponse atualizar(Long id, ProjetoRequest request) {
        Projeto projeto = buscarEntidadePorId(id);

        projeto.setNome(request.getNome().trim());
        projeto.setCliente(normalizarTexto(request.getCliente()));
        projeto.setTipo(normalizarTexto(request.getTipo()));
        projeto.setEndereco(normalizarTexto(request.getEndereco()));
        projeto.setDescricao(normalizarTexto(request.getDescricao()));
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            projeto.setStatus(request.getStatus().trim());
        }

        Projeto atualizado = projetoRepository.save(projeto);
        return ProjetoResponse.fromEntity(atualizado);
    }

    @Transactional
    public void excluir(Long id) {
        Projeto projeto = buscarEntidadePorId(id);
        projetoRepository.delete(projeto);
    }

    @Transactional(readOnly = true)
    public ResultadoCalculoDTO calcularIndices(Long id) {
        Projeto projeto = buscarEntidadePorId(id);
        return calculoUrbanisticoService.calcular(projeto);
    }

    public Projeto buscarEntidadePorId(Long id) {
        return projetoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Projeto não encontrado com id: " + id));
    }

    private String resolverStatus(String status) {
        if (status == null || status.isBlank()) {
            return "EM_ANDAMENTO";
        }
        return status.trim();
    }

    private String normalizarTexto(String texto) {
        return texto != null ? texto.trim() : null;
    }
}
