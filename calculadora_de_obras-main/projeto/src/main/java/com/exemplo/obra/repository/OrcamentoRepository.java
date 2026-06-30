package com.exemplo.obra.repository;

import com.exemplo.obra.model.Orcamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório JPA para Orcamento.
 *
 * Oferece as buscas exigidas pela Etapa 1 (continuação) – Passo 2:
 * localizar orçamentos por número do orçamento ou por nome do usuário.
 */
@Repository
public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {

    Optional<Orcamento> findByNumeroOrcamento(String numeroOrcamento);

    List<Orcamento> findByNomeUsuarioContainingIgnoreCaseOrderByDataCriacaoDesc(String nomeUsuario);

    List<Orcamento> findAllByOrderByDataCriacaoDesc();
}
