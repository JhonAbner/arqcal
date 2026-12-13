package com.arqcalc.arqcalc.service;

import com.arqcalc.arqcalc.dto.TerrenoRequest;
import com.arqcalc.arqcalc.dto.TerrenoResponse;
import com.arqcalc.arqcalc.exception.RecursoNaoEncontradoException;
import com.arqcalc.arqcalc.exception.RegraNegocioException;
import com.arqcalc.arqcalc.model.Projeto;
import com.arqcalc.arqcalc.model.Terreno;
import com.arqcalc.arqcalc.repository.ProjetoRepository;
import com.arqcalc.arqcalc.repository.TerrenoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class TerrenoService {

    private static final int ESCALA_PADRAO = 2;

    private final TerrenoRepository terrenoRepository;
    private final ProjetoRepository projetoRepository;

    @Transactional
    public TerrenoResponse salvarOuAtualizar(Long projetoId, TerrenoRequest request) {
        Projeto projeto = buscarProjetoExistente(projetoId);
        validarDimensoesEAreas(request);

        BigDecimal largura = request.getLargura().setScale(ESCALA_PADRAO, RoundingMode.HALF_UP);
        BigDecimal comprimento = request.getComprimento().setScale(ESCALA_PADRAO, RoundingMode.HALF_UP);
        BigDecimal areaTotal = largura.multiply(comprimento).setScale(ESCALA_PADRAO, RoundingMode.HALF_UP);
        BigDecimal areaPermeavel = request.getAreaPermeavel().setScale(ESCALA_PADRAO, RoundingMode.HALF_UP);

        if (areaPermeavel.compareTo(areaTotal) > 0) {
            throw new RegraNegocioException(
                    "A área permeável não pode ser maior que a área total do terreno.");
        }

        Terreno terreno = terrenoRepository.findByProjetoId(projetoId)
                .orElseGet(() -> {
                    Terreno novo = new Terreno();
                    projeto.definirTerreno(novo);
                    return novo;
                });

        terreno.setLargura(largura);
        terreno.setComprimento(comprimento);
        terreno.setAreaTotal(areaTotal);
        terreno.setAreaPermeavel(areaPermeavel);

        Terreno salvo = terrenoRepository.save(terreno);
        return TerrenoResponse.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public TerrenoResponse buscarPorProjetoId(Long projetoId) {
        buscarProjetoExistente(projetoId);
        Terreno terreno = terrenoRepository.findByProjetoId(projetoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Terreno não encontrado para o projeto com id: " + projetoId));
        return TerrenoResponse.fromEntity(terreno);
    }

    @Transactional
    public void excluirPorProjetoId(Long projetoId) {
        Projeto projeto = buscarProjetoExistente(projetoId);
        Terreno terreno = terrenoRepository.findByProjetoId(projetoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Terreno não encontrado para o projeto com id: " + projetoId));
        projeto.definirTerreno(null);
        terrenoRepository.delete(terreno);
    }

    private Projeto buscarProjetoExistente(Long projetoId) {
        return projetoRepository.findById(projetoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Projeto não encontrado com id: " + projetoId));
    }

    private void validarDimensoesEAreas(TerrenoRequest request) {
        if (request.getLargura() == null || request.getLargura().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("A largura do terreno deve ser maior que zero.");
        }
        if (request.getComprimento() == null || request.getComprimento().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("O comprimento do terreno deve ser maior que zero.");
        }
        if (request.getAreaPermeavel() == null || request.getAreaPermeavel().compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraNegocioException("A área permeável não pode ser negativa.");
        }
    }
}
