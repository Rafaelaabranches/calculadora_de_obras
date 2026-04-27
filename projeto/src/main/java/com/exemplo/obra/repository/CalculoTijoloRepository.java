package com.exemplo.obra.repository;

import com.exemplo.obra.model.CalculoTijolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório JPA para CalculoTijolo.
 * Oferece consultas de histórico de cálculos de tijolos.
 */
@Repository
public interface CalculoTijoloRepository extends JpaRepository<CalculoTijolo, Long> {
    List<CalculoTijolo> findAllByOrderByDataCalculoDesc();
}
