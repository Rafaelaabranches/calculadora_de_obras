package com.exemplo.obra.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Etapa 1 – DTO de Aresta para requisições REST.
 *
 * Representa uma parede (aresta) do grafo G=(V,A) da planta baixa.
 * Inclui os dados estruturais e as aberturas (porta/janela).
 */
public class ArestaRequest {

    @NotBlank(message = "O id da aresta é obrigatório.")
    private String id;

    @NotBlank(message = "O vértice de origem é obrigatório.")
    private String verticeOrigem;

    @NotBlank(message = "O vértice de destino é obrigatório.")
    private String verticeDestino;

    @NotNull(message = "O comprimento é obrigatório.")
    @DecimalMin(value = "0.0001", message = "O comprimento deve ser maior que zero.")
    private Double comprimento;

    @NotNull(message = "A espessura é obrigatória.")
    @DecimalMin(value = "0.0001", message = "A espessura deve ser maior que zero.")
    private Double espessura;

    @NotNull(message = "A altura da parede é obrigatória.")
    @DecimalMin(value = "0.0001", message = "A altura da parede deve ser maior que zero.")
    private Double alturaParede;

    // Abertura: Porta
    private boolean possuiPorta = false;
    private Double alturaPorta  = 0.0;
    private Double larguraPorta = 0.0;

    // Abertura: Janela
    private boolean possuiJanela  = false;
    private Double alturaJanela   = 0.0;
    private Double larguraJanela  = 0.0;

    // Nome do cômodo ao qual esta parede pertence (opcional)
    private String nomeCômodo;

    // ---- Getters e Setters ----

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getVerticeOrigem() { return verticeOrigem; }
    public void setVerticeOrigem(String v) { this.verticeOrigem = v; }

    public String getVerticeDestino() { return verticeDestino; }
    public void setVerticeDestino(String v) { this.verticeDestino = v; }

    public Double getComprimento() { return comprimento; }
    public void setComprimento(Double c) { this.comprimento = c; }

    public Double getEspessura() { return espessura; }
    public void setEspessura(Double e) { this.espessura = e; }

    public Double getAlturaParede() { return alturaParede; }
    public void setAlturaParede(Double a) { this.alturaParede = a; }

    public boolean isPossuiPorta() { return possuiPorta; }
    public void setPossuiPorta(boolean p) { this.possuiPorta = p; }

    public Double getAlturaPorta() { return alturaPorta; }
    public void setAlturaPorta(Double a) { this.alturaPorta = a; }

    public Double getLarguraPorta() { return larguraPorta; }
    public void setLarguraPorta(Double l) { this.larguraPorta = l; }

    public boolean isPossuiJanela() { return possuiJanela; }
    public void setPossuiJanela(boolean j) { this.possuiJanela = j; }

    public Double getAlturaJanela() { return alturaJanela; }
    public void setAlturaJanela(Double a) { this.alturaJanela = a; }

    public Double getLarguraJanela() { return larguraJanela; }
    public void setLarguraJanela(Double l) { this.larguraJanela = l; }

    public String getNomeCômodo() { return nomeCômodo; }
    public void setNomeCômodo(String n) { this.nomeCômodo = n; }
}
