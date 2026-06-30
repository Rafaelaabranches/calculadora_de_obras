package com.exemplo.obra.grafo;

import jakarta.persistence.*;

/**
 * Etapa 1 – Modelagem da Planta Baixa como Grafo G=(V,A)
 *
 * Aresta representa uma parede que conecta dois vértices (pilares).
 * Possui espessura, comprimento e altura, podendo conter porta e/ou janela.
 * As arestas compartilhadas entre cômodos são identificadas pelo mesmo id.
 *
 * Exemplo: a12, a23, a34 na Fig.1 do enunciado.
 */
@Entity
@Table(name = "aresta")
public class Aresta {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    // Vértice de origem (pilar de início da parede)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vertice_origem_id", nullable = false)
    private Vertice verticeOrigem;

    // Vértice de destino (pilar de fim da parede)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vertice_destino_id", nullable = false)
    private Vertice verticeDestino;

    @Column(nullable = false)
    private Double comprimento;

    @Column(nullable = false)
    private Double espessura;

    @Column(nullable = false)
    private Double alturaParede;

    // Abertura: Porta
    @Column(nullable = false)
    private boolean possuiPorta = false;

    private Double alturaPorta = 0.0;
    private Double larguraPorta = 0.0;

    // Abertura: Janela
    @Column(nullable = false)
    private boolean possuiJanela = false;

    private Double alturaJanela = 0.0;
    private Double larguraJanela = 0.0;

    // Referência ao cômodo (pode ser nulo para paredes externas)
    private String nomeCômodo;

    public Aresta() {}

    // ---- Getters e Setters ----

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Vertice getVerticeOrigem() { return verticeOrigem; }
    public void setVerticeOrigem(Vertice verticeOrigem) { this.verticeOrigem = verticeOrigem; }

    public Vertice getVerticeDestino() { return verticeDestino; }
    public void setVerticeDestino(Vertice verticeDestino) { this.verticeDestino = verticeDestino; }

    public Double getComprimento() { return comprimento; }
    public void setComprimento(Double comprimento) { this.comprimento = comprimento; }

    public Double getEspessura() { return espessura; }
    public void setEspessura(Double espessura) { this.espessura = espessura; }

    public Double getAlturaParede() { return alturaParede; }
    public void setAlturaParede(Double alturaParede) { this.alturaParede = alturaParede; }

    public boolean isPossuiPorta() { return possuiPorta; }
    public void setPossuiPorta(boolean possuiPorta) { this.possuiPorta = possuiPorta; }

    public Double getAlturaPorta() { return alturaPorta; }
    public void setAlturaPorta(Double alturaPorta) { this.alturaPorta = alturaPorta; }

    public Double getLarguraPorta() { return larguraPorta; }
    public void setLarguraPorta(Double larguraPorta) { this.larguraPorta = larguraPorta; }

    public boolean isPossuiJanela() { return possuiJanela; }
    public void setPossuiJanela(boolean possuiJanela) { this.possuiJanela = possuiJanela; }

    public Double getAlturaJanela() { return alturaJanela; }
    public void setAlturaJanela(Double alturaJanela) { this.alturaJanela = alturaJanela; }

    public Double getLarguraJanela() { return larguraJanela; }
    public void setLarguraJanela(Double larguraJanela) { this.larguraJanela = larguraJanela; }

    public String getNomeCômodo() { return nomeCômodo; }
    public void setNomeCômodo(String nomeCômodo) { this.nomeCômodo = nomeCômodo; }

    /**
     * Calcula a área bruta desta parede (sem descontar aberturas).
     * Usado na Etapa 3 – cálculo de tijolos.
     */
    public double calcularAreaBruta() {
        return comprimento * alturaParede;
    }

    /**
     * Calcula a área das aberturas (porta + janela) desta parede.
     */
    public double calcularAreaAberturas() {
        double area = 0.0;
        if (possuiPorta) area += larguraPorta * alturaPorta;
        if (possuiJanela) area += larguraJanela * alturaJanela;
        return area;
    }

    /**
     * Calcula a área líquida (descontando aberturas).
     * Usada para o cálculo de tijolos.
     */
    public double calcularAreaLiquida() {
        return calcularAreaBruta() - calcularAreaAberturas();
    }

    /**
     * Calcula o volume de concreto da viga baldrame nesta parede.
     * Fórmula: Comprimento × Espessura × AlturaViga
     * (Etapa 2)
     */
    public double calcularVolumeConcreto(double alturaViga) {
        return comprimento * espessura * alturaViga;
    }
}
