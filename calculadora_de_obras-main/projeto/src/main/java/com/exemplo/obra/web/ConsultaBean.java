package com.exemplo.obra.web;

import com.exemplo.obra.model.Orcamento;
import com.exemplo.obra.service.OrcamentoService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

/**
 * Managed Bean Jakarta Faces – Tela de Consulta de Orçamentos.
 *
 * Permite ao usuário buscar orçamentos já calculados por:
 *   - Número do orçamento (ex.: ORC-20260630-0001)
 *   - Nome do usuário/cliente (busca parcial, sem distinção de maiúsculas)
 *
 * Também lista todos os orçamentos quando nenhum filtro é aplicado.
 */
@Component("consultaBean")
@ViewScoped
public class ConsultaBean implements Serializable {

    private String filtroNumero;
    private String filtroNome;

    private Orcamento orcamentoEncontrado;
    private List<Orcamento> resultados;
    private boolean buscaRealizada = false;

    private final OrcamentoService orcamentoService;

    public ConsultaBean(OrcamentoService orcamentoService) {
        this.orcamentoService = orcamentoService;
    }

    @PostConstruct
    public void init() {
        // Carrega todos os orçamentos ao abrir a tela de consulta
        resultados = orcamentoService.listarTodos();
    }

    // =================================================================
    // Ações de busca
    // =================================================================

    /** Busca um orçamento pelo número exato. */
    public void buscarPorNumero() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        buscaRealizada = true;
        orcamentoEncontrado = null;
        resultados = null;

        if (filtroNumero == null || filtroNumero.isBlank()) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Campo vazio", "Informe o número do orçamento."));
            return;
        }

        Optional<Orcamento> resultado = orcamentoService.buscarPorNumero(filtroNumero.trim().toUpperCase());
        if (resultado.isPresent()) {
            orcamentoEncontrado = resultado.get();
        } else {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Não encontrado",
                    "Nenhum orçamento com o número: " + filtroNumero));
        }
    }

    /** Busca orçamentos que contenham o nome informado. */
    public void buscarPorNome() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        buscaRealizada = true;
        orcamentoEncontrado = null;

        if (filtroNome == null || filtroNome.isBlank()) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Campo vazio", "Informe o nome do usuário."));
            resultados = orcamentoService.listarTodos();
            return;
        }

        resultados = orcamentoService.buscarPorNomeUsuario(filtroNome.trim());

        if (resultados.isEmpty()) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Não encontrado",
                    "Nenhum orçamento para o nome: " + filtroNome));
        }
    }

    /** Limpa os filtros e recarrega todos os orçamentos. */
    public void limpar() {
        filtroNumero = null;
        filtroNome = null;
        orcamentoEncontrado = null;
        buscaRealizada = false;
        resultados = orcamentoService.listarTodos();
    }

    // =================================================================
    // Getters e Setters
    // =================================================================

    public String getFiltroNumero() { return filtroNumero; }
    public void setFiltroNumero(String filtroNumero) { this.filtroNumero = filtroNumero; }

    public String getFiltroNome() { return filtroNome; }
    public void setFiltroNome(String filtroNome) { this.filtroNome = filtroNome; }

    public Orcamento getOrcamentoEncontrado() { return orcamentoEncontrado; }
    public List<Orcamento> getResultados() { return resultados; }
    public boolean isBuscaRealizada() { return buscaRealizada; }
    public boolean isTemResultados() { return resultados != null && !resultados.isEmpty(); }
    public boolean isEncontrado() { return orcamentoEncontrado != null; }
}
