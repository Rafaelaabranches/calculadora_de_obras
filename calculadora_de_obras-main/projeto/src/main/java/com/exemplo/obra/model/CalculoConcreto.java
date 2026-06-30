package com.exemplo.obra.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Etapa 2 – Persistência do Cálculo de Volume de Concreto (Viga Baldrame).
 *
 * Entidade JPA que registra o histórico de cada cálculo realizado,
 * permitindo rastreabilidade e auditoria dos orçamentos gerados.
 */
@Entity
@Table(name = "calculo_concreto")
public class CalculoConcreto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Quantidade de arestas (paredes) processadas no cálculo */
    @Column(nullable = false)
    private int quantidadeArestas;

    /** Altura da viga baldrame informada pelo usuário (metros) */
    @Column(nullable = false)
    private Double alturaViga;

    /** Volume total de concreto necessário (m³) */
    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal volumeTotal;

    /** Momento em que o cálculo foi realizado */
    @Column(nullable = false)
    private LocalDateTime dataCalculo;

    public CalculoConcreto() {}

    // ---- Getters e Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getQuantidadeArestas() { return quantidadeArestas; }
    public void setQuantidadeArestas(int quantidadeArestas) { this.quantidadeArestas = quantidadeArestas; }

    public Double getAlturaViga() { return alturaViga; }
    public void setAlturaViga(Double alturaViga) { this.alturaViga = alturaViga; }

    public BigDecimal getVolumeTotal() { return volumeTotal; }
    public void setVolumeTotal(BigDecimal volumeTotal) { this.volumeTotal = volumeTotal; }

    public LocalDateTime getDataCalculo() { return dataCalculo; }
    public void setDataCalculo(LocalDateTime dataCalculo) { this.dataCalculo = dataCalculo; }
}
