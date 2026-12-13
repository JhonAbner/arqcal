package com.arqcalc.arqcalc.repository;

import com.arqcalc.arqcalc.model.Terreno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TerrenoRepository extends JpaRepository<Terreno, Long> {

    Optional<Terreno> findByProjetoId(Long projetoId);

    boolean existsByProjetoId(Long projetoId);
}
