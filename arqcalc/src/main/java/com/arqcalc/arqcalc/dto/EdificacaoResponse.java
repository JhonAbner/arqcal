package com.arqcalc.arqcalc.dto;

import com.arqcalc.arqcalc.model.Edificacao;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EdificacaoResponse {

    private Long id;
    private Long projetoId;
    private String nome;
    private BigDecimal areaProjecao;
    private Integer quantidadePavimentos;
    private List<PavimentoResponse> pavimentos;

    public static EdificacaoResponse fromEntity(Edificacao edificacao) {
        if (edificacao == null) {
            return null;
        }
        List<PavimentoResponse> pavimentosDto = edificacao.getPavimentos() == null
                ? Collections.emptyList()
                : edificacao.getPavimentos().stream()
                        .map(PavimentoResponse::fromEntity)
                        .toList();

        return EdificacaoResponse.builder()
                .id(edificacao.getId())
                .projetoId(edificacao.getProjeto() != null ? edificacao.getProjeto().getId() : null)
                .nome(edificacao.getNome())
                .areaProjecao(edificacao.getAreaProjecao())
                .quantidadePavimentos(edificacao.getQuantidadePavimentos())
                .pavimentos(pavimentosDto)
                .build();
    }
}
