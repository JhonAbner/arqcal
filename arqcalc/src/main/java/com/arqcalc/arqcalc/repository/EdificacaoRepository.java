package com.arqcalc.arqcalc.repository;

import com.arqcalc.arqcalc.model.Edificacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EdificacaoRepository extends JpaRepository<Edificacao, Long> {

    List<Edificacao> findByProjetoId(Long projetoId);

    List<Edificacao> findByProjetoIdOrderByIdAsc(Long projetoId);
}
