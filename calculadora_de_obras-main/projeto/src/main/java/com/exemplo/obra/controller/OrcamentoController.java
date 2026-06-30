package com.exemplo.obra.controller;

import com.exemplo.obra.model.Orcamento;
import com.exemplo.obra.service.OrcamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST – Orçamentos.
 *
 * Expõe endpoints de consulta de orçamentos, complementando a interface
 * Jakarta Faces com acesso programático (ideal para integrações e testes).
 *
 * GET /api/orcamentos              → lista todos os orçamentos
 * GET /api/orcamentos/{numero}     → busca por número do orçamento
 * GET /api/orcamentos/busca?nome=X → busca por nome do usuário
 */
@RestController
@RequestMapping("/api/orcamentos")
@Tag(name = "Orçamentos", description = "Consulta e listagem de orçamentos persistidos")
public class OrcamentoController {

    private final OrcamentoService orcamentoService;

    public OrcamentoController(OrcamentoService orcamentoService) {
        this.orcamentoService = orcamentoService;
    }

    @Operation(summary = "Lista todos os orçamentos (mais recentes primeiro)")
    @GetMapping
    public ResponseEntity<List<Orcamento>> listarTodos() {
        return ResponseEntity.ok(orcamentoService.listarTodos());
    }

    @Operation(summary = "Busca orçamento por número (ex.: ORC-20260630-0001)")
    @GetMapping("/{numero}")
    public ResponseEntity<Orcamento> buscarPorNumero(@PathVariable String numero) {
        return orcamentoService.buscarPorNumero(numero)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Busca orçamentos por nome do cliente (busca parcial, case-insensitive)")
    @GetMapping("/busca")
    public ResponseEntity<List<Orcamento>> buscarPorNome(@RequestParam String nome) {
        List<Orcamento> resultado = orcamentoService.buscarPorNomeUsuario(nome);
        if (resultado.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(resultado);
    }
}
