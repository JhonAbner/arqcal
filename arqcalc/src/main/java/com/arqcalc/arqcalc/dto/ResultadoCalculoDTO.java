package com.arqcalc.arqcalc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultadoCalculoDTO {

    private BigDecimal areaTerreno;
    private BigDecimal areaPermeavel;
    private BigDecimal areaProjecaoTotal;
    private BigDecimal areaConstruidaTotal;
    private BigDecimal areaComputavel;
    private BigDecimal taxaOcupacao;
    private BigDecimal taxaPermeabilidade;
    private BigDecimal coeficienteAproveitamento;
}
