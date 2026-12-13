package com.arqcalc.arqcalc.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Entity
@Table(name = "terrenos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "projeto")
public class Terreno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projeto_id", nullable = false, unique = true)
    private Projeto projeto;

    @Column(name = "largura", nullable = false, precision = 12, scale = 2)
    private BigDecimal largura;

    @Column(name = "comprimento", nullable = false, precision = 12, scale = 2)
    private BigDecimal comprimento;

    @Column(name = "area_total", nullable = false, precision = 14, scale = 2)
    private BigDecimal areaTotal;

    @Column(name = "area_permeavel", nullable = false, precision = 14, scale = 2)
    private BigDecimal areaPermeavel;
}
