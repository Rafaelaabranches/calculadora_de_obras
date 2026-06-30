package com.exemplo.obra.dto;

import java.math.BigDecimal;

/**
 * Etapa 2 – DTO de saída do cálculo de volume de concreto (Viga Baldrame).
 *
 * Retorna o volume total em m³, quantidade de arestas processadas
 * e uma mensagem descritiva do resultado.
 */
public class ConcretoResponse {

    private BigDecimal volumeTotal;
    private int quantidadeArestasProcessadas;
    private String mensagem;

    public ConcretoResponse() {}

    public ConcretoResponse(BigDecimal volumeTotal, int quantidadeArestasProcessadas, String mensagem) {
        this.volumeTotal = volumeTotal;
        this.quantidadeArestasProcessadas = quantidadeArestasProcessadas;
        this.mensagem = mensagem;
    }

    public BigDecimal getVolumeTotal() { return volumeTotal; }
    public void setVolumeTotal(BigDecimal v) { this.volumeTotal = v; }

    public int getQuantidadeArestasProcessadas() { return quantidadeArestasProcessadas; }
    public void setQuantidadeArestasProcessadas(int q) { this.quantidadeArestasProcessadas = q; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String m) { this.mensagem = m; }
}
