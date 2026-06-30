package com.exemplo.obra.web;

import java.io.Serializable;

/**
 * Objeto de apoio (não é entidade JPA) usado pela tela Jakarta Faces para
 * representar, em memória, uma linha de "parede" digitada pelo usuário na
 * tabela dinâmica da planta da casa. É convertido para {@code ArestaRequest}
 * no momento de calcular/salvar o orçamento.
 */
public class ParedeForm implements Serializable {

    private String id;
    private String verticeOrigem;
    private String verticeDestino;
    private Double comprimento;
    private Double espessura;
    private Double alturaParede;

    private boolean possuiPorta;
    private Double larguraPorta = 0.0;
    private Double alturaPorta = 0.0;

    private boolean possuiJanela;
    private Double larguraJanela = 0.0;
    private Double alturaJanela = 0.0;

    public ParedeForm() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getVerticeOrigem() { return verticeOrigem; }
    public void setVerticeOrigem(String verticeOrigem) { this.verticeOrigem = verticeOrigem; }

    public String getVerticeDestino() { return verticeDestino; }
    public void setVerticeDestino(String verticeDestino) { this.verticeDestino = verticeDestino; }

    public Double getComprimento() { return comprimento; }
    public void setComprimento(Double comprimento) { this.comprimento = comprimento; }

    public Double getEspessura() { return espessura; }
    public void setEspessura(Double espessura) { this.espessura = espessura; }

    public Double getAlturaParede() { return alturaParede; }
    public void setAlturaParede(Double alturaParede) { this.alturaParede = alturaParede; }

    public boolean isPossuiPorta() { return possuiPorta; }
    public void setPossuiPorta(boolean possuiPorta) { this.possuiPorta = possuiPorta; }

    public Double getLarguraPorta() { return larguraPorta; }
    public void setLarguraPorta(Double larguraPorta) { this.larguraPorta = larguraPorta; }

    public Double getAlturaPorta() { return alturaPorta; }
    public void setAlturaPorta(Double alturaPorta) { this.alturaPorta = alturaPorta; }

    public boolean isPossuiJanela() { return possuiJanela; }
    public void setPossuiJanela(boolean possuiJanela) { this.possuiJanela = possuiJanela; }

    public Double getLarguraJanela() { return larguraJanela; }
    public void setLarguraJanela(Double larguraJanela) { this.larguraJanela = larguraJanela; }

    public Double getAlturaJanela() { return alturaJanela; }
    public void setAlturaJanela(Double alturaJanela) { this.alturaJanela = alturaJanela; }
}
