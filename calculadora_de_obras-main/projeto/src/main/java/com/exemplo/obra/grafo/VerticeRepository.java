package com.exemplo.obra.grafo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório JPA para persistência dos Vértices (pilares) do grafo.
 * Spring Data JPA gera automaticamente todas as operações CRUD.
 */
@Repository
public interface VerticeRepository extends JpaRepository<Vertice, String> {
}
