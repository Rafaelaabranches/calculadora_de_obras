package com.exemplo.obra.service;

import com.exemplo.obra.dto.ConcretoRequest;
import com.exemplo.obra.dto.TijoloRequest;
import com.exemplo.obra.model.CalculoConcreto;
import com.exemplo.obra.model.CalculoTijolo;
import com.exemplo.obra.model.Orcamento;
import com.exemplo.obra.repository.OrcamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Etapa 1 (continuação) – Serviço de Orçamentos.
 *
 * Orquestra a criação de um Orçamento a partir da solicitação do usuário
 * (planta da casa + parâmetros do cálculo), delegando o cálculo de
 * materiais ao {@link MaterialService} e persistindo o registro do
 * orçamento (ORM/JPA) com um número único para consulta posterior.
 *
 * Usado pelo frontend Jakarta Faces (telas de submissão e consulta).
 */
@Service
public class OrcamentoService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final MaterialService materialService;
    private final OrcamentoRepository orcamentoRepository;

    public OrcamentoService(MaterialService materialService, OrcamentoRepository orcamentoRepository) {
        this.materialService = materialService;
        this.orcamentoRepository = orcamentoRepository;
    }

    /** Etapa 2 – Gera um orçamento de volume de concreto (viga baldrame). */
    @Transactional
    public Orcamento criarOrcamentoConcreto(String nomeUsuario, ConcretoRequest request) {
        CalculoConcreto calculo = materialService.calcularVolumeConcretoEntidade(request);

        Orcamento orcamento = new Orcamento();
        orcamento.setNumeroOrcamento(gerarNumeroOrcamento());
        orcamento.setNomeUsuario(nomeUsuario);
        orcamento.setTipoCalculo("CONCRETO");
        orcamento.setQuantidadeParedes(calculo.getQuantidadeArestas());
        orcamento.setResumoResultado(String.format(
                "Volume de concreto necessário: %s m³ (altura da viga: %s m, %d parede(s))",
                calculo.getVolumeTotal(), calculo.getAlturaViga(), calculo.getQuantidadeArestas()));
        orcamento.setDataCriacao(LocalDateTime.now());
        orcamento.setCalculoConcretoId(calculo.getId());

        return orcamentoRepository.save(orcamento);
    }

    /** Etapa 3 – Gera um orçamento de quantidade de tijolos. */
    @Transactional
    public Orcamento criarOrcamentoTijolo(String nomeUsuario, TijoloRequest request) {
        CalculoTijolo calculo = materialService.calcularQuantidadeTijolosEntidade(request);

        Orcamento orcamento = new Orcamento();
        orcamento.setNumeroOrcamento(gerarNumeroOrcamento());
        orcamento.setNomeUsuario(nomeUsuario);
        orcamento.setTipoCalculo("TIJOLO");
        orcamento.setQuantidadeParedes(calculo.getQuantidadeArestas());
        orcamento.setResumoResultado(String.format(
                "Tijolos necessários: %d (com %s%% de perda: %d), área líquida de paredes: %s m²",
                calculo.getQuantidadeTijolos(), calculo.getPercentualPerda(),
                calculo.getQuantidadeTijolosComPerda(), calculo.getAreaLiquidaParedes()));
        orcamento.setDataCriacao(LocalDateTime.now());
        orcamento.setCalculoTijoloId(calculo.getId());

        return orcamentoRepository.save(orcamento);
    }

    /** Busca um orçamento por número (identificador único). */
    public Optional<Orcamento> buscarPorNumero(String numeroOrcamento) {
        return orcamentoRepository.findByNumeroOrcamento(numeroOrcamento);
    }

    /** Busca orçamentos pelo nome (ou parte do nome) do usuário solicitante. */
    public List<Orcamento> buscarPorNomeUsuario(String nomeUsuario) {
        return orcamentoRepository.findByNomeUsuarioContainingIgnoreCaseOrderByDataCriacaoDesc(nomeUsuario);
    }

    /** Lista todos os orçamentos, mais recentes primeiro. */
    public List<Orcamento> listarTodos() {
        return orcamentoRepository.findAllByOrderByDataCriacaoDesc();
    }

    /**
     * Gera um número de orçamento legível e único, no formato
     * ORC-AAAAMMDD-NNNN (NNNN = sequencial do dia/base atual).
     */
    private synchronized String gerarNumeroOrcamento() {
        String prefixo = "ORC-" + LocalDate.now().format(FORMATO_DATA) + "-";
        long sequencial = orcamentoRepository.count() + 1;
        String numero = prefixo + String.format("%04d", sequencial);

        // Garante unicidade mesmo em caso de concorrência/registros pré-existentes
        while (orcamentoRepository.findByNumeroOrcamento(numero).isPresent()) {
            sequencial++;
            numero = prefixo + String.format("%04d", sequencial);
        }
        return numero;
    }
}
