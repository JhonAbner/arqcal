package com.arqcalc.arqcalc.repository;

import com.arqcalc.arqcalc.model.Pavimento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PavimentoRepository extends JpaRepository<Pavimento, Long> {

    List<Pavimento> findByEdificacaoId(Long edificacaoId);

    List<Pavimento> findByEdificacaoIdOrderByIdAsc(Long edificacaoId);
}
