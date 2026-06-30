package com.exemplo.obra.grafo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Etapa 1 – Modelagem da Planta Baixa como Grafo G=(V,A)
 *
 * Vertice representa o encontro de paredes (pilar estrutural).
 * Cada vértice é um nó do grafo e possui um identificador único.
 * Exemplo: V1, V2, V3 na Fig.1 do enunciado.
 */
@Entity
@Table(name = "vertice")
public class Vertice {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    @Column(nullable = false)
    private String nome;

    // Um vértice pode ser origem de várias arestas (paredes)
    @OneToMany(mappedBy = "verticeOrigem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Aresta> arestasOrigem = new ArrayList<>();

    // Um vértice pode ser destino de várias arestas (paredes)
    @OneToMany(mappedBy = "verticeDestino", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Aresta> arestasDestino = new ArrayList<>();

    public Vertice() {}

    public Vertice(String id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public List<Aresta> getArestasOrigem() { return arestasOrigem; }
    public void setArestasOrigem(List<Aresta> arestasOrigem) { this.arestasOrigem = arestasOrigem; }

    public List<Aresta> getArestasDestino() { return arestasDestino; }
    public void setArestasDestino(List<Aresta> arestasDestino) { this.arestasDestino = arestasDestino; }
}
