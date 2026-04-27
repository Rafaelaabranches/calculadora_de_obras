# Calculadora de Materiais para Obra Residencial

**Disciplina:** Desenvolvimento de Sistemas  
**Instituição:** UniCEUB — Ciência da Computação

---

## Sobre o Projeto

Sistema backend em **Java 17 + Spring Boot 3.2.5** que implementa os três serviços do desafio:

| Etapa | Funcionalidade |
|-------|----------------|
| 1 | Modelagem da Planta Baixa como Grafo G=(V,A) com persistência JPA |
| 2 | Cálculo do Volume de Concreto das Vigas Baldrame |
| 3 | Cálculo da Quantidade de Tijolos das Paredes |

---

## Arquitetura

```
src/main/java/com/exemplo/obra/
├── ObraApplication.java          ← Ponto de entrada Spring Boot
├── grafo/
│   ├── Vertice.java              ← Entidade JPA: pilar/encontro de paredes
│   ├── Aresta.java               ← Entidade JPA: parede com aberturas
│   ├── Comodo.java               ← Entidade JPA: cômodo (sala, quarto...)
│   ├── PlantaBaixa.java          ← Grafo G=(V,A) em memória (lista adjacência)
│   ├── VerticeRepository.java    ← Spring Data JPA
│   ├── ArestaRepository.java     ← Spring Data JPA
│   └── ComodoRepository.java     ← Spring Data JPA
├── model/
│   ├── CalculoConcreto.java      ← Entidade JPA: histórico cálculos concreto
│   └── CalculoTijolo.java        ← Entidade JPA: histórico cálculos tijolos
├── repository/
│   ├── CalculoConcretoRepository.java
│   └── CalculoTijoloRepository.java
├── dto/
│   ├── ArestaRequest.java        ← DTO de entrada (aresta/parede)
│   ├── ConcretoRequest.java      ← DTO entrada: lista de arestas + alturaViga
│   ├── ConcretoResponse.java     ← DTO saída: volume total em m³
│   ├── TijoloRequest.java        ← DTO entrada: arestas + dimensões tijolo
│   └── TijoloResponse.java       ← DTO saída: qtd tijolos + áreas
├── service/
│   ├── PlantaBaixaService.java   ← Etapa 1: constrói e persiste o grafo
│   └── MaterialService.java      ← Etapas 2 e 3: lógica de cálculo
├── controller/
│   └── MaterialController.java   ← REST: POST /concreto e /tijolos
└── exception/
    ├── GlobalExceptionHandler.java
    └── ApiErrorResponse.java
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

## Endpoints REST

| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `/api/materiais/concreto` | Etapa 2: Volume de concreto |
| POST | `/api/materiais/tijolos` | Etapa 3: Quantidade de tijolos |
| GET | `/swagger-ui/index.html` | Documentação interativa |
| GET | `/api-docs` | OpenAPI JSON |
| GET | `/h2-console` | Console do banco H2 |

---

## Exemplos de Requisição

### POST /api/materiais/concreto
```json
{
  "alturaViga": 0.30,
  "arestas": [
    {
      "id": "a1", "verticeOrigem": "V1", "verticeDestino": "V2",
      "comprimento": 5.0, "espessura": 0.15, "alturaParede": 2.8,
      "possuiPorta": false, "possuiJanela": true,
      "alturaJanela": 1.0, "larguraJanela": 1.5
    }
  ]
}
```
**Resposta:**
```json
{
  "volumeTotal": 0.2250,
  "quantidadeArestasProcessadas": 1,
  "mensagem": "Volume de concreto calculado com sucesso."
}
```

### POST /api/materiais/tijolos
```json
{
  "alturaTijolo": 0.20, "larguraTijolo": 0.30, "percentualPerda": 10.0,
  "arestas": [
    {
      "id": "a1", "verticeOrigem": "V1", "verticeDestino": "V2",
      "comprimento": 5.0, "espessura": 0.15, "alturaParede": 2.8,
      "possuiPorta": false, "possuiJanela": true,
      "alturaJanela": 1.0, "larguraJanela": 1.5
    }
  ]
}
```
**Resposta:**
```json
{
  "areaTotalParedes": 14.0000,
  "areaLiquidaParedes": 12.5000,
  "areaAberturas": 1.5000,
  "quantidadeTijolos": 209,
  "quantidadeTijolosComPerda": 230,
  "mensagem": "Quantidade de tijolos calculada com sucesso."
}
```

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
