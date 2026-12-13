package com.arqcalc.arqcalc.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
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
public class EdificacaoRequest {

    @NotBlank(message = "O nome da edificação é obrigatório")
    @Size(max = 150, message = "O nome da edificação deve ter no máximo 150 caracteres")
    private String nome;

    @NotNull(message = "A área de projeção é obrigatória")
    @DecimalMin(value = "0.00", message = "A área de projeção não pode ser negativa")
    private BigDecimal areaProjecao;

    @NotNull(message = "A quantidade de pavimentos é obrigatória")
    @Min(value = 0, message = "A quantidade de pavimentos não pode ser negativa")
    private Integer quantidadePavimentos;
}
