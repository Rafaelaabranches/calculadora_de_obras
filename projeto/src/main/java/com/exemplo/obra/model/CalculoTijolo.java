package com.exemplo.obra.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Etapa 3 – Persistência do Cálculo de Quantidade de Tijolos.
 *
 * Entidade JPA que registra o histórico de cada cálculo de tijolos,
 * armazenando áreas brutas, líquidas, aberturas e quantidades finais.
 */
@Entity
@Table(name = "calculo_tijolo")
public class CalculoTijolo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int quantidadeArestas;

    /** Dimensões do tijolo (metros) */
    @Column(nullable = false)
    private Double alturaTijolo;

    @Column(nullable = false)
    private Double larguraTijolo;

    /** Percentual de perda no corte/assentamento (ex: 10.0 = 10%) */
    @Column(nullable = false)
    private Double percentualPerda;

    /** Área total bruta das paredes (m²) */
    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal areaTotalParedes;

    /** Área total das aberturas (portas + janelas) (m²) */
    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal areaAberturas;

    /** Área líquida a ser preenchida com tijolos (m²) */
    @Column(nullable = false, precision = 15, scale = 4)
    private BigDecimal areaLiquidaParedes;

    /** Quantidade de tijolos sem fator de perda */
    @Column(nullable = false)
    private int quantidadeTijolos;

    /** Quantidade de tijolos com fator de perda aplicado */
    @Column(nullable = false)
    private int quantidadeTijolosComPerda;

    @Column(nullable = false)
    private LocalDateTime dataCalculo;

    public CalculoTijolo() {}

    // ---- Getters e Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getQuantidadeArestas() { return quantidadeArestas; }
    public void setQuantidadeArestas(int q) { this.quantidadeArestas = q; }

    public Double getAlturaTijolo() { return alturaTijolo; }
    public void setAlturaTijolo(Double a) { this.alturaTijolo = a; }

    public Double getLarguraTijolo() { return larguraTijolo; }
    public void setLarguraTijolo(Double l) { this.larguraTijolo = l; }

    public Double getPercentualPerda() { return percentualPerda; }
    public void setPercentualPerda(Double p) { this.percentualPerda = p; }

    public BigDecimal getAreaTotalParedes() { return areaTotalParedes; }
    public void setAreaTotalParedes(BigDecimal a) { this.areaTotalParedes = a; }

    public BigDecimal getAreaAberturas() { return areaAberturas; }
    public void setAreaAberturas(BigDecimal a) { this.areaAberturas = a; }

    public BigDecimal getAreaLiquidaParedes() { return areaLiquidaParedes; }
    public void setAreaLiquidaParedes(BigDecimal a) { this.areaLiquidaParedes = a; }

    public int getQuantidadeTijolos() { return quantidadeTijolos; }
    public void setQuantidadeTijolos(int q) { this.quantidadeTijolos = q; }

    public int getQuantidadeTijolosComPerda() { return quantidadeTijolosComPerda; }
    public void setQuantidadeTijolosComPerda(int q) { this.quantidadeTijolosComPerda = q; }

    public LocalDateTime getDataCalculo() { return dataCalculo; }
    public void setDataCalculo(LocalDateTime d) { this.dataCalculo = d; }
}
