package com.arqcalc.arqcalc.service;

import com.arqcalc.arqcalc.dto.PavimentoRequest;
import com.arqcalc.arqcalc.dto.PavimentoResponse;
import com.arqcalc.arqcalc.exception.RecursoNaoEncontradoException;
import com.arqcalc.arqcalc.exception.RegraNegocioException;
import com.arqcalc.arqcalc.model.Edificacao;
import com.arqcalc.arqcalc.model.Pavimento;
import com.arqcalc.arqcalc.repository.EdificacaoRepository;
import com.arqcalc.arqcalc.repository.PavimentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PavimentoService {

    private static final int ESCALA_PADRAO = 2;

    private final PavimentoRepository pavimentoRepository;
    private final EdificacaoRepository edificacaoRepository;

    @Transactional
    public PavimentoResponse criar(Long edificacaoId, PavimentoRequest request) {
        Edificacao edificacao = buscarEdificacaoExistente(edificacaoId);
        validarDados(request);

        Pavimento pavimento = Pavimento.builder()
                .nome(request.getNome().trim())
                .areaConstruida(request.getAreaConstruida().setScale(ESCALA_PADRAO, RoundingMode.HALF_UP))
                .build();
        edificacao.adicionarPavimento(pavimento);

        Pavimento salvo = pavimentoRepository.save(pavimento);
        return PavimentoResponse.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public List<PavimentoResponse> listarPorEdificacao(Long edificacaoId) {
        buscarEdificacaoExistente(edificacaoId);
        return pavimentoRepository.findByEdificacaoIdOrderByIdAsc(edificacaoId).stream()
                .map(PavimentoResponse::fromEntity)
                .toList();
    }

    @Transactional
    public PavimentoResponse atualizar(Long id, PavimentoRequest request) {
        Pavimento pavimento = buscarEntidadePorId(id);
        validarDados(request);

        pavimento.setNome(request.getNome().trim());
        pavimento.setAreaConstruida(request.getAreaConstruida().setScale(ESCALA_PADRAO, RoundingMode.HALF_UP));

        Pavimento atualizado = pavimentoRepository.save(pavimento);
        return PavimentoResponse.fromEntity(atualizado);
    }

    @Transactional
    public void excluir(Long id) {
        Pavimento pavimento = buscarEntidadePorId(id);
        if (pavimento.getEdificacao() != null) {
            pavimento.getEdificacao().removerPavimento(pavimento);
        }
        pavimentoRepository.delete(pavimento);
    }

    private Edificacao buscarEdificacaoExistente(Long edificacaoId) {
        return edificacaoRepository.findById(edificacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Edificação não encontrada com id: " + edificacaoId));
    }

    private Pavimento buscarEntidadePorId(Long id) {
        return pavimentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pavimento não encontrado com id: " + id));
    }

    private void validarDados(PavimentoRequest request) {
        if (request.getAreaConstruida() == null || request.getAreaConstruida().compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraNegocioException("A área construída não pode ser negativa.");
        }
    }
}
