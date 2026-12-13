package com.arqcalc.arqcalc.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjetoRequest {

    @NotBlank(message = "O nome do projeto é obrigatório")
    @Size(max = 150, message = "O nome do projeto deve ter no máximo 150 caracteres")
    private String nome;

    @Size(max = 150, message = "O nome do cliente deve ter no máximo 150 caracteres")
    private String cliente;

    @Size(max = 100, message = "O tipo do projeto deve ter no máximo 100 caracteres")
    private String tipo;

    @Size(max = 255, message = "O endereço deve ter no máximo 255 caracteres")
    private String endereco;

    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
    private String descricao;

    @Size(max = 50, message = "O status deve ter no máximo 50 caracteres")
    private String status;
}
