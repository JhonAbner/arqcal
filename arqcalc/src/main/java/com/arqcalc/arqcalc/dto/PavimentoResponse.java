package com.arqcalc.arqcalc.dto;

import com.arqcalc.arqcalc.model.Pavimento;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PavimentoResponse {

    private Long id;
    private Long edificacaoId;
    private String nome;
    private BigDecimal areaConstruida;

    public static PavimentoResponse fromEntity(Pavimento pavimento) {
        if (pavimento == null) {
            return null;
        }
        return PavimentoResponse.builder()
                .id(pavimento.getId())
                .edificacaoId(pavimento.getEdificacao() != null ? pavimento.getEdificacao().getId() : null)
                .nome(pavimento.getNome())
                .areaConstruida(pavimento.getAreaConstruida())
                .build();
    }
}
