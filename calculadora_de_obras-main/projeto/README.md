# Calculadora de Materiais para Obra Residencial

**Disciplina:** Desenvolvimento de Sistemas  
**Instituição:** UniCEUB — Ciência da Computação

---

## Sobre o Projeto

Sistema **Java 17 + Spring Boot 3.2.5 + Jakarta Faces (JSF)** que implementa todos os requisitos do desafio em duas partes:

| Etapa | Funcionalidade |
|-------|----------------|
| 1 | Modelagem da Planta Baixa como Grafo G=(V,A) com persistência JPA |
| 1+ | Frontend Jakarta Faces: tela de submissão de orçamento e tela de consulta |
| 1+ | Entidade `Orcamento` com número único + busca por número/nome |
| 2 | Cálculo do Volume de Concreto das Vigas Baldrame |
| 3 | Cálculo da Quantidade de Tijolos das Paredes |

---

## Arquitetura

```
src/main/java/com/exemplo/obra/
├── ObraApplication.java
├── grafo/
│   ├── Vertice.java              ← Entidade JPA: pilar/encontro de paredes
│   ├── Aresta.java               ← Entidade JPA: parede com aberturas
│   ├── Comodo.java               ← Entidade JPA: cômodo
│   ├── PlantaBaixa.java          ← Grafo G=(V,A) em memória
│   ├── VerticeRepository.java
│   ├── ArestaRepository.java
│   └── ComodoRepository.java
├── model/
│   ├── CalculoConcreto.java      ← Entidade JPA: histórico cálculos concreto
│   ├── CalculoTijolo.java        ← Entidade JPA: histórico cálculos tijolos
│   └── Orcamento.java            ← **NOVO** Entidade JPA: orçamento com número único
├── repository/
│   ├── CalculoConcretoRepository.java
│   ├── CalculoTijoloRepository.java
│   └── OrcamentoRepository.java  ← **NOVO** findByNumeroOrcamento / findByNomeUsuario
├── dto/
│   ├── ArestaRequest.java
│   ├── ConcretoRequest.java / ConcretoResponse.java
│   └── TijoloRequest.java  / TijoloResponse.java
├── service/
│   ├── PlantaBaixaService.java
│   ├── MaterialService.java      ← Refatorado: expõe entidades para o OrcamentoService
│   └── OrcamentoService.java     ← **NOVO** cria/busca orçamentos
├── controller/
│   ├── MaterialController.java   ← REST: /api/materiais/concreto e /tijolos
│   └── OrcamentoController.java  ← **NOVO** REST: /api/orcamentos
├── web/  (Jakarta Faces)
│   ├── ParedeForm.java           ← **NOVO** POJO de linha de parede no formulário
│   ├── OrcamentoBean.java        ← **NOVO** Managed Bean: tela de submissão
│   └── ConsultaBean.java         ← **NOVO** Managed Bean: tela de consulta
└── exception/
    ├── GlobalExceptionHandler.java
    └── ApiErrorResponse.java

src/main/webapp/
├── index.xhtml                   ← **NOVO** Redireciona para orcamento.xhtml
├── orcamento.xhtml               ← **NOVO** Tela: submissão de orçamento
├── consulta.xhtml                ← **NOVO** Tela: consulta por número/nome
├── resources/css/
│   └── estilo.css                ← **NOVO** Estilização das telas JSF
└── WEB-INF/
    └── faces-config.xml          ← **NOVO** Configuração Jakarta Faces
```

---

## Fórmulas Implementadas

### Etapa 2 — Volume de Concreto (Viga Baldrame)

```
Por aresta: Volume = Comprimento × Espessura × AlturaViga
Volume Total = Σ(Volume de cada aresta)
```

### Etapa 3 — Quantidade de Tijolos

```
Área Bruta (parede)  = Comprimento × AlturaParede
Área Aberturas       = (LarguraPorta × AlturaPorta) + (LarguraJanela × AlturaJanela)
Área Líquida         = Σ(Área Bruta) − Área Aberturas
Área Tijolo          = LarguraTijolo × AlturaTijolo
Qtd Tijolos          = TETO(Área Líquida / Área Tijolo)
Qtd com Perda        = TETO(Qtd × (1 + percentualPerda / 100))
```

---

## Como Executar

### Pré-requisitos
- Java 17+
- Maven 3.8+

### Rodar a aplicação
```bash
mvn spring-boot:run
```

### Rodar os testes
```bash
mvn test
```

---

## Telas do Frontend (Jakarta Faces)

