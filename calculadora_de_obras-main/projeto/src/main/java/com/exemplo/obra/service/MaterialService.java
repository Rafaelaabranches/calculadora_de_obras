package com.exemplo.obra.service;

import com.exemplo.obra.dto.*;
import com.exemplo.obra.grafo.Aresta;
import com.exemplo.obra.grafo.PlantaBaixa;
import com.exemplo.obra.model.CalculoConcreto;
import com.exemplo.obra.model.CalculoTijolo;
import com.exemplo.obra.repository.CalculoConcretoRepository;
import com.exemplo.obra.repository.CalculoTijoloRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Serviço principal de cálculo de materiais.
 *
 * Etapa 2 – calcularVolumeConcreto: calcula o volume total de concreto
 *           das vigas baldrame percorrendo todas as arestas do grafo.
 *
 * Etapa 3 – calcularQuantidadeTijolos: calcula a quantidade de tijolos
 *           descontando as aberturas (portas e janelas) de cada parede.
 *
 * Ambos os métodos persistem o resultado no banco de dados via ORM (JPA).
 */
@Service
public class MaterialService {

    private final PlantaBaixaService        plantaBaixaService;
    private final CalculoConcretoRepository concretoRepository;
    private final CalculoTijoloRepository   tijoloRepository;

    public MaterialService(PlantaBaixaService plantaBaixaService,
                           CalculoConcretoRepository concretoRepository,
                           CalculoTijoloRepository tijoloRepository) {
        this.plantaBaixaService  = plantaBaixaService;
        this.concretoRepository  = concretoRepository;
        this.tijoloRepository    = tijoloRepository;
    }

    // =========================================================
    // ETAPA 2 – Volume de Concreto (Viga Baldrame)
    // =========================================================

    /**
     * Calcula o volume total de concreto das vigas baldrame.
     *
     * Fórmula por aresta: Volume = Comprimento × Espessura × AlturaViga
     *
     * O cálculo percorre cada aresta (parede) do grafo G=(V,A),
     * aplica a fórmula e acumula o volume total.
     */
    @Transactional
    public ConcretoResponse calcularVolumeConcreto(ConcretoRequest request) {
        CalculoConcreto registro = executarCalculoConcreto(request);
        return new ConcretoResponse(
                registro.getVolumeTotal(),
                registro.getQuantidadeArestas(),
                "Volume de concreto calculado com sucesso."
        );
    }

    /**
     * Mesma lógica de {@link #calcularVolumeConcreto}, mas retorna a entidade
     * persistida (com o id gerado), usada pelo frontend Jakarta Faces para
     * vincular o cálculo a um Orçamento.
     */
    @Transactional
    public CalculoConcreto calcularVolumeConcretoEntidade(ConcretoRequest request) {
        return executarCalculoConcreto(request);
    }

    private CalculoConcreto executarCalculoConcreto(ConcretoRequest request) {

        // Constrói e persiste o grafo com as arestas recebidas
        PlantaBaixa planta = plantaBaixaService.construirEPersistir(request.getArestas());

        double alturaViga  = request.getAlturaViga();
        double volumeTotal = 0.0;

        // Percorre cada aresta (parede) e acumula o volume de concreto
        for (Aresta aresta : planta.getArestas().values()) {
            // Volume = Comprimento × Espessura × AlturaViga
            volumeTotal += aresta.calcularVolumeConcreto(alturaViga);
        }

        BigDecimal resultado = BigDecimal.valueOf(volumeTotal)
                .setScale(4, RoundingMode.HALF_UP);

        // Persiste o resultado do cálculo (ORM)
        CalculoConcreto registro = new CalculoConcreto();
        registro.setQuantidadeArestas(request.getArestas().size());
        registro.setAlturaViga(alturaViga);
        registro.setVolumeTotal(resultado);
        registro.setDataCalculo(LocalDateTime.now());
        return concretoRepository.save(registro);
    }

    // =========================================================
    // ETAPA 3 – Quantidade de Tijolos
    // =========================================================

