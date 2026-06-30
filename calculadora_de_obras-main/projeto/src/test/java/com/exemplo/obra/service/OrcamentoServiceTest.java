package com.exemplo.obra.service;

import com.exemplo.obra.dto.ArestaRequest;
import com.exemplo.obra.dto.ConcretoRequest;
import com.exemplo.obra.dto.TijoloRequest;
import com.exemplo.obra.model.Orcamento;
import com.exemplo.obra.repository.OrcamentoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Plano de Teste – Etapa 1 (continuação): OrcamentoService
 *
 * Cobre os cenários:
 *   PT-01  Criar orçamento de concreto e verificar número gerado
 *   PT-02  Criar orçamento de tijolos e verificar número gerado
 *   PT-03  Buscar orçamento por número exato (deve encontrar)
 *   PT-04  Buscar orçamento por número inexistente (deve retornar vazio)
 *   PT-05  Buscar orçamentos por nome do usuário (busca parcial)
 *   PT-06  Números de orçamento são únicos em chamadas sequenciais
 *   PT-07  Listar todos os orçamentos (ordenado mais recente primeiro)
 */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OrcamentoServiceTest {

    @Autowired
    private OrcamentoService orcamentoService;

    @Autowired
    private OrcamentoRepository orcamentoRepository;

    // -------------------------------------------------------
    // PT-01 – Criar orçamento de CONCRETO
    // -------------------------------------------------------
    @Test
    @DisplayName("PT-01: Criar orçamento de concreto persistido corretamente")
    void pt01_criarOrcamentoConcreto() {
        ConcretoRequest req = buildConcretoRequest();

        Orcamento orc = orcamentoService.criarOrcamentoConcreto("Maria Silva", req);

        assertThat(orc.getId()).isNotNull();
        assertThat(orc.getNumeroOrcamento()).startsWith("ORC-");
        assertThat(orc.getNomeUsuario()).isEqualTo("Maria Silva");
        assertThat(orc.getTipoCalculo()).isEqualTo("CONCRETO");
        assertThat(orc.getQuantidadeParedes()).isEqualTo(2);
        assertThat(orc.getResumoResultado()).contains("m³");
        assertThat(orc.getDataCriacao()).isNotNull();
        assertThat(orc.getCalculoConcretoId()).isNotNull();
    }

    // -------------------------------------------------------
    // PT-02 – Criar orçamento de TIJOLOS
    // -------------------------------------------------------
    @Test
    @DisplayName("PT-02: Criar orçamento de tijolos persistido corretamente")
    void pt02_criarOrcamentoTijolo() {
        TijoloRequest req = buildTijoloRequest();

        Orcamento orc = orcamentoService.criarOrcamentoTijolo("João Costa", req);

        assertThat(orc.getId()).isNotNull();
        assertThat(orc.getNumeroOrcamento()).startsWith("ORC-");
        assertThat(orc.getNomeUsuario()).isEqualTo("João Costa");
        assertThat(orc.getTipoCalculo()).isEqualTo("TIJOLO");
        assertThat(orc.getQuantidadeParedes()).isEqualTo(1);
        assertThat(orc.getResumoResultado()).contains("Tijolos");
        assertThat(orc.getCalculoTijoloId()).isNotNull();
    }

    // -------------------------------------------------------
    // PT-03 – Buscar por número existente
    // -------------------------------------------------------
    @Test
    @DisplayName("PT-03: Buscar orçamento por número deve retornar o registro correto")
    void pt03_buscarPorNumeroExistente() {
        Orcamento criado = orcamentoService.criarOrcamentoConcreto("Ana Lima", buildConcretoRequest());
        String numero = criado.getNumeroOrcamento();

        Optional<Orcamento> encontrado = orcamentoService.buscarPorNumero(numero);

        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getNomeUsuario()).isEqualTo("Ana Lima");
        assertThat(encontrado.get().getNumeroOrcamento()).isEqualTo(numero);
    }

    // -------------------------------------------------------
    // PT-04 – Buscar por número inexistente
    // -------------------------------------------------------
    @Test
    @DisplayName("PT-04: Busca por número inexistente deve retornar Optional vazio")
    void pt04_buscarPorNumeroInexistente() {
        Optional<Orcamento> resultado = orcamentoService.buscarPorNumero("ORC-00000000-9999");

        assertThat(resultado).isEmpty();
    }

    // -------------------------------------------------------
    // PT-05 – Buscar por nome (parcial, case-insensitive)
    // -------------------------------------------------------
    @Test
    @DisplayName("PT-05: Busca por nome parcial deve retornar todos os clientes que contêm o trecho")
    void pt05_buscarPorNomeParcial() {
        orcamentoService.criarOrcamentoConcreto("Carlos Andrade", buildConcretoRequest());
        orcamentoService.criarOrcamentoTijolo("Carlos Ferreira", buildTijoloRequest());
        orcamentoService.criarOrcamentoConcreto("Pedro Santos", buildConcretoRequest());

        List<Orcamento> resultados = orcamentoService.buscarPorNomeUsuario("carlos");

        assertThat(resultados).hasSize(2);
        assertThat(resultados).allMatch(o -> o.getNomeUsuario().toLowerCase().contains("carlos"));
    }

    // -------------------------------------------------------
    // PT-06 – Números únicos em chamadas sequenciais
    // -------------------------------------------------------
    @Test
    @DisplayName("PT-06: Números de orçamento gerados são únicos entre orçamentos distintos")
    void pt06_numerosOrcamentoSaoUnicos() {
        Orcamento orc1 = orcamentoService.criarOrcamentoConcreto("User A", buildConcretoRequest());
        Orcamento orc2 = orcamentoService.criarOrcamentoTijolo("User B", buildTijoloRequest());
        Orcamento orc3 = orcamentoService.criarOrcamentoConcreto("User C", buildConcretoRequest());

        assertThat(orc1.getNumeroOrcamento())
                .isNotEqualTo(orc2.getNumeroOrcamento())
                .isNotEqualTo(orc3.getNumeroOrcamento());
        assertThat(orc2.getNumeroOrcamento())
                .isNotEqualTo(orc3.getNumeroOrcamento());
    }

    // -------------------------------------------------------
    // PT-07 – Listar todos (ordenado por data, mais recente primeiro)
    // -------------------------------------------------------
    @Test
    @DisplayName("PT-07: listarTodos retorna orçamentos ordenados do mais recente ao mais antigo")
    void pt07_listarTodosOrdenadosMaisRecentes() {
        orcamentoService.criarOrcamentoConcreto("Primeiro", buildConcretoRequest());
        orcamentoService.criarOrcamentoTijolo("Segundo", buildTijoloRequest());

        List<Orcamento> todos = orcamentoService.listarTodos();

        assertThat(todos).hasSize(2);
        // O mais recente (Segundo) deve aparecer primeiro
        assertThat(todos.get(0).getNomeUsuario()).isEqualTo("Segundo");
        assertThat(todos.get(1).getNomeUsuario()).isEqualTo("Primeiro");
    }

    // ================================================================
    // Builders de Request reutilizáveis
    // ================================================================

    private ConcretoRequest buildConcretoRequest() {
        ConcretoRequest req = new ConcretoRequest();
        req.setAlturaViga(0.30);
        req.setArestas(List.of(buildAresta("t1", "V1", "V2", 5.0), buildAresta("t2", "V2", "V3", 4.0)));
        return req;
    }

    private TijoloRequest buildTijoloRequest() {
        TijoloRequest req = new TijoloRequest();
        req.setAlturaTijolo(0.20);
        req.setLarguraTijolo(0.30);
        req.setPercentualPerda(10.0);
        req.setArestas(List.of(buildAresta("t3", "V3", "V4", 4.0)));
        return req;
    }

    private ArestaRequest buildAresta(String id, String orig, String dest, double comp) {
        ArestaRequest a = new ArestaRequest();
        a.setId(id);
        a.setVerticeOrigem(orig);
        a.setVerticeDestino(dest);
        a.setComprimento(comp);
        a.setEspessura(0.15);
        a.setAlturaParede(2.80);
        return a;
    }
}
