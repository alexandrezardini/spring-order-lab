# Semana 01 — Relatório: DNS → TCP → HTTP e critérios de aceite

Comparação com `curl -v` entre uma API ativa, uma porta sem processo e um nome de
domínio inexistente, mais a verificação dos critérios de aceite do catálogo contra a
aplicação em execução (`./mvnw spring-boot:run`, `http://localhost:8080`).

## `curl -v` — três cenários comparados

| Observação no `-v` | ① API ativa | ② Porta sem processo (`:9999`) | ③ Domínio inexistente (`.invalid`) |
|---|---|---|---|
| `Host ... was resolved` | ✅ `::1 / 127.0.0.1` | ✅ `::1 / 127.0.0.1` | ❌ `Could not resolve host` |
| `Trying <ip>:<porta>` | ✅ | ✅ (tenta e falha) | — nunca chega aqui |
| `Established connection` | ✅ | ❌ `Connection refused` | — |
| Resposta `< HTTP/1.1 ...` | ✅ `200` | — | — |
| Resultado do curl | corpo + `200` | `curl: (7)` | `curl: (6)` |
| **Onde falhou** | não falhou | **TCP** | **DNS** |

Saída real capturada:

- **① ativa:** `Established connection to localhost (::1 port 8080)` → `< HTTP/1.1 200` + JSON.
- **② recusada:** `connect to ::1 port 9999 ... failed: Connection refused` → `curl: (7) Failed to connect`. O nome **resolveu**; o SO respondeu com um TCP `RST` porque ninguém escuta naquela porta.
- **③ DNS:** `Could not resolve host: nao-existe.invalid` → `curl: (6)`. Parou **antes** de qualquer `Trying <ip>` — sem IP, não há o que conectar.

Comandos usados:

```sh
curl -v http://localhost:8080/api/products      # ① API ativa
curl -v http://localhost:9999/api/products      # ② porta sem processo
curl -v http://nao-existe.invalid/api/products  # ③ domínio inexistente
```

## O caminho: DNS → TCP → HTTP

```text
   curl http://HOST:PORT/path
          │
   ┌──────▼─────────────────────────────────────────────┐
   │ 1. DNS   Resolver o NOME → um ou mais IPs            │
   │          (getaddrinfo: /etc/hosts, cache, servidor)  │
   │   ok →   "Host was resolved: ::1, 127.0.0.1"         │
   │   falha→ curl: (6) Could not resolve host  ◄── ③     │
   └──────┬──────────────────────────────────────────────┘
          │ tem IP
   ┌──────▼──────────────────────────────────────────────┐
   │ 2. TCP   Handshake SYN→SYN/ACK→ACK no IP:PORTA        │
   │   ok →   "Established connection"                     │
   │   falha→ curl: (7) Connection refused (RST)  ◄── ②    │
   │          (ou timeout, se filtrado por firewall)      │
   └──────┬──────────────────────────────────────────────┘
          │ socket aberto
   ┌──────▼──────────────────────────────────────────────┐
   │ 3. HTTP  Envia "GET /path HTTP/1.1" + headers         │
   │          Recebe "HTTP/1.1 <status>" + corpo  ◄── ①    │
   │          200 / 201 / 400 / 404 ... = a APP respondeu  │
   └──────────────────────────────────────────────────────┘
```

As três falhas são **camadas diferentes**, e é isso que `-v` deixa explícito:

- **Erro de resolução (DNS)** — camada de *nome*. O cliente nem tem um IP; nenhum pacote foi enviado ao servidor. `curl: (6)`.
- **Recusa de conexão (TCP)** — camada de *transporte*. O IP existe e respondeu, mas a porta não tem processo ouvindo → `RST` → `Connection refused`. `curl: (7)`. Nenhum byte HTTP trafegou.
- **Resposta HTTP** — camada de *aplicação*. A conexão vingou e a aplicação devolveu um status. Aqui entram `200/201/400/404`: **mesmo um `404` ou `400` é sucesso de rede** — significa que DNS e TCP funcionaram e a sua app respondeu. Não confunda `404` (app diz "não achei o recurso") com `curl: (6)/(7)` (nem chegou na app).

## Critérios de aceite — verificados contra a app rodando

| Critério | Chamada | Observado | ✓ |
|---|---|---|---|
| Catálogo inicial = 2 produtos | `GET /api/products` | `count=2, ids=[1,2]` | ✅ |
| ID inexistente → 404 | `GET /api/products/999` | `404` · `{"code":"NOT_FOUND",...}` | ✅ |
| Preço negativo → 400 sem alterar catálogo | `POST` `price:-5.00` depois `GET` | `400` · `VALIDATION_ERROR`; catálogo segue `count=2` | ✅ |
| Produto some após reiniciar | `POST`(id=3) → `count=3` → **restart** → `GET` | pós-restart `count=2, ids=[1,2]`; `GET /3 → 404` | ✅ |

Evidência resumida das respostas:

```text
GET  /api/products        -> 200  [{"id":1,...},{"id":2,...}]            count=2
GET  /api/products/999    -> 404  {"code":"NOT_FOUND","message":"Product 999 not found"}
POST /api/products {-5.00}-> 400  {"code":"VALIDATION_ERROR","message":"price must be greater than or equal to 0"}
POST /api/products {ok}   -> 201  Location: http://localhost:8080/api/products/3
GET  /api/products        -> 200  ids=[1,2,3]   (antes do restart)
-- reinício da aplicação --
GET  /api/products        -> 200  ids=[1,2]     (depois do restart)
GET  /api/products/3      -> 404
```

## Por que o produto criado desaparece no restart

O repositório é `InMemoryProductRepository`: os produtos vivem num `ConcurrentHashMap`
dentro do bean Spring, ou seja, **apenas na heap da JVM**. O ID é gerado por um
`AtomicLong` em memória. Quando a aplicação reinicia:

1. O processo Java antigo morre e **toda a heap é descartada** — o mapa, o `Headset`
   (id=3) e o contador vão junto.
2. No boot, o construtor do repositório roda de novo e **re-semeia apenas a fixture**
   (`Keyboard`, `Mouse`), e o `AtomicLong` volta a apontar para 2. Por isso o próximo
   `POST` recriaria um id=3 de novo.

Não há persistência durável no caminho: embora o `pom.xml` traga `starter-jdbc` +
PostgreSQL (e o `compose.yaml` suba o banco), o catálogo ainda **não** usa o banco — é
in-memory de propósito nesta semana. Durabilidade entre reinícios só virá quando o
`ProductRepository` tiver uma implementação `JdbcTemplate` gravando no PostgreSQL; aí o
estado vive no banco (fora da JVM) e sobrevive ao restart. Essa troca é exatamente o
motivo de o `ProductRepository` já ser uma interface.

## Observação de bônus

A app ecoa `X-Request-Id` em toda resposta (ex.: `X-Request-Id: 39c33fd4-...`), o mesmo
id que aparece nos logs com `method/path/status/durationMs` — útil para correlacionar uma
requisição `curl` com a linha de log dela.
