package com.arqcalc.arqcalc.dto;

import com.arqcalc.arqcalc.model.Projeto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjetoResponse {

    private Long id;
    private String nome;
    private String cliente;
    private String tipo;
    private String endereco;
    private String descricao;
    private String status;
    private LocalDateTime dataCriacao;
    private TerrenoResponse terreno;
    private List<EdificacaoResponse> edificacoes;

    public static ProjetoResponse fromEntity(Projeto projeto) {
        if (projeto == null) {
            return null;
        }
        List<EdificacaoResponse> edificacoesDto = projeto.getEdificacoes() == null
                ? Collections.emptyList()
                : projeto.getEdificacoes().stream()
                        .map(EdificacaoResponse::fromEntity)
                        .toList();

        return ProjetoResponse.builder()
                .id(projeto.getId())
                .nome(projeto.getNome())
                .cliente(projeto.getCliente())
                .tipo(projeto.getTipo())
                .endereco(projeto.getEndereco())
                .descricao(projeto.getDescricao())
                .status(projeto.getStatus())
                .dataCriacao(projeto.getDataCriacao())
                .terreno(TerrenoResponse.fromEntity(projeto.getTerreno()))
                .edificacoes(edificacoesDto)
                .build();
    }
}
