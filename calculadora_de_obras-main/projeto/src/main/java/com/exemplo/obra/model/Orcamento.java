package com.exemplo.obra.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Etapa 1 (continuação) – Persistência do Orçamento.
 *
 * Entidade JPA que representa a "ficha" de um orçamento solicitado pelo
 * usuário a partir da tela de submissão (frontend Jakarta Faces).
 *
 * Cada orçamento referencia o cálculo de material que o originou
 * (concreto ou tijolos), guardando o identificador do registro de
 * cálculo correspondente (CalculoConcreto/CalculoTijolo).
 *
 * Permite buscar orçamentos por:
 *   - número do orçamento (identificador único legível, ex.: ORC-20260630-0001)
 *   - nome do usuário solicitante
 */
@Entity
@Table(name = "orcamento")
public class Orcamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identificador único e legível do orçamento, usado para consulta. */
    @Column(nullable = false, unique = true, length = 40)
    private String numeroOrcamento;

    /** Nome do usuário/cliente que solicitou o orçamento. */
    @Column(nullable = false)
    private String nomeUsuario;

    /** Tipo de cálculo realizado: CONCRETO ou TIJOLO. */
    @Column(nullable = false, length = 20)
    private String tipoCalculo;

    /** Quantidade de paredes (arestas) informadas na planta baixa. */
    @Column(nullable = false)
    private int quantidadeParedes;

    /** Resumo textual do resultado do cálculo, exibido na consulta. */
    @Column(nullable = false, length = 2000)
    private String resumoResultado;

    /** Momento em que o orçamento foi criado. */
    @Column(nullable = false)
    private LocalDateTime dataCriacao;

    /** Referência ao registro de cálculo de concreto (pode ser nulo). */
    private Long calculoConcretoId;

    /** Referência ao registro de cálculo de tijolos (pode ser nulo). */
    private Long calculoTijoloId;

    public Orcamento() {}

    // ---- Getters e Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroOrcamento() { return numeroOrcamento; }
    public void setNumeroOrcamento(String numeroOrcamento) { this.numeroOrcamento = numeroOrcamento; }

    public String getNomeUsuario() { return nomeUsuario; }
    public void setNomeUsuario(String nomeUsuario) { this.nomeUsuario = nomeUsuario; }

    public String getTipoCalculo() { return tipoCalculo; }
    public void setTipoCalculo(String tipoCalculo) { this.tipoCalculo = tipoCalculo; }

    public int getQuantidadeParedes() { return quantidadeParedes; }
    public void setQuantidadeParedes(int quantidadeParedes) { this.quantidadeParedes = quantidadeParedes; }

    public String getResumoResultado() { return resumoResultado; }
    public void setResumoResultado(String resumoResultado) { this.resumoResultado = resumoResultado; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(LocalDateTime dataCriacao) { this.dataCriacao = dataCriacao; }

    public Long getCalculoConcretoId() { return calculoConcretoId; }
    public void setCalculoConcretoId(Long calculoConcretoId) { this.calculoConcretoId = calculoConcretoId; }

    public Long getCalculoTijoloId() { return calculoTijoloId; }
    public void setCalculoTijoloId(Long calculoTijoloId) { this.calculoTijoloId = calculoTijoloId; }
}
