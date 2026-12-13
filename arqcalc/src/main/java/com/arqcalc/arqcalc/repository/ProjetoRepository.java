package com.arqcalc.arqcalc.repository;

import com.arqcalc.arqcalc.model.Projeto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjetoRepository extends JpaRepository<Projeto, Long> {

    List<Projeto> findByNomeContainingIgnoreCaseOrClienteContainingIgnoreCase(String nome, String cliente);

    List<Projeto> findByNomeContainingIgnoreCaseOrClienteContainingIgnoreCaseOrderByDataCriacaoDesc(String nome, String cliente);

    long countByStatus(String status);

    long countByStatusIgnoreCase(String status);

    List<Projeto> findAllByOrderByDataCriacaoDesc();
}
