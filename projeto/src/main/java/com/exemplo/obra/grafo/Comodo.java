package com.exemplo.obra.grafo;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Etapa 1 – Modelagem da Planta Baixa
 *
 * Cômodo representa um espaço fechado da planta, identificado por nome,
 * largura, comprimento e altura. Um cômodo é delimitado por paredes (Arestas),
 * que podem ser compartilhadas entre cômodos adjacentes.
 *
 * Exemplos: Sala, Cozinha, Quarto, Banheiro, Escritório (Fig.1 do enunciado).
 */
@Entity
@Table(name = "comodo")
public class Comodo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private Double largura;

    @Column(nullable = false)
    private Double comprimento;

    @Column(nullable = false)
    private Double altura;

    // Paredes que delimitam este cômodo (podem ser compartilhadas)
    @ElementCollection
    @CollectionTable(name = "comodo_arestas", joinColumns = @JoinColumn(name = "comodo_id"))
    @Column(name = "aresta_id")
    private List<String> arestasIds = new ArrayList<>();

    public Comodo() {}

    public Comodo(String nome, Double largura, Double comprimento, Double altura) {
        this.nome = nome;
        this.largura = largura;
        this.comprimento = comprimento;
        this.altura = altura;
    }

    /** Área do piso do cômodo em m² */
    public double calcularArea() {
        return largura * comprimento;
    }

    /** Volume interno do cômodo em m³ */
    public double calcularVolume() {
        return largura * comprimento * altura;
    }

    // ---- Getters e Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getLargura() { return largura; }
    public void setLargura(Double largura) { this.largura = largura; }

    public Double getComprimento() { return comprimento; }
    public void setComprimento(Double comprimento) { this.comprimento = comprimento; }

    public Double getAltura() { return altura; }
    public void setAltura(Double altura) { this.altura = altura; }

    public List<String> getArestasIds() { return arestasIds; }
    public void setArestasIds(List<String> arestasIds) { this.arestasIds = arestasIds; }
}
