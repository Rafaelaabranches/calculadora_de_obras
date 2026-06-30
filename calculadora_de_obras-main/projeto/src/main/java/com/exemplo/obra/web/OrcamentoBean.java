package com.exemplo.obra.web;

import com.exemplo.obra.dto.ArestaRequest;
import com.exemplo.obra.dto.ConcretoRequest;
import com.exemplo.obra.dto.TijoloRequest;
import com.exemplo.obra.model.Orcamento;
import com.exemplo.obra.service.OrcamentoService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Managed Bean Jakarta Faces – Tela de Submissão de Orçamento.
 *
 * Gerencia o formulário onde o usuário informa a planta da casa (lista de
 * paredes), o tipo de cálculo (Concreto ou Tijolos) e os parâmetros
 * complementares. Ao submeter, persiste o orçamento via {@link OrcamentoService}
 * e exibe o número do orçamento gerado.
 *
 * Escopo ViewScoped: mantém o estado durante postbacks da mesma tela JSF.
 */
@Component("orcamentoBean")
@ViewScoped
public class OrcamentoBean implements Serializable {

    // ---- Dados gerais do formulário ----
    private String nomeUsuario;
    private String tipoCalculo = "CONCRETO"; // CONCRETO | TIJOLO

    // ---- Paredes (grafo G=(V,A)) ----
    private List<ParedeForm> paredes;

    // ---- Parâmetros específicos por tipo ----
    // Concreto
    private Double alturaViga = 0.30;
    // Tijolo
    private Double alturaTijolo = 0.20;
    private Double larguraTijolo = 0.30;
    private Double percentualPerda = 10.0;

    // ---- Resultado após calcular ----
    private Orcamento orcamentoGerado;
    private boolean calculoRealizado = false;

    // ---- Serviço injetado pelo Spring ----
    private final OrcamentoService orcamentoService;

    public OrcamentoBean(OrcamentoService orcamentoService) {
        this.orcamentoService = orcamentoService;
    }

    @PostConstruct
    public void init() {
        paredes = new ArrayList<>();
        adicionarParede(); // Começa com uma linha em branco
    }

    // =================================================================
    // Ações de manipulação da tabela de paredes
    // =================================================================

    /** Adiciona uma nova linha (parede) na tabela dinâmica. */
    public void adicionarParede() {
        ParedeForm p = new ParedeForm();
        int idx = paredes.size() + 1;
        p.setId("a" + idx);
        p.setVerticeOrigem("V" + idx);
        p.setVerticeDestino("V" + (idx + 1));
        p.setComprimento(5.0);
        p.setEspessura(0.15);
        p.setAlturaParede(2.80);
        paredes.add(p);
    }

