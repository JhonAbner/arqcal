package com.arqcalc.arqcalc.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "edificacoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"projeto", "pavimentos"})
public class Edificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_id", nullable = false)
    private Projeto projeto;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "area_projecao", nullable = false, precision = 14, scale = 2)
    private BigDecimal areaProjecao;

    @Column(name = "quantidade_pavimentos", nullable = false)
    private Integer quantidadePavimentos;

    @Builder.Default
    @OneToMany(mappedBy = "edificacao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Pavimento> pavimentos = new ArrayList<>();

    public void adicionarPavimento(Pavimento pavimento) {
        if (pavimento != null) {
            this.pavimentos.add(pavimento);
            pavimento.setEdificacao(this);
        }
    }

    public void removerPavimento(Pavimento pavimento) {
        if (pavimento != null) {
            this.pavimentos.remove(pavimento);
            pavimento.setEdificacao(null);
        }
    }
}
