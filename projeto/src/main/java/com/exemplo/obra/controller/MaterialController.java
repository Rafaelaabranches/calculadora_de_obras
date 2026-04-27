package com.exemplo.obra.controller;

import com.exemplo.obra.dto.*;
import com.exemplo.obra.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST – Calculadora de Materiais para Obra Residencial.
 *
 * Expõe os endpoints das Etapas 2 e 3 do desafio:
 *   POST /api/materiais/concreto → Volume de concreto (Etapa 2)
 *   POST /api/materiais/tijolos  → Quantidade de tijolos (Etapa 3)
 *
 * Documentação interativa disponível em: /swagger-ui.html
 */
@RestController
@RequestMapping("/api/materiais")
@Tag(name = "Materiais", description = "Cálculo de materiais para obra residencial")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    /**
     * Etapa 2 – Calcula o volume de concreto das vigas baldrame.
     *
     * Recebe a lista de arestas (paredes) da planta baixa como grafo G=(V,A)
     * e a altura da viga baldrame, retornando o volume total em m³.
     *
     * Fórmula por parede: Volume = Comprimento × Espessura × AlturaViga
     */
    @Operation(
        summary = "Calcula volume de concreto (Viga Baldrame)",
        description = "Recebe a lista de paredes (arestas do grafo G=(V,A)) e a altura da viga. " +
                      "Retorna o volume total de concreto em m³."
    )
    @PostMapping("/concreto")
    public ResponseEntity<ConcretoResponse> calcularConcreto(
            @Valid @RequestBody ConcretoRequest request) {
        return ResponseEntity.ok(materialService.calcularVolumeConcreto(request));
    }

    /**
     * Etapa 3 – Calcula a quantidade de tijolos para as paredes.
     *
     * Recebe a lista de arestas (paredes), as dimensões do tijolo e
     * o percentual de perda por quebra/corte no assentamento.
     *
     * Descontas automáticas: portas e janelas informadas em cada parede.
     */
    @Operation(
        summary = "Calcula quantidade de tijolos",
        description = "Recebe as paredes (arestas), dimensões do tijolo e percentual de perda. " +
                      "Retorna quantidade bruta e com perda, além das áreas calculadas."
    )
    @PostMapping("/tijolos")
    public ResponseEntity<TijoloResponse> calcularTijolos(
            @Valid @RequestBody TijoloRequest request) {
        return ResponseEntity.ok(materialService.calcularQuantidadeTijolos(request));
    }
}
