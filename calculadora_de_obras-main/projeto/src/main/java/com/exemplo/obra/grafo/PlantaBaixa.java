package com.exemplo.obra.grafo;

import java.util.*;

/**
 * Etapa 1 – Modelagem da Planta Baixa como Grafo G=(V,A)
 *
 * PlantaBaixa é a representação em memória do grafo dirigido G=(V,A),
 * onde V = conjunto de vértices (pilares) e A = conjunto de arestas (paredes).
 *
 * Esta classe encapsula a estrutura de dados do grafo usando lista de adjacência,
 * permitindo navegar pelos cômodos e calcular propriedades estruturais da planta.
 */
public class PlantaBaixa {

    // Mapa de vértices do grafo (id → Vertice)
    private final Map<String, Vertice> vertices = new LinkedHashMap<>();

    // Mapa de arestas do grafo (id → Aresta)
    private final Map<String, Aresta> arestas = new LinkedHashMap<>();

    // Lista de adjacência: verticeId → lista de arestas que partem dele
    private final Map<String, List<Aresta>> adjacencia = new LinkedHashMap<>();

    // Cômodos que compõem a planta
    private final List<Comodo> comodos = new ArrayList<>();

    /**
     * Adiciona um vértice ao grafo (pilar/encontro de paredes).
     */
    public void adicionarVertice(Vertice v) {
        vertices.put(v.getId(), v);
        adjacencia.putIfAbsent(v.getId(), new ArrayList<>());
    }

    /**
     * Adiciona uma aresta ao grafo (parede entre dois vértices).
     * Atualiza automaticamente a lista de adjacência.
     */
    public void adicionarAresta(Aresta a) {
        arestas.put(a.getId(), a);
        adjacencia
                .computeIfAbsent(a.getVerticeOrigem().getId(), k -> new ArrayList<>())
                .add(a);
    }

    /**
     * Adiciona um cômodo à planta.
     */
    public void adicionarComodo(Comodo c) {
        comodos.add(c);
    }

    /**
     * Retorna todas as arestas (paredes) adjacentes a um vértice (pilar).
     */
    public List<Aresta> arestasDoVertice(String verticeId) {
        return adjacencia.getOrDefault(verticeId, Collections.emptyList());
    }

    /**
     * Calcula o comprimento total de todas as paredes da planta (perímetro do grafo).
     */
    public double comprimentoTotalParedes() {
        return arestas.values().stream()
                .mapToDouble(Aresta::getComprimento)
                .sum();
    }

    /**
     * Retorna o número de vértices (pilares) do grafo.
     */
    public int quantidadeVertices() {
        return vertices.size();
    }

    /**
     * Retorna o número de arestas (paredes) do grafo.
     */
    public int quantidadeArestas() {
        return arestas.size();
    }

    // ---- Getters ----

    public Map<String, Vertice> getVertices() { return Collections.unmodifiableMap(vertices); }
    public Map<String, Aresta> getArestas()   { return Collections.unmodifiableMap(arestas); }
    public List<Comodo> getComodos()           { return Collections.unmodifiableList(comodos); }
}
