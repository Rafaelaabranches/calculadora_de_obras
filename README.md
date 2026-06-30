# Calculadora de Materiais para Obra Residencial

**Disciplina:** Desenvolvimento de Sistemas  
**Link do Repositório:** https://github.com/Rafaelaabranches/calculadora_de_obras

Olá! Este é o repositório do projeto que fiz de uma calculadora de obras para a disciplina de Desenvolvimento de Sistemas! Abaixo estão as informações sobre o projeto e como acessá-lo!

---

## Sobre o Projeto

Sistema completo em **Java 17 + Spring Boot 3.2.5 + Jakarta Faces (JSF)** que calcula materiais para obras residenciais a partir de parâmetros fornecidos pelo usuário.

| Etapa | Funcionalidade |
|-------|----------------|
| 1 | Modelagem da Planta Baixa como Grafo G=(V,A) com persistência JPA |
| 1+ | Frontend Jakarta Faces: tela de submissão e tela de consulta de orçamentos |
| 1+ | Entidade `Orcamento` com número único + busca por número e nome |
| 2 | Cálculo do Volume de Concreto das Vigas Baldrame |
| 3 | Cálculo da Quantidade de Tijolos das Paredes |

---

## Como Executar

### Pré-requisitos
- Java 17+
- Maven 3.8+

### Passo a passo

**1. Clone o repositório:**
```bash
git clone https://github.com/Rafaelaabranches/calculadora_de_obras.git
cd calculadora_de_obras
```

**2. Entre na pasta do projeto:**
```bash
cd calculadora_de_obras-main/projeto
```

**3. Rode a aplicação:**
```bash
mvn spring-boot:run
```

**4. Aguarde aparecer no terminal:**
```
Started ObraApplication in X seconds
```

A aplicação estará rodando em: **http://localhost:8080**

---

## Acessando o Frontend (Jakarta Faces)

Com a aplicação rodando, abra o navegador e acesse:

| Tela | URL | Descrição |
|------|-----|-----------|
| 🏠 Início | http://localhost:8080 | Redireciona para o orçamento |
| 📋 Novo Orçamento | http://localhost:8080/orcamento.xhtml | Preenche a planta e gera o orçamento |
| 🔍 Consultar Orçamentos | http://localhost:8080/consulta.xhtml | Busca por número ou nome do cliente |

### Como usar a tela de orçamento:
1. Informe seu **nome**
2. Escolha o **tipo de cálculo** (Concreto ou Tijolos)
3. Preencha as **paredes da planta** na tabela (adicione quantas quiser)
4. Marque se cada parede tem **porta** e/ou **janela**
5. Informe os **parâmetros do cálculo** (altura da viga ou dimensões do tijolo)
6. Clique em **"Calcular e Gerar Orçamento"**
7. Anote o **número do orçamento** gerado (ex: `ORC-20260630-0001`)

### Como consultar um orçamento:
- Acesse `/consulta.xhtml`
- Busque pelo **número exato** do orçamento, ou
- Busque pelo **nome do cliente** (aceita busca parcial)

---

## Endpoints REST (API)

| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/materiais/concreto` | Calcula volume de concreto |
| POST | `/api/materiais/tijolos` | Calcula quantidade de tijolos |
| GET | `/api/orcamentos` | Lista todos os orçamentos |
| GET | `/api/orcamentos/{numero}` | Busca por número do orçamento |
| GET | `/api/orcamentos/busca?nome=X` | Busca por nome do cliente |
| GET | `/swagger-ui/index.html` | Documentação interativa da API |
| GET | `/h2-console` | Console do banco de dados H2 |

---

## Banco de Dados H2

Acesse: http://localhost:8080/h2-console

| Campo | Valor |
|-------|-------|
| JDBC URL | `jdbc:h2:mem:obradb` |
| Usuário | `sa` |
| Senha | *(deixar em branco)* |

**Tabelas criadas automaticamente:**
- `VERTICE` — pilares da planta baixa
- `ARESTA` — paredes com aberturas (portas/janelas)
- `COMODO` — cômodos da planta
- `CALCULO_CONCRETO` — histórico de cálculos de concreto
- `CALCULO_TIJOLO` — histórico de cálculos de tijolos
- `ORCAMENTO` — orçamentos com número único e vínculo aos cálculos

---

## Fórmulas Implementadas

### Volume de Concreto (Viga Baldrame)
```
Por parede:   Volume = Comprimento × Espessura × AlturaViga
Volume Total = Σ (Volume de cada parede)
```

### Quantidade de Tijolos
```
Área Bruta     = Comprimento × AlturaParede
Área Aberturas = (LarguraPorta × AlturaPorta) + (LarguraJanela × AlturaJanela)
Área Líquida   = Σ(Área Bruta) − Área Aberturas
Área Tijolo    = LarguraTijolo × AlturaTijolo
Qtd Tijolos    = ⌈Área Líquida / Área Tijolo⌉
Qtd com Perda  = ⌈Qtd × (1 + percentualPerda / 100)⌉
```

---

## Rodar os Testes

```bash
cd calculadora_de_obras-main/projeto
mvn test
```

### Casos de Teste Implementados

| Classe | Casos | O que testa |
|--------|-------|-------------|
| `MaterialControllerTest` | 6 testes | Endpoints REST de concreto e tijolos |
| `OrcamentoServiceTest` | 7 testes | Criação, busca por número, busca por nome, unicidade |

---

## Arquitetura

```
calculadora_de_obras-main/projeto/src/main/
├── java/com/exemplo/obra/
│   ├── controller/
│   │   ├── MaterialController.java      ← REST: concreto e tijolos
│   │   └── OrcamentoController.java     ← REST: consulta de orçamentos
│   ├── model/
│   │   ├── CalculoConcreto.java
│   │   ├── CalculoTijolo.java
│   │   └── Orcamento.java               ← Entidade com número único
│   ├── repository/
│   │   ├── CalculoConcretoRepository.java
│   │   ├── CalculoTijoloRepository.java
│   │   └── OrcamentoRepository.java     ← Busca por número e nome
│   ├── service/
│   │   ├── MaterialService.java
│   │   ├── OrcamentoService.java        ← Gera número único e persiste
│   │   └── PlantaBaixaService.java
│   ├── web/  (Jakarta Faces)
│   │   ├── OrcamentoBean.java           ← Bean: tela de submissão
│   │   ├── ConsultaBean.java            ← Bean: tela de consulta
│   │   └── ParedeForm.java
│   └── grafo/
│       ├── Vertice.java
│       ├── Aresta.java
│       ├── Comodo.java
│       └── PlantaBaixa.java
└── webapp/
    ├── orcamento.xhtml                  ← Tela: novo orçamento
    ├── consulta.xhtml                   ← Tela: consulta de orçamentos
    ├── index.xhtml                      ← Redireciona para orcamento.xhtml
    └── resources/css/estilo.css         ← Estilos das telas
```
