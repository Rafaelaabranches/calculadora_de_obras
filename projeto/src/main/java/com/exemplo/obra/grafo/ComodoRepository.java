package com.exemplo.obra.grafo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositório JPA para persistência dos Cômodos.
 */
@Repository
public interface ComodoRepository extends JpaRepository<Comodo, Long> {
    Optional<Comodo> findByNome(String nome);
}
