package com.arqcalc.arqcalc.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PavimentoRequest {

    @NotBlank(message = "O nome do pavimento é obrigatório")
    @Size(max = 150, message = "O nome do pavimento deve ter no máximo 150 caracteres")
    private String nome;

    @NotNull(message = "A área construída é obrigatória")
    @DecimalMin(value = "0.00", message = "A área construída não pode ser negativa")
    private BigDecimal areaConstruida;
}
