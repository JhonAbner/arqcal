package com.arqcalc.arqcalc.dto;

import com.arqcalc.arqcalc.model.Terreno;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TerrenoResponse {

    private Long id;
    private Long projetoId;
    private BigDecimal largura;
    private BigDecimal comprimento;
    private BigDecimal areaTotal;
    private BigDecimal areaPermeavel;

    public static TerrenoResponse fromEntity(Terreno terreno) {
        if (terreno == null) {
            return null;
        }
        return TerrenoResponse.builder()
                .id(terreno.getId())
                .projetoId(terreno.getProjeto() != null ? terreno.getProjeto().getId() : null)
                .largura(terreno.getLargura())
                .comprimento(terreno.getComprimento())
                .areaTotal(terreno.getAreaTotal())
                .areaPermeavel(terreno.getAreaPermeavel())
                .build();
    }
}
