package com.arqcalc.arqcalc.service;

import com.arqcalc.arqcalc.dto.ResultadoCalculoDTO;
import com.arqcalc.arqcalc.exception.RecursoNaoEncontradoException;
import com.arqcalc.arqcalc.model.Edificacao;
import com.arqcalc.arqcalc.model.Pavimento;
import com.arqcalc.arqcalc.model.Projeto;
import com.arqcalc.arqcalc.model.Terreno;
import com.arqcalc.arqcalc.repository.EdificacaoRepository;
import com.arqcalc.arqcalc.repository.PavimentoRepository;
import com.arqcalc.arqcalc.repository.ProjetoRepository;
import com.arqcalc.arqcalc.repository.TerrenoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CalculoUrbanisticoService {

    private static final int ESCALA_PADRAO = 2;
    private static final BigDecimal ZERO_FORMATADO = BigDecimal.ZERO.setScale(ESCALA_PADRAO, RoundingMode.HALF_UP);
    private static final BigDecimal CEM = new BigDecimal("100");

    private final ProjetoRepository projetoRepository;
    private final TerrenoRepository terrenoRepository;
    private final EdificacaoRepository edificacaoRepository;
    private final PavimentoRepository pavimentoRepository;

    @Transactional(readOnly = true)
    public ResultadoCalculoDTO calcularPorProjetoId(Long projetoId) {
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Projeto não encontrado com id: " + projetoId));
        return calcular(projeto);
    }

    @Transactional(readOnly = true)
    public ResultadoCalculoDTO calcular(Projeto projeto) {
        Terreno terreno = terrenoRepository.findByProjetoId(projeto.getId()).orElse(null);

        BigDecimal areaTerreno = resolverAreaTerreno(terreno);
        BigDecimal areaPermeavel = resolverAreaPermeavel(terreno);

        List<Edificacao> edificacoes = edificacaoRepository.findByProjetoIdOrderByIdAsc(projeto.getId());

        BigDecimal areaProjecaoTotal = ZERO_FORMATADO;
        BigDecimal areaConstruidaTotal = ZERO_FORMATADO;

        for (Edificacao edificacao : edificacoes) {
            if (edificacao.getAreaProjecao() != null) {
                areaProjecaoTotal = areaProjecaoTotal.add(edificacao.getAreaProjecao());
            }
            List<Pavimento> pavimentos = pavimentoRepository.findByEdificacaoIdOrderByIdAsc(edificacao.getId());
            for (Pavimento pavimento : pavimentos) {
                if (pavimento.getAreaConstruida() != null) {
                    areaConstruidaTotal = areaConstruidaTotal.add(pavimento.getAreaConstruida());
                }
            }
        }

        areaProjecaoTotal = formatar(areaProjecaoTotal);
        areaConstruidaTotal = formatar(areaConstruidaTotal);
        BigDecimal areaComputavel = areaConstruidaTotal;

        BigDecimal taxaOcupacao = ZERO_FORMATADO;
        BigDecimal taxaPermeabilidade = ZERO_FORMATADO;
        BigDecimal coeficienteAproveitamento = ZERO_FORMATADO;

        if (areaTerreno.compareTo(BigDecimal.ZERO) > 0) {
            taxaOcupacao = areaProjecaoTotal
                    .multiply(CEM)
                    .divide(areaTerreno, ESCALA_PADRAO, RoundingMode.HALF_UP);
            taxaPermeabilidade = areaPermeavel
                    .multiply(CEM)
                    .divide(areaTerreno, ESCALA_PADRAO, RoundingMode.HALF_UP);
            coeficienteAproveitamento = areaComputavel
                    .divide(areaTerreno, ESCALA_PADRAO, RoundingMode.HALF_UP);
        }

        return ResultadoCalculoDTO.builder()
                .areaTerreno(areaTerreno)
                .areaPermeavel(areaPermeavel)
                .areaProjecaoTotal(areaProjecaoTotal)
                .areaConstruidaTotal(areaConstruidaTotal)
                .areaComputavel(areaComputavel)
                .taxaOcupacao(taxaOcupacao)
                .taxaPermeabilidade(taxaPermeabilidade)
                .coeficienteAproveitamento(coeficienteAproveitamento)
                .build();
    }

    private BigDecimal resolverAreaTerreno(Terreno terreno) {
        if (terreno == null) {
            return ZERO_FORMATADO;
        }
        if (terreno.getAreaTotal() != null) {
            return formatar(terreno.getAreaTotal());
        }
        if (terreno.getLargura() != null && terreno.getComprimento() != null) {
            return formatar(terreno.getLargura().multiply(terreno.getComprimento()));
        }
        return ZERO_FORMATADO;
    }

    private BigDecimal resolverAreaPermeavel(Terreno terreno) {
        if (terreno == null || terreno.getAreaPermeavel() == null) {
            return ZERO_FORMATADO;
        }
        return formatar(terreno.getAreaPermeavel());
    }

    private BigDecimal formatar(BigDecimal valor) {
        return valor.setScale(ESCALA_PADRAO, RoundingMode.HALF_UP);
    }
}
