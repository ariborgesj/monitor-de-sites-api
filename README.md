# Monitor de Sites

API REST que verifica periodicamente se sites e APIs estão no ar, guarda o histórico e emite alertas quando um serviço cai ou se recupera.

> **Status:** em desenvolvimento. Veja o [roadmap](#roadmap).

## Por que existe

Quando um serviço cai e ninguém está olhando, quem descobre é o usuário. O Monitor de Sites faz essa vigilância sozinho e avisa quando algo muda.

## Funcionalidades (v1)

- Cadastro, edição, pausa e exclusão de monitores
- Verificações automáticas e em paralelo
- Histórico com status HTTP, tempo de resposta e tipo de erro
- Alertas de queda e de recuperação
- Envio opcional de alertas por webhook
- Documentação interativa com Swagger UI

## Tecnologias

- Java 21 e Spring Boot 4
- Spring Web, Validation e Spring Data JPA
- PostgreSQL 17 e Flyway
- springdoc-openapi (Swagger UI)
- Maven, Docker Compose, JUnit e Testcontainers

## Como funciona

1. Um agendador seleciona os monitores ativos que já estão no prazo de verificação.
2. Um pool de threads faz um `GET` em cada URL, sem seguir redirecionamentos.
3. O resultado, o novo estado e o alerta são salvos em uma única transação.
4. Havendo webhook configurado, o alerta é enviado de forma assíncrona.

| Situação | Efeito |
|---|---|
| Resposta 2xx dentro do prazo | contador zerado, estado `ONLINE` |
| Falha abaixo do limite | contador aumenta, estado mantido |
| Falhas atingem o limite | estado `OFFLINE` e alerta `QUEDA` |
| Sucesso após `OFFLINE` | estado `ONLINE` e alerta `RECUPERACAO` |

Pausar um monitor preserva seu estado. Reativar volta para `DESCONHECIDO`. Alterar a URL apaga o histórico e reinicia o monitoramento. Um monitor na fila ou em execução não é enfileirado de novo.

### Alertas por webhook

O alerta é enviado em um `POST` com `id`, `monitorId`, `nomeMonitor`, `url`, `tipo` e `criadoEm`. Há uma tentativa, com timeout de 5 segundos. Para testar, use o [webhook.site](https://webhook.site).

Discord e Slack esperam outro formato de mensagem, então não recebem este JSON diretamente.

## Como executar

**Pré-requisitos:** JDK 21, Docker com Docker Compose e Git.

```bash
git clone <url-do-repositorio>
cd <pasta-do-projeto>

# suba o PostgreSQL
docker compose up -d

# configure a conexão (Linux/macOS)
export DB_URL=jdbc:postgresql://localhost:5432/monitor
export DB_USER=<usuario>
export DB_PASSWORD=<senha>

# inicie a aplicação
./mvnw spring-boot:run
```

No Windows (PowerShell), use `$env:DB_URL="..."` e `.\mvnw spring-boot:run`.

O usuário, a senha e o banco devem ser os mesmos definidos no `docker-compose.yml`. As migrations do Flyway criam as tabelas na inicialização. A API fica em `http://localhost:8080`.

### Configuração

| Variável | Obrigatória | Descrição |
|---|---|---|
| `DB_URL` | sim | URL JDBC do banco |
| `DB_USER` | sim | usuário do banco |
| `DB_PASSWORD` | sim | senha do banco |
| `MONITOR_WEBHOOK_URL` | não | destino dos alertas |

## API

Com a aplicação rodando, explore e teste as rotas no [Swagger UI](http://localhost:8080/swagger-ui.html). O documento OpenAPI fica em `http://localhost:8080/v3/api-docs`.

| Método | Rota | Descrição |
|---|---|---|
| POST | `/monitores` | cadastra um monitor |
| GET | `/monitores` | lista os monitores |
| GET | `/monitores/{id}` | detalha um monitor |
| PUT | `/monitores/{id}` | atualiza um monitor |
| DELETE | `/monitores/{id}` | exclui o monitor e seu histórico |
| GET | `/monitores/{id}/verificacoes?limite=20` | histórico (1 a 100) |
| GET | `/alertas?limite=50` | alertas (1 a 500) |

### Exemplo

```bash
curl -i -X POST http://localhost:8080/monitores \
  -H "Content-Type: application/json" \
  -d '{"nome":"API de pagamentos","url":"https://exemplo.com/health"}'
```

| Campo | Regra | Padrão |
|---|---|---|
| `nome` | 1 a 100 caracteres, único | obrigatório |
| `url` | http ou https, até 2048 caracteres | obrigatório |
| `intervaloSegundos` | 30 a 3600 | 60 |
| `timeoutSegundos` | 1 a 30 | 5 |
| `limiteFalhas` | 1 a 10 | 3 |
| `ativo` | `true` ou `false` | `true` |

No `PUT`, todos esses campos são obrigatórios.

### Respostas

| Recurso | Campos |
|---|---|
| Monitor | `id`, `nome`, `url`, `intervaloSegundos`, `timeoutSegundos`, `limiteFalhas`, `ativo`, `estado`, `falhasConsecutivas`, `criadoEm`, `ultimaVerificacaoEm` |
| Verificação | `id`, `monitorId`, `verificadoEm`, `resultado`, `statusHttp`, `tempoRespostaMs`, `tipoErro` |
| Alerta | `id`, `monitorId`, `nomeMonitor`, `url`, `tipo`, `criadoEm`, `statusEnvio` |

Datas usam ISO 8601 em UTC. Listas são arrays JSON.

### Status HTTP

| Código | Quando |
|---|---|
| 200 | consulta ou atualização |
| 201 | monitor criado |
| 204 | monitor excluído |
| 400 | dados ou parâmetros inválidos |
| 404 | monitor ou rota inexistente |
| 405 | método não permitido |
| 406 | `Accept` que não admite JSON (sem corpo) |
| 409 | nome repetido |
| 415 | `Content-Type` diferente de JSON |
| 500 | erro inesperado |

Os erros (exceto o 406) usam um formato único:

```json
{
  "timestamp": "2026-12-23T14:00:00Z",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos",
  "campos": [{ "campo": "url", "mensagem": "deve usar http ou https" }]
}
```

## Testes

```bash
./mvnw test
```

Os testes de integração usam Testcontainers, então o Docker precisa estar em execução.

## Limitações

- Não há autenticação e qualquer URL é aceita. **Não publique esta versão na internet.**
- Funciona com uma única instância da aplicação.
- O webhook tem uma única tentativa de envio.
- São mantidas 100 verificações por monitor e 500 alertas no total.

## Roadmap

- [x] CRUD de monitores em memória, com Swagger UI
- [x] PostgreSQL, Flyway e JPA
- [x] Validação, tratamento de erros e códigos no Swagger
- [x] Verificação com cliente HTTP
- [x] Agendador e histórico
- [x] Estados, alertas, transações e testes
- [x] Paralelismo e webhook assíncrono
- [ ] Logs

### Depois da v1

Antes de publicar na internet:

- [ ] Autenticação com Spring Security (JWT como evolução)
- [ ] Proteção contra SSRF (bloquear endereços internos)
- [ ] Segredos fora do código, HTTPS e banco sem porta exposta
- [ ] Swagger UI protegido ou desativado

Evoluções: deploy na nuvem com Docker, limite de requisições, métricas e novas tentativas de envio.
