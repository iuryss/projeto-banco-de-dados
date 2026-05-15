# Processador de Consultas SQL

Projeto acadêmico desenvolvido em Java com Spring Boot para simular o fluxo de processamento de consultas em bancos de dados relacionais. A aplicação recebe uma consulta SQL, valida sua estrutura, converte a expressão para álgebra relacional, aplica heurísticas de otimização, constrói o grafo de operadores e apresenta os resultados em uma interface web.

## Visão Geral

Este projeto foi construído com foco didático para demonstrar, de forma visual e prática, as principais etapas estudadas na disciplina de Banco de Dados:

- parsing e validação da consulta SQL
- conversão para álgebra relacional
- aplicação de heurísticas de otimização
- construção do grafo de operadores
- exibição do plano de execução

O sistema foi pensado como uma ferramenta de apoio ao aprendizado, aproximando conceitos teóricos de uma implementação executável.

## Principais Funcionalidades

- Validação de consultas SQL com suporte a `SELECT`, `FROM`, `JOIN`, `ON` e `WHERE`
- Verificação de tabelas e atributos com base em um schema em memória
- Suporte a múltiplas junções
- Conversão de SQL para álgebra relacional usando `π`, `σ` e `|X|`
- Otimização da álgebra com heurísticas de:
  - redução de tuplas
  - redução de atributos
- Construção do grafo de operadores a partir da álgebra otimizada
- Exibição visual do grafo com Mermaid
- Geração do plano de execução em ordem pós-fixa
- Interface web simples para teste completo do fluxo

## Arquitetura

O projeto está organizado em camadas simples, com responsabilidade bem separada:

- `controller`
  - expõe os endpoints REST
- `service`
  - concentra a regra de negócio de cada etapa
- `DTOs`
  - estrutura os dados trocados entre backend e frontend
- `util`
  - contém o schema em memória usado na validação
- `resources/static`
  - interface web em HTML, CSS e JavaScript

## Fluxo de Processamento

O fluxo principal do sistema é:

1. O usuário digita a consulta SQL na interface.
2. A aplicação envia a consulta para o endpoint `/consulta/analisar`.
3. O backend valida a estrutura SQL e verifica tabelas, colunas e operadores.
4. Se a consulta for válida, ela é convertida para álgebra relacional.
5. A álgebra inicial é otimizada com heurísticas.
6. A álgebra otimizada é transformada em um grafo de operadores.
7. O frontend exibe:
   - status da validação
   - erros, se existirem
   - álgebra inicial
   - álgebra otimizada
   - grafo de operadores
   - plano de execução

## Camada de Serviços

### `ValidacaoConsultaService`

Responsável por validar a consulta SQL.

Valida:

- estrutura geral da consulta
- uso de `JOIN` com `ON`
- presença de colunas explícitas no `SELECT`
- existência de tabelas
- existência de atributos
- operadores permitidos
- tratamento case-insensitive
- aceitação opcional de `;` no final

### `AlgebraService`

Responsável por converter a SQL válida em álgebra relacional inicial.

Gera expressões no formato:

```text
π colunas (σ condições (junções))
```

### `OtimizacaoAlgebraService`

Responsável por aplicar heurísticas sobre a álgebra inicial.

Etapas implementadas:

- manutenção da álgebra inicial com junções
- empurrar seleções para perto das relações correspondentes
- aplicar projeções locais com os atributos necessários para resposta e junção

Exemplo do tipo de transformação aplicada:

```text
π A.nome, B.valor (σ A.id = 1 ^ B.status = 0 (A |X| A.pk = B.fk B))
```

para uma forma otimizada como:

```text
π A.nome, B.valor ((π A.nome, A.pk (σ A.id = 1 (A))) |X| A.pk = B.fk (π B.valor, B.fk (σ B.status = 0 (B))))
```

### `GrafoOperadoresService`

Responsável por construir a árvore de operadores a partir da álgebra otimizada.

O parser trabalha de dentro para fora, interpretando:

- `π` como operador unário
- `σ` como operador unário
- `|X|` como operador binário
- relações como folhas da árvore

## Interface Web

A interface está em:

- [src/main/resources/static/index.html](./src/main/resources/static/index.html)
- [src/main/resources/static/styles.css](./src/main/resources/static/styles.css)
- [src/main/resources/static/app.js](./src/main/resources/static/app.js)

Ela permite:

- digitar a consulta SQL
- enviar a consulta para análise
- visualizar o retorno completo do backend
- renderizar o grafo com Mermaid
- acompanhar o plano de execução

## Endpoints

### `POST /consulta`

Valida apenas a consulta SQL.

Exemplo de payload:

```json
{
  "consulta": "SELECT cliente.nome FROM Cliente;"
}
```

### `POST /consulta/analisar`

Executa o fluxo completo e retorna:

- validade
- erros
- álgebra inicial
- álgebra otimizada
- grafo de operadores

## Tecnologias Utilizadas

- Java 17
- Spring Boot 4
- Spring Web MVC
- Jakarta Validation
- Maven
- HTML
- CSS
- JavaScript
- Mermaid
- JUnit

## Estrutura do Projeto

```text
src
├── main
│   ├── java/com/unifor/banco_de_dados
│   │   ├── controller
│   │   ├── DTOs
│   │   ├── service
│   │   └── util
│   └── resources
│       ├── application.properties
│       └── static
└── test
    └── java/com/unifor/banco_de_dados/service
```

## Como Executar

### Pré-requisitos

- Java 17
- Maven ou uso do Maven Wrapper do projeto

### Rodando localmente

No diretório do projeto:

```bash
./mvnw spring-boot:run
```

No Windows PowerShell:

```powershell
./mvnw spring-boot:run
```

Depois, abra:

```text
http://localhost:8080
```

## Testes

O projeto possui testes automatizados para:

- validação SQL
- conversão para álgebra relacional
- otimização da álgebra
- construção do grafo de operadores

Executar testes:

```bash
./mvnw test
```

## Diferenciais do Projeto

- foco em conceitos de processamento de consultas, não apenas CRUD
- separação clara entre validação, conversão, otimização e grafo
- interface que ajuda na demonstração e no entendimento do pipeline completo
- implementação orientada ao aprendizado e à explicação acadêmica

## Possíveis Evoluções

- suporte a mais operadores SQL
- exportação do plano de execução
- melhorias na visualização do grafo
- suporte a aliases de tabelas
- plano de custo estimado por operação
- persistência de schema em arquivo ou banco real

## Autor

Projeto desenvolvido por Iury Rodrigues como trabalho acadêmico da disciplina de Banco de Dados, com foco em processamento de consultas, álgebra relacional e otimização heurística.