| URL | Descrição |
|-----|-----------|
| `http://localhost:8080/orcamento.xhtml` | Submissão de orçamento (planta + cálculo) |
| `http://localhost:8080/consulta.xhtml` | Consulta por número ou nome |

### Fluxo do Usuário
1. Acesse `/orcamento.xhtml`
2. Preencha seu nome e selecione o tipo de cálculo (Concreto ou Tijolos)
3. Informe cada parede da planta na tabela dinâmica (adicione/remova linhas)
4. Informe os parâmetros do cálculo (altura da viga ou dimensões do tijolo)
5. Clique em **"Calcular e Gerar Orçamento"**
6. Anote o número do orçamento gerado (ex.: `ORC-20260630-0001`)
7. Acesse `/consulta.xhtml` para buscar por número ou nome a qualquer momento

---

## Endpoints REST

| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/materiais/concreto` | Etapa 2: Volume de concreto |
| POST | `/api/materiais/tijolos` | Etapa 3: Quantidade de tijolos |
| GET | `/api/orcamentos` | Lista todos os orçamentos |
| GET | `/api/orcamentos/{numero}` | Busca por número do orçamento |
| GET | `/api/orcamentos/busca?nome=X` | Busca por nome do cliente |
| GET | `/swagger-ui/index.html` | Documentação interativa |
| GET | `/api-docs` | OpenAPI JSON |
| GET | `/h2-console` | Console do banco H2 |

---

## Banco de Dados (H2 Console)

Acesse: http://localhost:8080/h2-console  
- **JDBC URL:** `jdbc:h2:mem:obradb`  
- **Usuário:** `sa`  
- **Senha:** *(deixar em branco)*

Tabelas criadas automaticamente pelo Hibernate:
- `VERTICE` — pilares da planta
- `ARESTA` — paredes com aberturas
- `COMODO` — cômodos da planta
- `CALCULO_CONCRETO` — histórico de cálculos de concreto
- `CALCULO_TIJOLO` — histórico de cálculos de tijolos
- `ORCAMENTO` — **NOVO** orçamentos com número único e vínculo aos cálculos
- `COMODO_ARESTAS` — tabela de associação

---

## Plano de Teste

### Objetivo
Verificar que o sistema calcula corretamente os materiais, persiste os resultados no banco
e permite consulta de orçamentos por número e nome do usuário.

### Ambiente de Teste
- Framework: JUnit 5 + Spring Boot Test (MockMvc + @SpringBootTest)
- Banco: H2 em memória, recriado após cada teste (`@DirtiesContext`)
- Execução: `mvn test`

### Casos de Teste

#### MaterialControllerTest (REST – Etapas 2 e 3)

| ID | Descrição | Entrada | Saída Esperada |
|----|-----------|---------|---------------|
| TC-01 | Volume concreto: 1 parede sem abertura | comp=5.0, esp=0.15, hViga=0.30 | volumeTotal=0.2250 |
| TC-02 | Volume concreto: 2 paredes com aberturas | a1(janela) + a2(porta), hViga=0.30 | volumeTotal=0.4050 |
| TC-03 | Tijolos: 1 parede sem abertura | 4×2.5m, tijolo 0.2×0.1, perda 10% | qtd=500, comPerda=550 |
| TC-04 | Tijolos: 2 paredes com aberturas | a1(janela)+a2(porta), tijolo 0.3×0.2 | qtd=367, comPerda=404 |
| TC-05 | Validação: aresta inválida | id="" comprimento=-5 | HTTP 400, error="Erro de validação" |
| TC-06 | Concreto: planta retangular 4 paredes | 6+4+6+4m, esp=0.15, hViga=0.40 | volumeTotal=1.2000 |

#### OrcamentoServiceTest (Serviço – Orçamentos)

| ID | Descrição | Saída Esperada |
|----|-----------|---------------|
| PT-01 | Criar orçamento de concreto | numeroOrcamento não nulo, tipoCalculo=CONCRETO |
| PT-02 | Criar orçamento de tijolos | numeroOrcamento não nulo, tipoCalculo=TIJOLO |
| PT-03 | Buscar por número existente | Optional presente com dados corretos |
| PT-04 | Buscar por número inexistente | Optional vazio |
| PT-05 | Buscar por nome parcial | Retorna apenas os que contêm o trecho |
| PT-06 | Números únicos em sequência | Os 3 números são todos diferentes |
| PT-07 | Listar todos ordenados | Mais recente aparece primeiro |

### Execução e Evidências
```bash
mvn test
# Output esperado: BUILD SUCCESS, todos os testes passando
```

