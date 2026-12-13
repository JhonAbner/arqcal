package com.arqcalc.arqcalc.service;

import com.arqcalc.arqcalc.dto.EdificacaoRequest;
import com.arqcalc.arqcalc.dto.EdificacaoResponse;
import com.arqcalc.arqcalc.exception.RecursoNaoEncontradoException;
import com.arqcalc.arqcalc.exception.RegraNegocioException;
import com.arqcalc.arqcalc.model.Edificacao;
import com.arqcalc.arqcalc.model.Projeto;
import com.arqcalc.arqcalc.repository.EdificacaoRepository;
import com.arqcalc.arqcalc.repository.ProjetoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EdificacaoService {

    private static final int ESCALA_PADRAO = 2;

    private final EdificacaoRepository edificacaoRepository;
    private final ProjetoRepository projetoRepository;

    @Transactional
    public EdificacaoResponse criar(Long projetoId, EdificacaoRequest request) {
        Projeto projeto = buscarProjetoExistente(projetoId);
        validarDados(request);

        Edificacao edificacao = Edificacao.builder()
                .nome(request.getNome().trim())
                .areaProjecao(request.getAreaProjecao().setScale(ESCALA_PADRAO, RoundingMode.HALF_UP))
                .quantidadePavimentos(request.getQuantidadePavimentos())
                .build();
        projeto.adicionarEdificacao(edificacao);

        Edificacao salva = edificacaoRepository.save(edificacao);
        return EdificacaoResponse.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<EdificacaoResponse> listarPorProjeto(Long projetoId) {
        buscarProjetoExistente(projetoId);
        return edificacaoRepository.findByProjetoIdOrderByIdAsc(projetoId).stream()
                .map(EdificacaoResponse::fromEntity)
                .toList();
    }

    @Transactional
    public EdificacaoResponse atualizar(Long id, EdificacaoRequest request) {
        Edificacao edificacao = buscarEntidadePorId(id);
        validarDados(request);

        edificacao.setNome(request.getNome().trim());
        edificacao.setAreaProjecao(request.getAreaProjecao().setScale(ESCALA_PADRAO, RoundingMode.HALF_UP));
        edificacao.setQuantidadePavimentos(request.getQuantidadePavimentos());

        Edificacao atualizada = edificacaoRepository.save(edificacao);
        return EdificacaoResponse.fromEntity(atualizada);
    }

    @Transactional
    public void excluir(Long id) {
        Edificacao edificacao = buscarEntidadePorId(id);
        if (edificacao.getProjeto() != null) {
            edificacao.getProjeto().removerEdificacao(edificacao);
        }
        edificacaoRepository.delete(edificacao);
    }

    private Projeto buscarProjetoExistente(Long projetoId) {
        return projetoRepository.findById(projetoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Projeto não encontrado com id: " + projetoId));
    }

    private Edificacao buscarEntidadePorId(Long id) {
        return edificacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Edificação não encontrada com id: " + id));
    }

    private void validarDados(EdificacaoRequest request) {
        if (request.getAreaProjecao() == null || request.getAreaProjecao().compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraNegocioException("A área de projeção não pode ser negativa.");
        }
        if (request.getQuantidadePavimentos() == null || request.getQuantidadePavimentos() < 0) {
            throw new RegraNegocioException("A quantidade de pavimentos não pode ser negativa.");
        }
    }
}
