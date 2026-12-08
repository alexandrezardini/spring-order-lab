# spring-order-lab

Laboratório do PedidoLab. Nesta primeira semana a aplicação expõe um catálogo de
produtos em JSON sobre Spring MVC, com IDs gerados no servidor, validação de entrada,
resposta de erro padronizada e registro de requisições.

Base: Java 21 · Spring Boot 4.0.10 · Maven Wrapper.

## Pré-requisitos

- JDK 21 instalado e no `PATH` (`java -version`).
- Docker em execução (o `spring-boot-docker-compose` sobe PostgreSQL, Redis e Kafka ao
  rodar a aplicação; os testes usam Testcontainers).
- Não é necessário instalar o Maven: use sempre o wrapper (`./mvnw`).

## Maven Wrapper

Rode todos os comandos a partir da raiz do projeto. No Windows use `mvnw.cmd`.

```sh
./mvnw clean                 # limpa o diretório target/
./mvnw test                  # compila e roda os testes (format + nohttp no validate)
./mvnw verify                # ciclo completo de verificação
./mvnw spring-boot:run       # sobe a aplicação em http://localhost:8080
./mvnw package               # gera o JAR em target/
./mvnw spring-javaformat:apply   # aplica o Spring Java Format ao código
```

Dicas:

- Rodar uma única classe de teste: `./mvnw -Dtest=ProductControllerTests test`.
- O build falha no `validate` se o código estiver fora do formato; rode
  `spring-javaformat:apply` antes de commitar.

## Endpoints do catálogo

| Método | Caminho              | Descrição                         | Status           |
| ------ | -------------------- | --------------------------------- | ---------------- |
| GET    | `/api/products`      | Lista todos os produtos           | `200 OK`         |
| GET    | `/api/products/{id}` | Consulta um produto por ID        | `200` / `404`    |
| POST   | `/api/products`      | Cria um produto (ID no servidor)  | `201` / `400`    |
| GET    | `/actuator/health`   | Verificação de saúde do laboratório | `200 OK`       |

Erros seguem um corpo padronizado `{"code": "...", "message": "..."}` com os códigos
`VALIDATION_ERROR`, `MALFORMED_REQUEST` e `NOT_FOUND`. Cada resposta inclui o cabeçalho
`X-Request-Id`, também presente nos logs (`method`, `path`, `status`, `durationMs`,
`requestId`).

## Chamadas HTTP de exemplo

Com a aplicação no ar, use `requests/semana-01.http` (REST Client do VS Code ou HTTP
Client do IntelliJ). O arquivo cobre os casos de sucesso e de erro de cada endpoint.