    /**
     * Calcula a quantidade de tijolos necessários para as paredes.
     *
     * Para cada aresta (parede):
     *   Área bruta    = Comprimento × AlturaParede
     *   Área aberturas = (LarguraPorta × AlturaPorta) + (LarguraJanela × AlturaJanela)
     *   Área líquida  = Área bruta − Área aberturas
     *
     * Área do tijolo (face)  = LarguraTijolo × AlturaTijolo
     * Quantidade             = TETO(AreaLíquida / AreaTijolo)
     * Quantidade com perda   = TETO(Quantidade × (1 + percentualPerda / 100))
     */
    @Transactional
    public TijoloResponse calcularQuantidadeTijolos(TijoloRequest request) {
        CalculoTijolo registro = executarCalculoTijolo(request);
        return new TijoloResponse(
                registro.getAreaTotalParedes(),
                registro.getAreaLiquidaParedes(),
                registro.getAreaAberturas(),
                registro.getQuantidadeTijolos(),
                registro.getQuantidadeTijolosComPerda(),
                "Quantidade de tijolos calculada com sucesso."
        );
    }

    /**
     * Mesma lógica de {@link #calcularQuantidadeTijolos}, mas retorna a entidade
     * persistida (com o id gerado), usada pelo frontend Jakarta Faces para
     * vincular o cálculo a um Orçamento.
     */
    @Transactional
    public CalculoTijolo calcularQuantidadeTijolosEntidade(TijoloRequest request) {
        return executarCalculoTijolo(request);
    }

    private CalculoTijolo executarCalculoTijolo(TijoloRequest request) {

        // Constrói e persiste o grafo com as arestas recebidas
        PlantaBaixa planta = plantaBaixaService.construirEPersistir(request.getArestas());

        double alturaTijolo    = request.getAlturaTijolo();
        double larguraTijolo   = request.getLarguraTijolo();
        double percentualPerda = request.getPercentualPerda();

        double areaTotalParedes = 0.0;
        double areaAberturas    = 0.0;

        // Percorre cada aresta (parede) do grafo
        for (Aresta aresta : planta.getArestas().values()) {
            areaTotalParedes += aresta.calcularAreaBruta();
            areaAberturas    += aresta.calcularAreaAberturas();
        }

        double areaLiquida = areaTotalParedes - areaAberturas;
        double areaTijolo  = larguraTijolo * alturaTijolo;

        // Quantidade sem perda (arredondamento para cima)
        int quantidadeTijolos = (int) Math.ceil(areaLiquida / areaTijolo);

        // Quantidade com fator de perda aplicado
        double fatorPerda = 1.0 + (percentualPerda / 100.0);
        int quantidadeTijolosComPerda = (int) Math.ceil(quantidadeTijolos * fatorPerda);

        BigDecimal bdTotal    = BigDecimal.valueOf(areaTotalParedes).setScale(4, RoundingMode.HALF_UP);
        BigDecimal bdAberturas = BigDecimal.valueOf(areaAberturas).setScale(4, RoundingMode.HALF_UP);
        BigDecimal bdLiquida  = BigDecimal.valueOf(areaLiquida).setScale(4, RoundingMode.HALF_UP);

        // Persiste o resultado do cálculo (ORM)
        CalculoTijolo registro = new CalculoTijolo();
        registro.setQuantidadeArestas(request.getArestas().size());
        registro.setAlturaTijolo(alturaTijolo);
        registro.setLarguraTijolo(larguraTijolo);
        registro.setPercentualPerda(percentualPerda);
        registro.setAreaTotalParedes(bdTotal);
        registro.setAreaAberturas(bdAberturas);
        registro.setAreaLiquidaParedes(bdLiquida);
        registro.setQuantidadeTijolos(quantidadeTijolos);
        registro.setQuantidadeTijolosComPerda(quantidadeTijolosComPerda);
        registro.setDataCalculo(LocalDateTime.now());
        return tijoloRepository.save(registro);
    }
}
