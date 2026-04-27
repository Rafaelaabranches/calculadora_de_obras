package com.exemplo.obra.service;

import com.exemplo.obra.dto.ArestaRequest;
import com.exemplo.obra.grafo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Etapa 1 – Serviço de construção e persistência do Grafo G=(V,A).
 *
 * Converte a lista de ArestaRequests recebida via REST em entidades
 * do grafo (Vertice + Aresta), persiste no banco via JPA e monta
 * a estrutura PlantaBaixa em memória para uso nos cálculos.
 */
@Service
public class PlantaBaixaService {

    private final VerticeRepository verticeRepository;
    private final ArestaRepository  arestaRepository;

    public PlantaBaixaService(VerticeRepository verticeRepository,
                               ArestaRepository arestaRepository) {
        this.verticeRepository = verticeRepository;
        this.arestaRepository  = arestaRepository;
    }

    /**
     * Constrói a PlantaBaixa (grafo em memória) a partir da lista de arestas,
     * salvando vértices e arestas no banco de dados (ORM).
     */
    @Transactional
    public PlantaBaixa construirEPersistir(List<ArestaRequest> arestasRequest) {
        PlantaBaixa planta = new PlantaBaixa();

        for (ArestaRequest req : arestasRequest) {

            // 1. Obter ou criar vértice de origem
            Vertice origem = verticeRepository
                    .findById(req.getVerticeOrigem())
                    .orElseGet(() -> {
                        Vertice v = new Vertice(req.getVerticeOrigem(), req.getVerticeOrigem());
                        return verticeRepository.save(v);
                    });

            // 2. Obter ou criar vértice de destino
            Vertice destino = verticeRepository
                    .findById(req.getVerticeDestino())
                    .orElseGet(() -> {
                        Vertice v = new Vertice(req.getVerticeDestino(), req.getVerticeDestino());
                        return verticeRepository.save(v);
                    });

            // 3. Criar a aresta (parede) e persistir
            Aresta aresta = new Aresta();
            aresta.setId(req.getId());
            aresta.setVerticeOrigem(origem);
            aresta.setVerticeDestino(destino);
            aresta.setComprimento(req.getComprimento());
            aresta.setEspessura(req.getEspessura());
            aresta.setAlturaParede(req.getAlturaParede());
            aresta.setPossuiPorta(req.isPossuiPorta());
            aresta.setAlturaPorta(req.getAlturaPorta() != null ? req.getAlturaPorta() : 0.0);
            aresta.setLarguraPorta(req.getLarguraPorta() != null ? req.getLarguraPorta() : 0.0);
            aresta.setPossuiJanela(req.isPossuiJanela());
            aresta.setAlturaJanela(req.getAlturaJanela() != null ? req.getAlturaJanela() : 0.0);
            aresta.setLarguraJanela(req.getLarguraJanela() != null ? req.getLarguraJanela() : 0.0);
            aresta.setNomeCômodo(req.getNomeCômodo());

            // Salva ou atualiza (upsert) a aresta
            arestaRepository.save(aresta);

            // 4. Adiciona ao grafo em memória
            planta.adicionarVertice(origem);
            planta.adicionarVertice(destino);
            planta.adicionarAresta(aresta);
        }

        return planta;
    }
}
