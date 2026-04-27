package com.exemplo.obra.grafo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório JPA para persistência das Arestas (paredes) do grafo.
 * Spring Data JPA gera automaticamente todas as operações CRUD.
 */
@Repository
public interface ArestaRepository extends JpaRepository<Aresta, String> {
    List<Aresta> findByNomeCômodo(String nomeCômodo);
}
