package com.exemplo.obra.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração para os endpoints REST da Calculadora de Materiais.
 *
 * Etapa 2 – Testa o cálculo de volume de concreto (viga baldrame).
 * Etapa 3 – Testa o cálculo de quantidade de tijolos.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MaterialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // =================================================================
    // ETAPA 2 — Volume de Concreto (Viga Baldrame)
    // Fórmula: Volume = Comprimento × Espessura × AlturaViga
    // =================================================================

    /**
     * Cenário: 1 parede simples, sem aberturas.
     * a1: 5.0 × 0.15 × 0.30 = 0.2250 m³
     */
    @Test
    void etapa2_umaAresta_semAberturas() throws Exception {
        String json = """
                {
                  "alturaViga": 0.30,
                  "arestas": [
                    {
                      "id": "a1",
                      "verticeOrigem": "V1",
                      "verticeDestino": "V2",
                      "comprimento": 5.0,
                      "espessura": 0.15,
                      "alturaParede": 2.8,
                      "possuiPorta": false,
                      "alturaPorta": 0.0,
                      "larguraPorta": 0.0,
                      "possuiJanela": false,
                      "alturaJanela": 0.0,
                      "larguraJanela": 0.0
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/materiais/concreto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.volumeTotal").value(0.2250))
                .andExpect(jsonPath("$.quantidadeArestasProcessadas").value(1))
                .andExpect(jsonPath("$.mensagem").value("Volume de concreto calculado com sucesso."));
    }

    /**
     * Cenário: 2 paredes — uma com janela, outra com porta.
     * a1: 5.0 × 0.15 × 0.30 = 0.2250 m³
     * a2: 4.0 × 0.15 × 0.30 = 0.1800 m³
     * Total = 0.4050 m³
     * (aberturas não afetam cálculo de concreto — apenas tijolos)
     */
    @Test
    void etapa2_duasArestas_comAberturas() throws Exception {
        String json = """
                {
                  "alturaViga": 0.30,
                  "arestas": [
                    {
                      "id": "a1",
                      "verticeOrigem": "V1",
                      "verticeDestino": "V2",
                      "comprimento": 5.0,
                      "espessura": 0.15,
                      "alturaParede": 2.8,
                      "possuiPorta": false,
                      "alturaPorta": 0.0,
                      "larguraPorta": 0.0,
                      "possuiJanela": true,
                      "alturaJanela": 1.0,
                      "larguraJanela": 1.5
                    },
                    {
                      "id": "a2",
                      "verticeOrigem": "V2",
                      "verticeDestino": "V3",
                      "comprimento": 4.0,
                      "espessura": 0.15,
                      "alturaParede": 2.8,
                      "possuiPorta": true,
                      "alturaPorta": 2.1,
                      "larguraPorta": 0.8,
                      "possuiJanela": false,
                      "alturaJanela": 0.0,
                      "larguraJanela": 0.0
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/materiais/concreto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.volumeTotal").value(0.4050))
                .andExpect(jsonPath("$.quantidadeArestasProcessadas").value(2));
    }

    // =================================================================
    // ETAPA 3 — Quantidade de Tijolos
    // Área líquida = Σ(Comprimento × AlturaParede) − Aberturas
    // Qtd = TETO(AreaLíquida / (LarguraTijolo × AlturaTijolo))
    // =================================================================

    /**
     * Cenário: 1 parede sem aberturas.
     * Área bruta = 4.0 × 2.5 = 10.0 m²
     * Área aberturas = 0.0 m²
     * Área líquida = 10.0 m²
     * Área tijolo = 0.20 × 0.10 = 0.02 m²
     * Qtd = TETO(10.0 / 0.02) = 500 tijolos
     * Qtd com perda = TETO(500 × 1.10) = 550 tijolos
     */
    @Test
    void etapa3_umaAresta_semAberturas() throws Exception {
        String json = """
                {
                  "alturaTijolo": 0.10,
                  "larguraTijolo": 0.20,
                  "percentualPerda": 10.0,
                  "arestas": [
                    {
                      "id": "a3",
                      "verticeOrigem": "V3",
                      "verticeDestino": "V4",
                      "comprimento": 4.0,
                      "espessura": 0.15,
                      "alturaParede": 2.5,
                      "possuiPorta": false,
                      "alturaPorta": 0.0,
                      "larguraPorta": 0.0,
                      "possuiJanela": false,
                      "alturaJanela": 0.0,
                      "larguraJanela": 0.0
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/materiais/tijolos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.areaTotalParedes").value(10.0000))
                .andExpect(jsonPath("$.areaAberturas").value(0.0000))
                .andExpect(jsonPath("$.quantidadeTijolos").value(500))
                .andExpect(jsonPath("$.quantidadeTijolosComPerda").value(550))
                .andExpect(jsonPath("$.mensagem").value("Quantidade de tijolos calculada com sucesso."));
    }

    /**
     * Cenário: 2 paredes — uma com janela, outra com porta.
     * a1: bruta = 5.0×2.8 = 14.0; janela = 1.5×1.0 = 1.5
     * a2: bruta = 4.0×2.8 = 11.2; porta  = 0.8×2.1 = 1.68
     * Área total = 25.2 m² | aberturas = 3.18 m² | líquida = 22.02 m²
     * Área tijolo = 0.30×0.20 = 0.06 m²
     * Qtd = TETO(22.02 / 0.06) = 367 tijolos
     * Qtd com perda = TETO(367 × 1.10) = 404 tijolos
     */
    @Test
    void etapa3_duasArestas_comAberturas() throws Exception {
        String json = """
                {
                  "alturaTijolo": 0.20,
                  "larguraTijolo": 0.30,
                  "percentualPerda": 10.0,
                  "arestas": [
                    {
                      "id": "a4",
                      "verticeOrigem": "V4",
                      "verticeDestino": "V5",
                      "comprimento": 5.0,
                      "espessura": 0.15,
                      "alturaParede": 2.8,
                      "possuiPorta": false,
                      "alturaPorta": 0.0,
                      "larguraPorta": 0.0,
                      "possuiJanela": true,
                      "alturaJanela": 1.0,
                      "larguraJanela": 1.5
                    },
                    {
                      "id": "a5",
                      "verticeOrigem": "V5",
                      "verticeDestino": "V6",
                      "comprimento": 4.0,
                      "espessura": 0.15,
                      "alturaParede": 2.8,
                      "possuiPorta": true,
                      "alturaPorta": 2.1,
                      "larguraPorta": 0.8,
                      "possuiJanela": false,
                      "alturaJanela": 0.0,
                      "larguraJanela": 0.0
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/materiais/tijolos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.areaTotalParedes").value(25.2000))
                .andExpect(jsonPath("$.areaAberturas").value(3.1800))
                .andExpect(jsonPath("$.quantidadeTijolos").value(367))
                .andExpect(jsonPath("$.quantidadeTijolosComPerda").value(404));
    }

    /**
     * Cenário: requisição inválida — id vazio e comprimento negativo.
     * Deve retornar HTTP 400 Bad Request.
     */
    @Test
    void deveRetornar400_quandoArestaInvalida() throws Exception {
        String json = """
                {
                  "alturaViga": 0.30,
                  "arestas": [
                    {
                      "id": "",
                      "verticeOrigem": "V1",
                      "verticeDestino": "V2",
                      "comprimento": -5.0,
                      "espessura": 0.15,
                      "alturaParede": 2.8
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/materiais/concreto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Erro de validação"));
    }

    /**
     * Cenário: planta baixa completa — 4 paredes formando um retângulo (sala).
     * Sala: 6.0×4.0 m, pé-direito 2.8 m, espessura 0.15 m, viga h=0.40 m
     * Volume total = (6.0+4.0+6.0+4.0) × 0.15 × 0.40 = 1.2000 m³
     */
    @Test
    void etapa2_plantaCompleta_quartoRetangular() throws Exception {
        String json = """
                {
                  "alturaViga": 0.40,
                  "arestas": [
                    {
                      "id": "b1", "verticeOrigem": "P1", "verticeDestino": "P2",
                      "comprimento": 6.0, "espessura": 0.15, "alturaParede": 2.8,
                      "possuiPorta": false, "possuiJanela": false
                    },
                    {
                      "id": "b2", "verticeOrigem": "P2", "verticeDestino": "P3",
                      "comprimento": 4.0, "espessura": 0.15, "alturaParede": 2.8,
                      "possuiPorta": false, "possuiJanela": true,
                      "alturaJanela": 1.2, "larguraJanela": 1.8
                    },
                    {
                      "id": "b3", "verticeOrigem": "P3", "verticeDestino": "P4",
                      "comprimento": 6.0, "espessura": 0.15, "alturaParede": 2.8,
                      "possuiPorta": true, "alturaPorta": 2.1, "larguraPorta": 0.9,
                      "possuiJanela": false
                    },
                    {
                      "id": "b4", "verticeOrigem": "P4", "verticeDestino": "P1",
                      "comprimento": 4.0, "espessura": 0.15, "alturaParede": 2.8,
                      "possuiPorta": false, "possuiJanela": false
                    }
                  ]
                }
                """;

        // Volume = (6+4+6+4) × 0.15 × 0.40 = 20 × 0.06 = 1.2000 m³
        mockMvc.perform(post("/api/materiais/concreto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.volumeTotal").value(1.2000))
                .andExpect(jsonPath("$.quantidadeArestasProcessadas").value(4));
    }
}
