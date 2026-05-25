# Execução Fiscal — Gestão de Dívida Ativa

Módulo para cadastro e acompanhamento de inscrições em **dívida ativa** (CDA) e do
fluxo de **execução fiscal**. Permite registrar a inscrição de um crédito tributário,
consultar/filtrar as inscrições e conduzir a CDA pelas situações do processo
(inscrita → ajuizada → em cobrança → quitada, com os desvios de suspensão,
cancelamento e extinção), respeitando as transições válidas.

É um recorte de domínio do dia a dia de uma procuradoria: o foco foi entregar uma
feature ponta a ponta bem feita (validação de verdade, regras de transição,
tratamento de erro e rastreabilidade) em vez de um CRUD genérico.

## Stack

- **Back-end:** Java 21, Spring Boot 3.5, Spring Web / Data JPA / Validation, Flyway,
  PostgreSQL 16, springdoc-openapi (Swagger). Testes com JUnit 5, Mockito e Testcontainers.
- **Front-end:** Angular 20 (standalone components), Reactive Forms, HttpClient.
- **Infra local:** Docker Compose subindo o PostgreSQL.

## Como rodar

Pré-requisitos: Docker, JDK 21 e Node 22 LTS (ou 20.19+).

```bash
# 1. sobe o banco
docker compose up -d

# 2. back-end (http://localhost:8080)
cd backend
./mvnw spring-boot:run

# 3. front-end (http://localhost:4200)
cd frontend
npm install
npm start
```

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Front: `http://localhost:4200`

O back-end lê a conexão do banco de variáveis de ambiente com default para o
Compose (`DB_URL`, `DB_USER`, `DB_PASSWORD`). Se a porta 5432 já estiver em uso na
sua máquina, ajuste o mapeamento no `docker-compose.yml` e exporte
`DB_URL=jdbc:postgresql://localhost:<porta>/execucao_fiscal` antes de subir a API.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/execucoes-fiscais` | Cria uma inscrição em dívida ativa |
| `GET` | `/api/execucoes-fiscais/{id}` | Detalhe de uma execução fiscal |
| `GET` | `/api/execucoes-fiscais` | Lista paginada, com filtros opcionais `situacao`, `documento`, `tipoTributo` |
| `PUT` | `/api/execucoes-fiscais/{id}` | Edita os dados de uma inscrição |
| `PATCH` | `/api/execucoes-fiscais/{id}/situacao` | Altera a situação seguindo o fluxo |

Os erros saem padronizados (`timestamp`, `status`, `erro`, `mensagem`, `path` e, na
validação, a lista de `campos`). Códigos usados: **400** (validação / payload
inválido), **404** (não encontrado) e **409** (CDA duplicada ou transição de
situação inválida). A documentação completa, com schemas e exemplos, está no Swagger.

Toda requisição recebe/propaga um `X-Correlation-Id` que aparece em todas as linhas
de log — é o mesmo identificador que correlacionaria os eventos no Kibana em produção.

## Testes

```bash
cd backend
./mvnw test
```

Os testes de integração e o teste de concorrência usam **Testcontainers**, então é
preciso ter o Docker rodando (eles sobem um PostgreSQL real, sem H2, pra ter
fidelidade com o banco de produção).

## Estrutura

```
backend/    API Spring Boot (controller → service → repository), migrations Flyway
frontend/   App Angular (listagem, formulário, integração com a API)
docker-compose.yml
NOTA-TECNICA.md   decisões, trade-offs e melhorias futuras
INCIDENTE.md      análise do incidente de condição de corrida no cadastro de CDA
```

## Documentos

- [NOTA-TECNICA.md](NOTA-TECNICA.md) — por que cada decisão técnica e o que ficou de fora.
- [INCIDENTE.md](INCIDENTE.md) — análise de um bug real de concorrência (presente no
  histórico de commits e corrigido depois): sintoma, evidência nos logs, causa raiz,
  correção e prevenção.