    /** Remove a parede pelo índice (base-0). */
    public void removerParede(int indice) {
        if (paredes.size() > 1) {
            paredes.remove(indice);
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN,
                            "Atenção", "É preciso ter ao menos uma parede."));
        }
    }

    // =================================================================
    // Ação principal: calcular e salvar o orçamento
    // =================================================================

    /**
     * Valida os dados do formulário, invoca o serviço de orçamento e
     * exibe o número gerado ou mensagens de erro ao usuário.
     */
    public void calcular() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        calculoRealizado = false;
        orcamentoGerado = null;

        // Validações básicas no backend do bean
        if (nomeUsuario == null || nomeUsuario.isBlank()) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Campo obrigatório", "Informe seu nome."));
            return;
        }
        if (paredes.isEmpty()) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Planta inválida", "Adicione ao menos uma parede."));
            return;
        }
        for (int i = 0; i < paredes.size(); i++) {
            ParedeForm p = paredes.get(i);
            if (p.getComprimento() == null || p.getComprimento() <= 0
                    || p.getEspessura() == null || p.getEspessura() <= 0
                    || p.getAlturaParede() == null || p.getAlturaParede() <= 0) {
                ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Parede " + (i + 1) + " inválida",
                        "Comprimento, espessura e altura devem ser maiores que zero."));
                return;
            }
        }

        try {
            List<ArestaRequest> arestas = converterParaArestas();

            if ("CONCRETO".equals(tipoCalculo)) {
                if (alturaViga == null || alturaViga <= 0) {
                    ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Campo obrigatório", "Informe a altura da viga (> 0)."));
                    return;
                }
                ConcretoRequest req = new ConcretoRequest();
                req.setArestas(arestas);
                req.setAlturaViga(alturaViga);
                orcamentoGerado = orcamentoService.criarOrcamentoConcreto(nomeUsuario, req);

            } else {
                if (alturaTijolo == null || alturaTijolo <= 0
                        || larguraTijolo == null || larguraTijolo <= 0) {
                    ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Campo obrigatório", "Dimensões do tijolo devem ser maiores que zero."));
                    return;
                }
                TijoloRequest req = new TijoloRequest();
                req.setArestas(arestas);
                req.setAlturaTijolo(alturaTijolo);
                req.setLarguraTijolo(larguraTijolo);
                req.setPercentualPerda(percentualPerda != null ? percentualPerda : 0.0);
                orcamentoGerado = orcamentoService.criarOrcamentoTijolo(nomeUsuario, req);
            }

            calculoRealizado = true;
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Orçamento gerado com sucesso!",
                    "Número: " + orcamentoGerado.getNumeroOrcamento()));

        } catch (Exception e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Erro ao calcular", e.getMessage()));
        }
    }

    /** Reinicia o formulário para um novo orçamento. */
    public void novoOrcamento() {
        nomeUsuario = null;
        tipoCalculo = "CONCRETO";
        alturaViga = 0.30;
        alturaTijolo = 0.20;
        larguraTijolo = 0.30;
        percentualPerda = 10.0;
        paredes = new ArrayList<>();
        adicionarParede();
        orcamentoGerado = null;
        calculoRealizado = false;
    }

    // =================================================================
    // Helpers
    // =================================================================

    private List<ArestaRequest> converterParaArestas() {
        List<ArestaRequest> lista = new ArrayList<>();
        for (ParedeForm p : paredes) {
            ArestaRequest a = new ArestaRequest();
            a.setId(p.getId());
            a.setVerticeOrigem(p.getVerticeOrigem());
            a.setVerticeDestino(p.getVerticeDestino());
            a.setComprimento(p.getComprimento());
            a.setEspessura(p.getEspessura());
            a.setAlturaParede(p.getAlturaParede());
            a.setPossuiPorta(p.isPossuiPorta());
            a.setAlturaPorta(p.getAlturaPorta());
            a.setLarguraPorta(p.getLarguraPorta());
            a.setPossuiJanela(p.isPossuiJanela());
            a.setAlturaJanela(p.getAlturaJanela());
            a.setLarguraJanela(p.getLarguraJanela());
            lista.add(a);
        }
        return lista;
    }

    // =================================================================
    // Getters e Setters
    // =================================================================

    public String getNomeUsuario() { return nomeUsuario; }
    public void setNomeUsuario(String nomeUsuario) { this.nomeUsuario = nomeUsuario; }

    public String getTipoCalculo() { return tipoCalculo; }
    public void setTipoCalculo(String tipoCalculo) { this.tipoCalculo = tipoCalculo; }

    public List<ParedeForm> getParedes() { return paredes; }
    public void setParedes(List<ParedeForm> paredes) { this.paredes = paredes; }

    public Double getAlturaViga() { return alturaViga; }
    public void setAlturaViga(Double alturaViga) { this.alturaViga = alturaViga; }

    public Double getAlturaTijolo() { return alturaTijolo; }
    public void setAlturaTijolo(Double alturaTijolo) { this.alturaTijolo = alturaTijolo; }

    public Double getLarguraTijolo() { return larguraTijolo; }
    public void setLarguraTijolo(Double larguraTijolo) { this.larguraTijolo = larguraTijolo; }

    public Double getPercentualPerda() { return percentualPerda; }
    public void setPercentualPerda(Double percentualPerda) { this.percentualPerda = percentualPerda; }

    public Orcamento getOrcamentoGerado() { return orcamentoGerado; }
    public boolean isCalculoRealizado() { return calculoRealizado; }

    public boolean isTipoConcreto() { return "CONCRETO".equals(tipoCalculo); }
    public boolean isTipoTijolo()   { return "TIJOLO".equals(tipoCalculo); }
}
