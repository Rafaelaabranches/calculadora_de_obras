package com.exemplo.obra.repository;

import com.exemplo.obra.model.CalculoConcreto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório JPA para CalculoConcreto.
 * Oferece consultas de histórico de cálculos de concreto.
 */
@Repository
public interface CalculoConcretoRepository extends JpaRepository<CalculoConcreto, Long> {
    List<CalculoConcreto> findAllByOrderByDataCalculoDesc();
}
