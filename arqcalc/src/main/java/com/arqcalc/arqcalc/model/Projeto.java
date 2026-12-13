package com.arqcalc.arqcalc.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projetos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"terreno", "edificacoes"})
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "cliente", length = 150)
    private String cliente;

    @Column(name = "tipo", length = 100)
    private String tipo;

    @Column(name = "endereco", length = 255)
    private String endereco;

    @Column(name = "descricao", length = 1000)
    private String descricao;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @OneToOne(mappedBy = "projeto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Terreno terreno;

    @Builder.Default
    @OneToMany(mappedBy = "projeto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Edificacao> edificacoes = new ArrayList<>();

    @PrePersist
    protected void aoCriar() {
        if (this.dataCriacao == null) {
            this.dataCriacao = LocalDateTime.now();
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "EM_ANDAMENTO";
        }
    }

    public void definirTerreno(Terreno terreno) {
        this.terreno = terreno;
        if (terreno != null) {
            terreno.setProjeto(this);
        }
    }

    public void adicionarEdificacao(Edificacao edificacao) {
        if (edificacao != null) {
            this.edificacoes.add(edificacao);
            edificacao.setProjeto(this);
        }
    }

    public void removerEdificacao(Edificacao edificacao) {
        if (edificacao != null) {
            this.edificacoes.remove(edificacao);
            edificacao.setProjeto(null);
        }
    }
}
