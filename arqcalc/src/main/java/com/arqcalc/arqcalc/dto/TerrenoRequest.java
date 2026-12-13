package com.arqcalc.arqcalc.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TerrenoRequest {

    @NotNull(message = "A largura do terreno é obrigatória")
    @DecimalMin(value = "0.01", message = "A largura do terreno deve ser maior que zero")
    private BigDecimal largura;

    @NotNull(message = "O comprimento do terreno é obrigatório")
    @DecimalMin(value = "0.01", message = "O comprimento do terreno deve ser maior que zero")
    private BigDecimal comprimento;

    @NotNull(message = "A área permeável é obrigatória")
    @DecimalMin(value = "0.00", message = "A área permeável não pode ser negativa")
    private BigDecimal areaPermeavel;
}
