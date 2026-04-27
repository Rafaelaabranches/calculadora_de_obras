package com.exemplo.obra.dto;

import java.math.BigDecimal;

/**
 * Etapa 3 – DTO de saída do cálculo de quantidade de tijolos.
 *
 * Retorna áreas (total, aberturas, líquida), a quantidade bruta
 * de tijolos e a quantidade com o fator de perda aplicado.
 */
public class TijoloResponse {

    private BigDecimal areaTotalParedes;
    private BigDecimal areaAberturas;
    private BigDecimal areaLiquidaParedes;
    private int quantidadeTijolos;
    private int quantidadeTijolosComPerda;
    private String mensagem;

    public TijoloResponse() {}

    public TijoloResponse(BigDecimal areaTotalParedes,
                          BigDecimal areaLiquidaParedes,
                          BigDecimal areaAberturas,
                          int quantidadeTijolos,
                          int quantidadeTijolosComPerda,
                          String mensagem) {
        this.areaTotalParedes       = areaTotalParedes;
        this.areaLiquidaParedes     = areaLiquidaParedes;
        this.areaAberturas          = areaAberturas;
        this.quantidadeTijolos      = quantidadeTijolos;
        this.quantidadeTijolosComPerda = quantidadeTijolosComPerda;
        this.mensagem               = mensagem;
    }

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

    public String getMensagem() { return mensagem; }
    public void setMensagem(String m) { this.mensagem = m; }
}
