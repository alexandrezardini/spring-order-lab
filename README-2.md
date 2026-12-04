# Programa geral atualizado Spring

Este é um curso prático de **System Design com Java e Spring Boot**, organizado em **32 semanas** para um desenvolvedor que estuda **6 a 8 horas por semana**. Você parte de uma pasta vazia, cria uma API e evolui o mesmo projeto até uma compra distribuída com estoque, pagamento simulado, mensagens, acompanhamento de entrega, testes, telemetria e recuperação. Cada semana informa o estado inicial, o incremento, a teoria a estudar, código real de referência no GitHub, os passos de construção e os resultados necessários para avançar.

A sequência cobre os **28 temas da [grade pública da LINUXtips](https://linuxtips.io/descomplicando-o-system-design/)**, reorganizados pelas dependências da implementação. A duração de **192 a 256 horas** é uma estimativa desta trilha, não uma carga oficial do curso; domínio prévio e depuração podem exigir mais sessões. Fontes gerais consultadas em **2 de dezembro de 2026**; estrutura Spring Petclinic conferida em **4 de dezembro de 2026**, no commit `1a87d2987d2cb7bd4247859db286b068cad1c40c`. Referências JdbcTemplate e estrutura revisadas em **4 de dezembro de 2026**. Os exemplos externos foram pesquisados; os laboratórios e o PedidoLab são atividades que você executará, não um projeto já implementado ou uma combinação de dependências já compilada nesta pesquisa.

## O resultado que você construirá

O **PedidoLab** atenderá duas lojas: cadastrar produtos, consultar catálogo, comprar, reservar estoque, simular pagamento, registrar uma notificação e acompanhar a entrega. Clientes HTTP e scripts representarão web/mobile; pagamentos e notificações serão simulados localmente.

A base será Java 21, Spring Boot 4.0.10, Maven Wrapper, Spring MVC, JdbcTemplate, PostgreSQL, Redis, Apache Kafka, Docker Compose, JUnit e Testcontainers. A inicialização SQL acompanha o Petclinic na semana 02; Flyway entra na semana 03 para versionar a evolução do esquema. Java 21 é compatível com a versão proposta do [Spring Boot](https://docs.spring.io/spring-boot/4.0/system-requirements.html). Adapte os exemplos à base escolhida; não copie starters incompatíveis.

## Estrutura a criar durante as aulas

O [Spring Petclinic oficial](https://github.com/spring-projects/spring-petclinic/tree/1a87d2987d2cb7bd4247859db286b068cad1c40c/src) é a referência para **um projeto Maven com `pom.xml`, Maven Wrapper e `src` na raiz**, classe principal no pacote base e pacotes por funcionalidade. Essa será a estrutura do PedidoLab durante todo o programa. Para persistência, siga os exemplos de **JdbcTemplate** indicados abaixo: SQL escrito nos repositórios e mapeamento explícito dos resultados. O Petclinic usa MVC/Thymeleaf e IDs `Integer`; aqui, REST, UUID, centavos e tenants continuam adaptações do laboratório. O `pom.xml` consultado usa Java 17 e Boot 4.2.0; preserve Java 21 e Boot 4.0.10 desta trilha e o gerenciamento de versões do Boot.

Na semana 01, crie somente a aplicação e o catálogo em memória:

```text
pedidolab/
  pom.xml
  mvnw
  mvnw.cmd
  .mvn/wrapper/maven-wrapper.properties
  .editorconfig
  src/checkstyle/
  src/main/java/com/example/pedidolab/
    PedidoLabApplication.java
    catalog/
      Product.java
      ProductController.java
      ProductRepository.java
      InMemoryProductRepository.java
    system/                        erros/configuração, quando necessários
  src/main/resources/application.properties
  src/test/java/com/example/pedidolab/catalog/
    ProductControllerTests.java
  requests/semana-01.http
  docs/semanas/01.md
```

Na semana 02, mantenha o contrato `ProductRepository` e substitua a implementação ativa em memória por `JdbcProductRepository`. O pacote `catalog` passa a conter também `ProductRowMapper`, responsável por converter uma linha SQL em `Product`. São interfaces e classes escritas por você; o Spring injeta a implementação anotada com `@Repository`, e ela recebe `JdbcTemplate` pelo construtor. Modele o domínio com classes ou records simples, conforme o comportamento necessário; DTOs HTTP permanecem separados. SQL parametrizado fica no repositório, e as restrições do banco continuam nos scripts/migrações.

```text
pedidolab/                          mesma raiz da semana 01
  pom.xml
  mvnw
  mvnw.cmd
  .mvn/wrapper/maven-wrapper.properties
  docker-compose.yml               acrescentado na semana 02
  .editorconfig
  src/checkstyle/
  src/main/java/com/example/pedidolab/
    PedidoLabApplication.java
    catalog/
      Product.java
      ProductController.java
      ProductRepository.java
      JdbcProductRepository.java
      ProductRowMapper.java
    orders/                        a partir da semana 03
    inventory/                     a partir da semana 03
    payments/                      a partir da semana 06
    model/                         somente tipos compartilhados necessários
    system/                        configuração técnica
  src/main/resources/
    application.properties
    application-postgres.properties
    db/postgres/schema.sql         inicialização da semana 02
    db/postgres/data.sql            fixture inicial idempotente
    db/migration/                  Flyway assume o esquema na semana 03
  src/test/java/com/example/pedidolab/
    catalog/ProductControllerTests.java
    catalog/JdbcProductRepositoryTests.java
    orders/                        testes acompanham a funcionalidade
  src/test/resources/               somente quando houver fixtures/configuração
```

Crie os pacotes somente na aula indicada. Mantenha modelo, controlador, interface de repositório, implementação JDBC e mapeadores próximos da funcionalidade, como `catalog`, `orders` e `inventory`. `PlaceOrderService` entra na semana 04 para coordenar a transação de compra; consultas simples podem chamar a interface de repositório pelo controlador. `docs`, `requests`, `infra` e os scripts externos em `tests` são materiais adicionais dos laboratórios. Os contratos de eventos entram em `src/main/resources/contracts/events` na semana 08; o contrato gRPC entra em `src/main/proto` na 11. Esses acréscimos acompanham os assuntos estudados e não são apresentados como arquivos existentes no Petclinic.

**A aplicação principal permanece em `pedidolab/` até a semana 32.** Nas aulas de extração, crie projetos/repositórios independentes em pastas irmãs. Cada um recebe seu próprio `pom.xml`, wrapper, `src/main/java`, `src/main/resources` e `src/test/java`, com a mesma organização interna do Petclinic:

```text
<pasta local de estudos>/           apenas agrupa checkouts; não tem POM pai
  pedidolab/                       aplicação principal, chamada commerce no sistema
  pedidolab-payments/              projeto separado, criado na semana 07
  pedidolab-worker/                projeto separado, criado na semana 08
  pedidolab-inventory/             projeto separado, criado na semana 11
  pedidolab-bff/                   projeto separado, criado na semana 14
```

`commerce` é o nome lógico do serviço principal no Compose e nas imagens; seu código continua no `src` da raiz de `pedidolab`. A extração de serviços é uma evolução do programa de System Design; o Petclinic original continua sendo a referência de estrutura de cada aplicação. O Compose principal, perfis de laboratório e documentação ficam em `pedidolab`. A partir da semana 07, registre em `docs/repositories.md` as URLs e commits exatos dos projetos extraídos e as versões dos contratos que reproduzem cada entrega. A revisão do PedidoLab é identificada pela tag semanal que contém esse documento. Cada projeto deve compilar isoladamente. Compartilhe contratos versionados, preservando a propriedade dos dados e repositórios de cada serviço. O BFF usa clientes HTTP e não precisa de dependências JDBC.

## Referências de estrutura e de persistência

Use o Petclinic para organização Maven, pacotes, recursos e testes MVC. Para o acesso ao banco, use os guias oficiais de JdbcTemplate; os links de código abaixo estão fixados nas revisões consultadas.

| Arquivo real | Aplicação ao PedidoLab | Quando |
|---|---|---|
| [pom.xml](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/pom.xml) e [Maven Wrapper](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.mvn/wrapper/maven-wrapper.properties) | Projeto Maven único na raiz de cada aplicação; dependências JDBC definidas nesta trilha | 01 em diante |
| [PetClinicApplication.java](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/PetClinicApplication.java) | Classe principal no pacote base; funcionalidades abaixo dele | 01 |
| [OwnerController.java](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java) | Injeção por construtor e proximidade da funcionalidade; adaptar para HTTP/JSON e nossa interface de repositório | 01–02 |
| [RelationalDataAccessApplication.java](https://github.com/spring-guides/gs-relational-data-access/blob/0fc4abb8d69547c3f82eb0e834665b575ebf75e3/complete/src/main/java/com/example/relationaldataaccess/RelationalDataAccessApplication.java) | `JdbcTemplate`, parâmetros e mapeamento de resultados; extrair essas operações para `JdbcProductRepository` | 02–03 |
| [Customer.java](https://github.com/spring-guides/gs-relational-data-access/blob/0fc4abb8d69547c3f82eb0e834665b575ebf75e3/complete/src/main/java/com/example/relationaldataaccess/Customer.java) | Record simples; adaptar tipos e comportamento para UUID/centavos | 02 |
| [application-postgres.properties](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/application-postgres.properties) | Perfil e variáveis de conexão; usar configurações JDBC desta trilha | 02 |
| [schema.sql](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/db/postgres/schema.sql) e [data.sql](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/resources/db/postgres/data.sql) | SQL inicial idempotente; Flyway assume a evolução na semana 03 | 02–03 |
| [OwnerControllerTests.java](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java) | MockMvc, contratos HTTP e validação no pacote da funcionalidade | 01; ampliar na 30 |
| [BookingService.java](https://github.com/spring-guides/gs-managing-transactions/blob/e026425c7bfedb611ceef87fa80cbae3fb2398c1/complete/src/main/java/com/example/managingtransactions/BookingService.java) e [AppRunner.java](https://github.com/spring-guides/gs-managing-transactions/blob/e026425c7bfedb611ceef87fa80cbae3fb2398c1/complete/src/main/java/com/example/managingtransactions/AppRunner.java) | Transações JdbcTemplate e asserções de rollback; converter o cenário em testes de integração | 04 |
| [.editorconfig](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/.editorconfig) e [nohttp-checkstyle.xml](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/checkstyle/nohttp-checkstyle.xml) | Formatação e regras de verificação versionadas com o POM | 01 em diante |

O exemplo `RelationalDataAccessApplication` demonstra o mecanismo em um `CommandLineRunner`; nesta trilha, mova consultas e escritas para repositórios. A estrutura é criada pelos scripts idempotentes e depois pelo Flyway, preservando os dados entre reinícios. O `RowMapper` do guia aparece como lambda; extraí-lo para `ProductRowMapper` é uma decisão de organização do PedidoLab. `AppRunner` demonstra asserções em execução, não é um teste JUnit. Os testes do PedidoLab serão escritos em `src/test/java`, usando PostgreSQL descartável e os contratos da aplicação.

Para teoria, consulte [JdbcTemplate e RowMapper](https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html), [conexões e transações JDBC](https://docs.spring.io/spring-framework/reference/data-access/jdbc/connections.html), [configuração SQL do Boot 4.0](https://docs.spring.io/spring-boot/4.0/reference/data/sql.html) e [@JdbcTest no Boot 4.0](https://docs.spring.io/spring-boot/4.0/api/java/org/springframework/boot/jdbc/test/autoconfigure/JdbcTest.html). No `pom.xml`, use `spring-boot-starter-jdbc`, driver PostgreSQL em runtime e `spring-boot-starter-jdbc-test` com escopo test, conforme os [starters do Boot 4.0](https://docs.spring.io/spring-boot/4.0/reference/using/build-systems.html). O alvo é `JdbcTemplate` com interfaces implementadas manualmente; Spring Data JDBC e `JdbcClient` são APIs diferentes e não fazem parte desta escolha.

Execute `./mvnw verify` e `./mvnw spring-boot:run` na raiz de `pedidolab` durante todo o programa. A partir da semana 02, use `./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres`. Para um serviço extraído, execute o wrapper na raiz do projeto correspondente, por exemplo `pedidolab-payments`. No Windows, use `mvnw.cmd`. Configure formatação e Checkstyle no ciclo `validate`, e use `./mvnw spring-javaformat:apply` para formatar. A partir da 07, gere imagens com `./mvnw spring-boot:build-image -Dspring-boot.build-image.imageName=pedidolab/commerce:semana-07`, ajustando o nome e a tag nos projetos extraídos. Defina Java 21 no build e confira a versão no resultado. Execute `docker compose -f docker-compose.yml up -d` na raiz de `pedidolab`; os nomes de imagem no Compose devem coincidir com os builds. Estes comandos são atividades a executar; não representam um projeto compilado durante a elaboração do programa.

## Contratos que permanecem coerentes

Use centavos inteiros, quantidades positivas e preço determinado pelo servidor. Catálogo e pedido possuem tenant desde o início; até a semana 12, a identidade de laboratório é fixa. Na 13, credenciais de gateway identificam `shopA`/`shopB`; o servidor deriva o tenant dessa identidade e rejeita tentativas de substituí-lo pelo corpo ou cabeçalho do cliente.

Exemplo de compra, usando o ID do produto de 1.000 centavos carregado na fixture e `Idempotency-Key` estável:

```json
{"items":[{"productId":"00000000-0000-0000-0000-000000000001","quantity":2}]}
```

No fluxo assíncrono final, `POST /orders` retorna **202 Accepted** com uma resposta como:

```json
{"id":"00000000-0000-0000-0000-000000001001","status":"PENDING","totalCents":2000}
```

`GET /orders/{id}` mostrará `CONFIRMED` quando estoque e pagamento forem conhecidos e consistentes, ou `CANCELLED` após rejeição e compensação. Nas aulas iniciais, a conclusão ainda pode ocorrer na própria requisição; documente a mudança do contrato quando introduzir processamento assíncrono. Timeout deixa resultado desconhecido e pedido pendente; reconciliação consulta a mesma operação remota, sem criar outra cobrança.

O inventory controla `RESERVED → CONSUMED` por `ConfirmReservation` e `RESERVED → RELEASED` por liberação; repetições não alteram saldos novamente. Na saga, `FINALIZE_STOCK` consome a reserva após pagamento aprovado e antes de confirmar o pedido. Timeout nessa etapa mantém `PENDING` para reconciliação, sem liberar estoque ou estornar cegamente. Cada serviço acessa somente seus dados. Inicialmente, um servidor PostgreSQL pode hospedar bases/roles separados: isso representa propriedade de dados, não alta disponibilidade. Células terão instâncias separadas. O publicador da outbox roda no serviço dono da transação; inbox e efeito do consumidor são gravados juntos no banco desse consumidor.

## Dados e invariantes usados nos exercícios

Antes de cada cenário, carregue uma fixture conhecida: `shopA`, produto `SKU-1` a **1.000 centavos** com **dez unidades** e `SKU-2` a **2.500 centavos** com **cinco unidades**. Na fixture, use os UUIDs terminados em `0001` e `0002` mostrados no formato completo do exemplo de compra; produtos criados por API recebem novos IDs. A segunda loja, `shopB`, entra nos cenários de isolamento da semana 13. Use `long` para centavos e valide overflow de soma/multiplicação; o preço vem do catálogo no servidor, nunca de um valor arbitrário enviado pelo cliente.

Quatro invariantes guiam os testes: **estoque nunca negativo; uma operação não cobra duas vezes; pedido confirmado tem pagamento aprovado e reserva consumida; uma loja não acessa os dados de outra**. A condição de tenant fixo das primeiras semanas é substituída pela identidade autenticada na semana 13. Dados e saldos são reinicializados entre testes para que cada resultado tenha uma causa conhecida.

## Como executar cada semana

Cada semana tem três aulas: leitura orientada, construção guiada e desafio com verificação. Execute os passos numerados na ordem; preserve o comportamento e os testes anteriores, salvo mudanças de contrato explicitamente indicadas. Os blocos somam aproximadamente **6,5 a 8 horas**; quando a semana ocupar menos de oito, use o restante para depurar e revisar. Se um critério não passar, conclua essa correção antes de avançar. A semana de Kubernetes prevê preparação adicional caso os conceitos básicos sejam novos.

Antes de rodar um desafio, escreva a previsão. Depois guarde resultado observado, consulta/teste que o comprova e explicação da diferença. Faça uma repetição sem seguir as notas e responda à pergunta teórica. Registre em `docs/semanas/XX.md` as decisões e evidências; pastas complementares de resultados brutos ficam dentro de `docs/semanas/XX/`. Cada tag `semana-XX` marca uma entrega que você consegue reproduzir.

## Como guardar e executar a evolução

Feche cada semana com testes, tag `semana-XX` e `docs/semanas/XX.md`: hipótese, passos, resultado observado, limites e decisão. Ao alterar contratos, atualize seus testes explicitamente. A partir da primeira extração, cada tag do PedidoLab aponta em `docs/repositories.md` para as revisões reproduzíveis dos projetos relacionados. Na entrega final, uma execução básica pelo Compose do PedidoLab deve demonstrar a compra inteira. Mesh, réplica, sharding e células ficam em perfis reproduzíveis separados: escolha o experimento, preserve a aplicação principal e registre como ativar e voltar à base.

## Calendário de construção

| Semana | Incremento entregue |
|---:|---|
| 01 | API de produtos, erros e testes HTTP |
| 02 | PostgreSQL, inicialização SQL e persistência |
| 03 | Pedidos, itens, estoque e índices |
| 04 | Reserva transacional e idempotência |
| 05 | Cache Redis e invalidação |
| 06 | Primeira compra completa no monólito |
| 07 | Pagamento HTTP com dados próprios |
| 08 | Kafka e notificações assíncronas |
| 09 | Outbox, inbox e recuperação de mensagens |
| 10 | Consumidores concorrentes com limites |
| 11 | Estoque remoto com contrato gRPC |
| 12 | Réplicas da API atrás de NGINX |
| 13 | Gateway e isolamento das duas lojas |
| 14 | BFFs web/mobile e revisão integrada |
| 15 | Linha de base e alternativas de escala |
| 16 | Particionamento e experimento de shards |
| 17 | Réplica, atraso e garantias de leitura |
| 18 | Projeção CQRS reconstruível |
| 19 | Saga persistente e compensações |
| 20 | Entrega reconstruída por eventos |
| 21 | Timeouts, repetição e circuit breaker |
| 22 | Isolamento de recursos por operação |
| 23 | Perfil Kubernetes com service mesh |
| 24 | Publicação gradual, rollback e flags |
| 25 | Demanda, capacidade e objetivos locais |
| 26 | Testes de carga, saturação e recuperação |
| 27 | Células por grupos de lojas |
| 28 | Backup, restauração e RPO/RTO medidos |
| 29 | Métricas, logs, traces e alertas |
| 30 | Integração e critérios de aceitação |
| 31 | Ensaio final de falhas e recuperação |
| 32 | Reprodução do zero e defesa arquitetural |

## Semana 01 — Crie o repositório e a primeira API

**Você começa:** sem projeto. **Você termina:** catálogo HTTP em memória, testes e um comando documentado para iniciar a aplicação.

**Aula 1 — Teoria e código de referência, 1h30.** No [guia oficial REST do Spring](https://spring.io/guides/gs/rest-service/), leia representação do recurso e controlador. Na [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110.html), consulte métodos GET/POST e respostas 200/201/400/404. Para o estabelecimento da conexão, consulte os conceitos de TCP na [RFC 9293](https://www.rfc-editor.org/rfc/rfc9293.html). Examine `GreetingController` e `Greeting` no [exemplo completo em Java](https://github.com/spring-guides/gs-rest-service/tree/main/complete). Para a organização do código, examine também [PetClinicApplication](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/PetClinicApplication.java) e [OwnerController](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java) do Petclinic; adapte seus pacotes por funcionalidade para produtos e mantenha o contrato REST do guia.

**Aula 2 — Construção guiada, 3h30.**

1. Gere a aplicação na raiz `pedidolab/` pelo Spring Initializr com Java 21, Maven, Spring Web, Validation e Actuator. Fixe Spring Boot 4.0.10, preserve `pom.xml`, `mvnw`, `mvnw.cmd` e `.mvn/wrapper`; coloque `PedidoLabApplication` em `com.example.pedidolab`. Configure `.editorconfig`, Spring Java Format e Checkstyle com suas regras em `src/checkstyle`, seguindo os arquivos de referência. Execute `./mvnw verify`.
2. Crie `Product`, `ProductController`, a interface própria `ProductRepository` e `InMemoryProductRepository` no pacote `catalog`, carregando os dois produtos da fixture. Injete a interface pelo construtor do controlador e implemente-a no repositório em memória. Mantenha DTOs JSON separados quando necessário. A implementação JDBC será introduzida na semana 02.
3. Implemente listagem, consulta por ID e criação; gere IDs no servidor. Retorne JSON e códigos HTTP coerentes.
4. Rejeite nome vazio, preço negativo e conteúdo inválido. Padronize uma resposta de erro com código e mensagem.
5. Registre método, caminho, código de resposta, duração e identificador de requisição; exponha apenas a verificação de saúde necessária ao laboratório.
6. Crie testes HTTP para sucesso e erro em `src/test/java/com/example/pedidolab/catalog`, usando MockMvc e [OwnerControllerTests](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java) como referência. Salve chamadas em `requests/semana-01.http` e escreva o início do README com os comandos do Maven Wrapper.

**Aula 3 — Desafio e verificação, 1h30.** Com `curl -v`, compare API ativa, porta sem processo e nome de domínio inexistente. Desenhe DNS → TCP → HTTP; diferencie erro de resolução, recusa da conexão e resposta HTTP.

**Critérios de aceite:** dado o catálogo inicial, listar retorna exatamente dois produtos; dado um ID inexistente, consultar retorna 404; dado preço negativo, criar retorna 400 sem alterar o catálogo; dada uma aplicação reiniciada, o produto criado em memória desaparece, e você explica por quê.

**Entregue:** tag `semana-01`, README e testes. **Explique sem consulta:** por que um HTTP 500 prova que a requisição chegou mais longe que uma falha de DNS? Para aprofundar DNS, consulte conceitos e resolução na [RFC 1034](https://www.rfc-editor.org/rfc/rfc1034.html).

## Semana 02 — Faça o catálogo sobreviver a reinícios

**Você começa:** catálogo em memória. **Você termina:** os mesmos endpoints usando PostgreSQL, JdbcTemplate e inicialização SQL reproduzível.

**Aula 1 — Teoria e código, 1h30.** Leia consultas, parâmetros e mapeamento no [guia JDBC do Spring](https://spring.io/guides/gs/relational-data-access/) e configuração de conexão em [SQL no Boot 4.0](https://docs.spring.io/spring-boot/4.0/reference/data/sql.html). Examine [RelationalDataAccessApplication](https://github.com/spring-guides/gs-relational-data-access/blob/0fc4abb8d69547c3f82eb0e834665b575ebf75e3/complete/src/main/java/com/example/relationaldataaccess/RelationalDataAccessApplication.java) e [Customer](https://github.com/spring-guides/gs-relational-data-access/blob/0fc4abb8d69547c3f82eb0e834665b575ebf75e3/complete/src/main/java/com/example/relationaldataaccess/Customer.java): extraia as operações de `JdbcTemplate` para seu repositório, preservando os scripts SQL idempotentes desta aula. Para armazenamento, leia persistência em [Docker Volumes](https://docs.docker.com/engine/storage/volumes/) e o quadro comparativo de [RAID no OSTEP](https://pages.cs.wisc.edu/~remzi/OSTEP/file-raid.pdf).

**Aula 2 — Construção guiada, 3h30.**

1. Crie `docker-compose.yml` na raiz com PostgreSQL, volume nomeado e verificação de saúde, seguindo a posição do arquivo no Petclinic. Registre a versão da imagem e use credenciais exclusivas do laboratório.
2. No `pom.xml`, adicione `org.springframework.boot:spring-boot-starter-jdbc` com o escopo padrão de compilação e `org.postgresql:postgresql` com escopo runtime, mantendo as versões gerenciadas pelo Boot. Configure `application.properties` e `application-postgres.properties`, com `spring.datasource.url`, `spring.datasource.username` e `spring.datasource.password` recebidos por variáveis de ambiente. No perfil PostgreSQL, configure `spring.sql.init.mode=always`, `spring.sql.init.schema-locations=classpath:db/postgres/schema.sql` e `spring.sql.init.data-locations=classpath:db/postgres/data.sql`.
3. Crie `src/main/resources/db/postgres/schema.sql` com `products`, UUID, `tenant_id`, chave primária e restrições de preço. Use DDL idempotente, sem DROP; crie `data.sql` com a fixture inserida apenas se ausente. Dados de desenvolvimento não devem sobrescrever preço/estoque já alterados; a reinicialização de cenários é uma ação explícita de teste.
4. Mantenha `Product` como modelo Java simples. Implemente a interface `ProductRepository` em `JdbcProductRepository`, anotado com `@Repository` e recebendo `JdbcTemplate` pelo construtor. Crie `ProductRowMapper` no mesmo pacote `catalog`; escreva SELECT/INSERT/UPDATE com parâmetros `?` e filtro de tenant. Gere UUID na aplicação antes de inserir, trate ausência como resultado vazio e confira a quantidade de linhas alteradas. Remova a implementação em memória do perfil principal. Preserve Bean Validation e restrições no banco; SQL fica no repositório, nunca no controlador.
5. Preserve os contratos HTTP e crie `catalog/JdbcProductRepositoryTests` em `src/test/java`. Adicione o starter de testes JDBC e use [@JdbcTest](https://docs.spring.io/spring-boot/4.0/api/java/org/springframework/boot/jdbc/test/autoconfigure/JdbcTest.html) com `@Import(JdbcProductRepository.class)`, pois o teste JDBC não descobre automaticamente seus componentes. Conecte PostgreSQL descartável por Testcontainers/`@ServiceConnection`, mantenha `@AutoConfigureTestDatabase(replace = NONE)` e ative o perfil de inicialização correto. Importe também o mapper se ele for um bean. Verifique inserção, mapeamento de UUID/centavos, busca ausente e filtro de tenant no banco real.
6. Registre inserção, consulta e reinício: recrie o contêiner apontando para o mesmo volume, sem apagar o volume.

**Aula 3 — Desafio e verificação, 1h30.** Cadastre 100 produtos sintéticos e registre o tempo total de inserção e leitura. Compare esses valores com os da memória, reconhecendo que esse ensaio não mede isoladamente o disco. Desenhe onde ficam dados, processo do banco e volume. Em folha, compare capacidade útil e falhas toleradas de RAID 0/1/5/10.

**Critérios de aceite:** produto criado permanece após reiniciar aplicação e banco; ambiente com banco vazio cria o esquema pelos scripts SQL; aplicação não recria nem apaga tabelas a cada início; senha incorreta impede a conexão e produz diagnóstico compreensível.

**Entregue:** tag `semana-02`, Compose, perfil PostgreSQL e scripts SQL. **Explique:** por que volume persistente, réplica, RAID e backup resolvem problemas diferentes? Medir IOPS com fio é extensão, em arquivos descartáveis; não é necessário configurar RAID físico.

## Semana 03 — Modele pedidos e examine as consultas

**Você começa:** catálogo persistente. **Você termina:** esquema de pedidos, itens e estoque; consulta de pedido e consultas com planos registrados.

**Aula 1 — Teoria e código, 1h30.** Leia chaves e restrições em [Constraints do PostgreSQL](https://www.postgresql.org/docs/current/ddl-constraints.html) e análise do plano em [Using EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html). Releia `query` e o mapeamento de linhas em [RelationalDataAccessApplication](https://github.com/spring-guides/gs-relational-data-access/blob/0fc4abb8d69547c3f82eb0e834665b575ebf75e3/complete/src/main/java/com/example/relationaldataaccess/RelationalDataAccessApplication.java); adapte-os para consultar pedido e itens explicitamente. Para paginação SQL, consulte [LIMIT e OFFSET](https://www.postgresql.org/docs/current/queries-limit.html). Leia também a seção Flyway de [inicialização de banco no Boot](https://docs.spring.io/spring-boot/4.0/how-to/data-initialization.html). Flyway continua sendo a extensão deste programa para evolução do esquema.

**Aula 2 — Construção guiada, 3h30.**

1. Desenhe `products`, `inventory`, `orders` e `order_items`, incluindo chaves de tenant e relacionamento de cada registro.
2. Adicione Flyway e seu suporte PostgreSQL compatíveis com o Boot. Em `src/main/resources/db/migration`, crie `V1__catalog.sql` equivalente ao esquema da semana 02 e `V2__orders_inventory.sql` com quantidades positivas, estoque disponível não negativo e preço de item em centavos. Desative o inicializador anterior substituindo `spring.sql.init.mode=always` por `spring.sql.init.mode=never` em `application-postgres.properties`; nenhum perfil deve reativar o inicializador antigo. Banco vazio executa V1 e V2; para o banco existente, confira o esquema, faça backup e registre uma baseline explícita na versão 1 antes de V2. Não habilite baseline automático indiscriminado. Retire os scripts antigos do caminho de execução; a fixture de desenvolvimento passa a ser uma carga explícita após migrações. Guarde no item o preço observado na compra.
3. Crie modelos Java, interfaces próprias `OrderRepository`/`InventoryRepository` e implementações `JdbcOrderRepository`/`JdbcInventoryRepository` nos pacotes `orders` e `inventory`. Mantenha SQL e RowMappers nesses pacotes. Busque pedido e itens explicitamente, agrupando os resultados e montando o DTO antes de responder. Na listagem, pagine pedidos com ORDER BY determinístico, incluindo ID como desempate, e LIMIT/OFFSET parametrizados; carregue os itens dos pedidos selecionados sem consulta por item. Relacionamentos são representados por IDs e consultas explícitas.
4. Use um seed para criar pedidos fictícios. Implemente `GET /orders/{id}` e listagem paginada por estado e período. A criação transacional real virá na próxima semana.
5. Gere uma massa sintética suficiente para comparar `EXPLAIN (ANALYZE, BUFFERS)` antes e depois de um índice em tenant, estado e data; registre também o tamanho do índice.
6. Escreva testes de mapeamento, paginação e restrições; confirme que um preço atual de catálogo não reescreve o preço histórico de um item. Teste a migração de banco vazio e a evolução do banco da semana 02, preservando os registros existentes e chegando ao mesmo esquema.

**Aula 3 — Desafio e verificação, 1h30.** Tente inserir item sem pedido, quantidade zero e referência a produto inexistente. Compare consulta por ID e relatório por período. Escolha um índice para manter e um para rejeitar, justificando custo de escrita e espaço.

**Critérios de aceite:** dados inválidos são rejeitados pelo banco; consultar o pedido retorna itens e total correto; mudar o catálogo não altera o histórico; a paginação não repete nem omite registros no conjunto estático usado no teste. O índice não precisa ser mais rápido em uma tabela pequena: o critério é explicar o plano observado.

**Entregue:** tag `semana-03`, diagrama e relatório antes/depois. **Explique:** que problema apareceria se o total histórico fosse recalculado sempre pelo preço atual?

## Semana 04 — Crie pedidos sem vender estoque duas vezes

**Você começa:** esquema e leitura de pedidos. **Você termina:** criação atômica de pedido e reserva de estoque, com repetição segura do pedido HTTP.

**Aula 1 — Teoria e código, 1h30.** Leia rollback no [guia de transações Spring](https://spring.io/guides/gs/managing-transactions/) e Read Committed/bloqueios em [Transaction Isolation do PostgreSQL](https://www.postgresql.org/docs/current/transaction-iso.html). Examine o método anotado em [BookingService.java](https://github.com/spring-guides/gs-managing-transactions/blob/e026425c7bfedb611ceef87fa80cbae3fb2398c1/complete/src/main/java/com/example/managingtransactions/BookingService.java). Use ACID para descrever as invariantes; CAP/PACELC serão retomados com réplicas na semana 17.

**Aula 2 — Construção guiada, 4h.**

1. Implemente `PlaceOrderService` dentro de `orders`, chamado por `POST /orders`, com itens agrupados por produto e validação de quantidade. O serviço aparece agora porque orquestra uma operação de negócio; injete seus colaboradores pelo construtor.
2. Delimite com `@Transactional` o método público de `PlaceOrderService`, chamado pelo controlador por meio do bean Spring. Ele obtém preços, reserva estoque e grava pedido `PENDING`, itens e idempotência. Todos os repositórios usam JdbcTemplate com o mesmo DataSource e gerenciador de transações JDBC. Faça UPDATE condicional de estoque ou bloqueios SQL explícitos, sempre na mesma ordem de produtos; confira as linhas afetadas. Uma atualização apenas do objeto Java não grava o banco: cada mudança exige SQL explícito.
3. Se qualquer item faltar, lance a falha que desfaz toda a transação; mapeie a insuficiência para 409. Não deixe um pedido parcial.
4. Crie `reservations` com chave por pedido/produto e estado, preparando a futura confirmação ou liberação.
5. Exija `Idempotency-Key`; persista chave por tenant, assinatura canônica da requisição e ID do pedido na mesma transação. Use unicidade no banco, não apenas uma consulta anterior ao INSERT.
6. Crie testes de concorrência com PostgreSQL e um ponto controlado de falha entre reserva e gravação, habilitado somente nos testes. Dispare requisições/transações reais e separadas e confira o estado após commit ou rollback; o rollback automático de um teste JDBC isolado não comprova concorrência nem o commit da aplicação.

**Aula 3 — Desafio e verificação, 1h30.** Ajuste a fixture para uma unidade e dispare 20 compras simultâneas com chaves distintas. Depois, envie 20 cópias da mesma compra com a mesma chave. Compare quantidade de pedidos, estoque e reservas no SQL.

**Critérios de aceite:** uma unidade aceita apenas uma reserva; falha intermediária não altera estoque nem cria pedido; mesma chave e mesmo corpo retorna o mesmo ID; mesma chave com corpo diferente retorna 409; estoque jamais fica negativo.

**Entregue:** tag `semana-04` e testes reproduzíveis. **Explique:** por que verificar estoque em Java e só depois atualizá-lo não evita corrida entre duas instâncias?

## Semana 05 — Acelere o catálogo sem confiar no cache para vender

**Você começa:** pedidos e reservas consistentes. **Você termina:** leitura de produtos com Redis e política explícita de expiração, invalidação e fallback.

**Aula 1 — Teoria e código, 1h30.** Estude a sequência de [Cache-Aside](https://learn.microsoft.com/en-us/azure/architecture/patterns/cache-aside) e TTL/prefixos em [Redis Cache do Spring Data](https://docs.spring.io/spring-data/redis/reference/redis/redis-cache.html). Compare `SimpleBookRepository` e configuração no [exemplo Java gs-caching](https://github.com/spring-guides/gs-caching/tree/main/complete). O exemplo ensina a abstração; Redis será sua implementação externa. Compare ainda o uso de `@Cacheable` em [VetRepository](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/main/java/org/springframework/samples/petclinic/vet/VetRepository.java) do Petclinic; a política Redis e a invalidação deste exercício continuam específicas do PedidoLab.

**Aula 2 — Construção guiada, 3h30.**

1. Acrescente Redis ao Compose e mantenha seu uso restrito à leitura de produtos.
2. Defina uma chave com tenant e produto; configure TTL inicial de 30 segundos e serialização documentada.
3. Faça cache-aside: ler cache, consultar PostgreSQL em miss, preencher cache. Acrescente contadores simples de hits, misses e consultas ao banco.
4. Crie `PATCH /products/{id}`; atualize PostgreSQL e invalide após o commit. Documente a janela de inconsistência e o TTL como limite de recuperação.
5. Se Redis estiver indisponível, permita consultar o banco com timeout curto e registre a degradação. Não falhe a compra apenas porque o cache caiu.
6. Preserve preços históricos e reserva no banco. A verificação de estoque para efetivar a compra nunca usa o valor possivelmente antigo do cache.

**Aula 3 — Desafio e verificação, 1h30.** Consulte o mesmo produto 100 vezes, compare cache frio e quente e altere o preço. Pare Redis e repita. Envie consultas concorrentes após expiração para observar o pico de misses; proteção contra stampede fica como extensão.

**Critérios de aceite:** consultas repetidas reduzem acessos ao banco; atualização sequencial seguida de consulta apresenta o preço novo; queda do cache permite leitura pelo banco; chaves de lojas diferentes não colidem. Registre separadamente o resultado de concorrência, que pode expor uma janela de dado antigo.

**Entregue:** tag `semana-05`, números e contrato de validade. **Explique:** por que invalidar após commit reduz um problema, mas não cria uma transação atômica entre Redis e PostgreSQL?

## Semana 06 — Complete a primeira compra dentro do monólito

**Você começa:** catálogo, criação de pedido e reserva. **Você termina:** fluxo completo de aprovação ou rejeição de pagamento fictício, com fronteiras internas preparadas para extração.

**Aula 1 — Teoria e código, 1h30.** Leia API pública/internals em [Spring Modulith Fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html) e [Bounded Context](https://martinfowler.com/bliki/BoundedContext.html). Examine os módulos de pedido/estoque e `ModularityTests` no [spring-modulith-example-full](https://github.com/spring-projects/spring-modulith/tree/main/spring-modulith-examples/spring-modulith-example-full). Adotar a biblioteca é opcional; aplicar limites claros é o exercício obrigatório.

**Aula 2 — Construção guiada, 3h30.**

1. Refine os pacotes já criados `catalog`, `orders` e `inventory`; acrescente `payments`, todos sob `com.example.pedidolab`, na aplicação Maven única. Declare interfaces públicas para reservar/liberar estoque e autorizar pagamento, mantendo a organização por funcionalidade do Petclinic.
2. Substitua acesso entre repositórios de módulos por essas interfaces. Desenhe a direção das dependências e remova ciclos.
3. Implemente `PaymentSimulator` em processo, com aprovação ou rejeição determinística por fixture; grave um resultado de pagamento por operação.
4. Evolua a compra: aprovar confirma pedido e consome a reserva; rejeitar cancela e libera a reserva. Repetir a mesma operação não cria outra cobrança nem outra liberação.
5. Crie cenários completos que atravessam HTTP, aplicação e banco. Use dados sintéticos e restaure a fixture entre cenários.
6. Atualize README com cadastro → compra → consulta e faça uma decisão arquitetural explicando por que esses módulos ainda compartilham processo.

**Aula 3 — Desafio e verificação, 1h30.** Execute a primeira demonstração completa sem intervenção manual no banco. Uma pessoa usando somente o README deve conseguir comprar dois produtos, observar uma rejeição e conferir o estoque.

**Critérios de aceite:** aprovação retorna pedido confirmado e uma cobrança fictícia; rejeição não deixa reserva presa; repetir cancelamento não aumenta estoque novamente; reiniciar a aplicação preserva pedido e resultado; os testes anteriores continuam passando.

**Entregue:** tag `semana-06`, diagrama e demonstração. **Explique:** qual requisito justificaria separar pagamentos em outro processo, e que nova classe de falha essa decisão introduziria?

## Semana 07 — Extraia pagamentos para uma chamada HTTP

**Você começa:** pagamento interno. **Você termina:** aplicação `payments` independente, com dados próprios e tratamento explícito de resposta desconhecida.

**Aula 1 — Teoria e código, 1h30.** Leia criação de cliente, erros e request factory em [REST Clients do Spring](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html) e a semântica de [APIs idempotentes da AWS](https://aws.amazon.com/builders-library/making-retries-safe-with-idempotent-APIs/). Examine a chamada HTTP em [gs-consuming-rest/complete](https://github.com/spring-guides/gs-consuming-rest/tree/main/complete); utilize `RestClient` na integração própria.

**Aula 2 — Construção guiada, 4h.**

1. Mantenha `pedidolab/pom.xml`, wrapper e `pedidolab/src` na raiz original. Crie o projeto/repositório independente `pedidolab-payments` em uma pasta irmã, com a mesma base Java/Boot, wrapper, `pom.xml` e estrutura `src` do Petclinic. Mova o simulador e sua persistência JdbcTemplate para esse projeto, com banco/credencial próprios. Execute `./mvnw verify` e `./mvnw spring-boot:build-image -Dspring-boot.build-image.imageName=pedidolab/commerce:semana-07` em `pedidolab`; execute os mesmos objetivos em `pedidolab-payments`, usando a imagem `pedidolab/payments:semana-07`. Fixe Java 21, injete configuração pelo ambiente e referencie essas imagens no Compose da raiz de `pedidolab`. Registre URL e commit do projeto extraído em `docs/repositories.md`, identifique o PedidoLab pela tag semanal e documente os comandos de ambos no README; cada build deve funcionar sem depender do checkout do outro projeto.
2. Implemente `POST /payments` e consulta por operação. A chave de operação deriva de tenant e pedido; persista assinatura dos parâmetros e resultado em uma transação.
3. Troque somente o adapter de `PaymentPort` no commerce por HTTP. Nenhum serviço pode consultar diretamente as tabelas do outro.
4. Efetive a transação local que mantém a reserva `RESERVED` e o pedido `PENDING` antes da chamada de rede; evite segurar transação e conexão JDBC enquanto espera pagamento remoto.
5. Configure limites de conexão e leitura. Resultado aprovado ou rejeitado atualiza o pedido; timeout mantém `PENDING`, com motivo e operação rastreável.
6. Crie uma ação de reconciliação de laboratório que consulta a mesma operação e finaliza o pedido. Não gere nova chave ao tentar resolver um timeout.

**Aula 3 — Desafio e verificação, 1h30.** Ative uma falha controlada que persiste a aprovação e atrasa a resposta além do timeout. Reconcilie após retomar o serviço. Reinicie payments e repita a consulta.

**Critérios de aceite:** confirmação normal funciona; timeout não é tratado como prova de rejeição; reconciliar encontra a cobrança já feita e confirma o mesmo pedido; repetir operação não cobra novamente; indisponibilidade de payments não impede consultar catálogo.

**Entregue:** tag `semana-07` e contrato HTTP. **Explique:** em que instante o cliente perde a certeza sobre o resultado, mesmo quando o servidor concluiu sua transação?

## Semana 08 — Acrescente notificações por mensagens

**Você começa:** compra com pagamento remoto. **Você termina:** evento de pedido confirmado e worker independente que grava uma notificação fictícia.

**Aula 1 — Teoria e código, 1h30.** Leia tópicos, publicação e consumo no [guia inicial do Apache Kafka](https://kafka.apache.org/quickstart/) e grupos de consumidores e confirmação de offsets em [Message Listener Containers do Spring Kafka](https://docs.spring.io/spring-kafka/reference/kafka/receiving-messages/message-listener-container.html). Examine o produtor em [Controller.java](https://github.com/spring-projects/spring-kafka/blob/main/samples/sample-01/src/main/java/com/example/Controller.java) e o listener em [Application.java, do exemplo oficial Spring Kafka](https://github.com/spring-projects/spring-kafka/blob/main/samples/sample-01/src/main/java/com/example/Application.java); adapte a confirmação do offset para depois do processamento persistido.

**Aula 2 — Construção guiada, 3h30.**

1. Adicione Kafka ao Compose com volume persistente, crie o tópico `orders` com oito partições e retenção suficiente para os desafios. Configure o grupo de consumidores `notifications`, com `auto.offset.reset=earliest` quando não houver offset salvo.
2. Defina envelope JSON com `eventId`, `type`, `version`, `tenantId`, `aggregateId` e `occurredAt`. Crie `src/main/resources/contracts/events/` no PedidoLab e grave um exemplo versionado; os consumidores mantêm a versão de contrato correspondente em seus recursos de teste. Compartilhe apenas contratos de integração, preservando modelos internos e repositórios de cada serviço.
3. Publique depois de confirmar o pedido, usando `tenantId:aggregateId` como chave e `acks=all` no produtor. Nesta etapa a gravação e a publicação ainda têm uma lacuna conhecida.
4. Crie o projeto/repositório independente `pedidolab-worker` em uma pasta irmã, com `pom.xml`, wrapper e o mesmo layout Maven de código, recursos e testes. Modele notificações no pacote da funcionalidade, com repositório JdbcTemplate, tabela própria e migração. Gere a imagem com `spring-boot:build-image`, acrescente-a ao Compose do PedidoLab e registre o novo projeto em `docs/repositories.md`. Grave assunto e pedido, sem enviar e-mail real.
5. Desative `enable.auto.commit` e configure `AckMode.MANUAL_IMMEDIATE`: confirme o offset na thread do listener somente após o commit da notificação, mantendo processamento sequencial por partição. Registre evento, pedido, tentativa e duração. Encaminhe payload inválido para um tópico de erros, confirmando essa publicação antes de avançar o offset, evitando repetição infinita.
6. Crie testes para contrato JSON e caminho feliz. Inclua identificador da mensagem nas evidências, sem presumir processamento único.

**Aula 3 — Desafio e verificação, 1h30.** Pare o consumidor, confirme três pedidos e observe o lag do grupo; retome e processe. Depois interrompa o produtor entre commit do pedido e publicação, e o consumidor entre commit no banco e confirmação do offset. Registre a perda e a duplicação que a semana 09 corrigirá.

**Critérios de aceite:** confirmação produz notificação no caminho normal; consumidor parado não impede confirmar compras; retomar reduz o lag até zero; mensagem inválida tem destino diagnosticável; você reproduz e documenta a janela de falha da gravação dupla.

**Entregue:** tag `semana-08`, contrato e dois testes que demonstram a fragilidade atual. **Explique:** por que um tópico persistente sozinho não torna atômicas a transação do pedido e sua publicação?

## Semana 09 — Corrija perda de eventos e efeitos duplicados

**Você começa:** mensageria com janelas de falha reproduzidas. **Você termina:** outbox no produtor e deduplicação transacional no consumidor.

**Aula 1 — Teoria e código, 1h30.** Estude o [Transactional Outbox](https://microservices.io/patterns/data/transactional-outbox.html) e separe confirmação da publicação com [KafkaTemplate](https://docs.spring.io/spring-kafka/reference/kafka/sending-messages.html) de commit de offsets em [Message Listener Containers](https://docs.spring.io/spring-kafka/reference/kafka/receiving-messages/message-listener-container.html). Examine o [exemplo oficial Spring Modulith de outbox](https://github.com/spring-projects/spring-modulith/tree/main/spring-modulith-examples/spring-modulith-example-outbox) e o produtor em [Controller.java, do Spring Kafka](https://github.com/spring-projects/spring-kafka/blob/main/samples/sample-01/src/main/java/com/example/Controller.java). São referências de mecanismo; você implementará um publicador pequeno com JdbcTemplate e SQL explícito no repositório da outbox.

**Aula 2 — Construção guiada, 4h.**

1. Crie `outbox_events` com ID imutável, envelope, estado, tentativas e próximo horário, modelo Java e repositório JdbcTemplate na funcionalidade responsável. Grave confirmação do pedido e evento na mesma transação `@Transactional`; publicação no Kafka ocorre fora dela.
2. Implemente um scheduler publicador na aplicação principal `pedidolab`, inicialmente único e com lote limitado; ele usa apenas o banco pertencente ao commerce. Publique mantendo o mesmo `eventId` e chave do pedido; só marque como enviado após o futuro de `KafkaTemplate.send` concluir com sucesso, com `acks=all`. Erros ou timeout mantêm o evento pendente.
3. Em erro, mantenha o evento recuperável e registre a próxima tentativa; deixe visíveis eventos presos ou rejeitados, sem descartá-los silenciosamente.
4. No worker, crie `inbox_events` com unicidade de consumidor e `eventId`; grave essa marca e a notificação em um único método `@Transactional` usando JdbcTemplate. Insira a marca antes do efeito com `INSERT ... ON CONFLICT (consumer, event_id) DO NOTHING`: uma linha inserida permite gravar a notificação; zero indica evento já concluído, cujo efeito não será repetido. Teste duas entregas concorrentes e rollback após inserir a marca. Se outra restrição gerar exceção SQL, deixe a transação falhar e trate a exceção fora dela; não continue uma transação invalidada.
5. O listener chama o serviço transacional em outro bean e confirma o offset somente depois de o método retornar com commit concluído. Mantenha a ordem por partição; evento já registrado permite avançar o offset sem repetir a notificação. Falha ou rollback impedem a confirmação.
6. Reexecute as interrupções da semana 08. Acrescente queda do publicador após confirmação do broker, antes de atualizar a outbox.

**Aula 3 — Desafio e verificação, 1h30.** Desligue Kafka, confirme cinco pedidos e retome. Depois publique dez vezes o mesmo envelope e mate o worker no ponto entre commit da transação no banco e confirmação do offset. Inspecione outbox, inbox e notificações.

**Critérios de aceite:** cada confirmação gera uma outbox durável; indisponibilidade temporária mantém pendências; retorno do broker permite entrega; reentrega produz uma notificação por evento; nenhum evento com falha desaparece sem estado ou diagnóstico. Isso demonstra efeitos deduplicados no escopo da transação local, não uma promessa universal de exactly-once.

**Entregue:** tag `semana-09` e teste de recuperação. **Explique:** por que marcar enviado antes de publicar causa perda, enquanto marcar depois pode causar repetição?

## Semana 10 — Controle concorrência e pressão sobre o banco

**Você começa:** mensagens recuperáveis e deduplicadas. **Você termina:** consumo concorrente com limites explícitos e comportamento medido sob saturação.

**Aula 1 — Teoria e código, 1h30.** Leia configuração do executor no [guia de métodos assíncronos Spring](https://spring.io/guides/gs/async-method/) e `max.poll.records`/`max.poll.interval.ms` nas [configurações do consumidor Kafka](https://kafka.apache.org/44/configuration/consumer-configs/). Examine `GitHubLookupService` e o executor em [gs-async-method/complete](https://github.com/spring-guides/gs-async-method/tree/main/complete); para o worker, use concorrência e atribuição de partições em [Message Listener Containers do Spring Kafka](https://docs.spring.io/spring-kafka/reference/kafka/receiving-messages/message-listener-container.html).

**Aula 2 — Construção guiada, 3h30.**

1. Acrescente atraso sintético de 200 ms ao processamento da notificação, somente no perfil de laboratório.
2. Publique cem eventos distintos de pedidos com diferentes chaves `tenantId:aggregateId`, confira a distribuição pelas partições e meça duração total com um consumidor; mantenha quantidade e conteúdo constantes nas comparações.
3. Configure quatro consumidores no mesmo grupo `notifications`, usando as oito partições do tópico, e limite `max.poll.records`. Observe lag por partição, registros em processamento e transações JDBC em uso; ajuste `max.poll.interval.ms` ao tempo do lote.
4. Configure limites do pool de conexão e espera máxima. Não abra um executor ilimitado dentro do listener nem confirme offsets antes de terminar o trabalho; preserve a sequência por partição.
5. Registre tarefas em andamento e o pico observado. Teste encerramento do worker com mensagens ativas e retome sem perder os efeitos já confirmados.
6. Reexecute a corrida de estoque da semana 04; concorrência no worker não substitui garantias do banco. Preserve interfaces de estoque para a extração por gRPC da semana 11.

**Aula 3 — Desafio e verificação, 1h30.** Reduza o pool de conexões e compare quatro com oito consumidores no mesmo grupo, observando a distribuição das oito partições. Explique em que ponto a concorrência passa a aumentar espera ou erros. Não é obrigatório obter ganho linear; resultado desfavorável deve ser registrado e explicado.

**Critérios de aceite:** cem eventos distintos deixam cem notificações; reentrega continua sem duplicação; o limite configurado de processamento é observado; reinício recupera trabalho pendente; a corrida de estoque continua aceitando apenas a quantidade disponível.

**Entregue:** tag `semana-10`, tabela de medidas e limites escolhidos. **Explique:** qual diferença existe entre várias tarefas aguardando I/O e várias tarefas de CPU executando em paralelo?

## Semana 11 — Transformar estoque em serviço com contrato gRPC

**Ponto de partida:** pedidos, pagamentos HTTP, outbox e trabalhador já funcionam. **Entrega:** o projeto `pedidolab-inventory` passa a ser o único dono de estoque e reservas; `commerce` usa um cliente gRPC. Reserve 7–8 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia definição do serviço, geração de código e chamadas unárias no [tutorial Java do gRPC](https://grpc.io/docs/languages/java/basics/) e [deadlines](https://grpc.io/docs/guides/deadlines/). Examine `HelloWorldServer` e `HelloWorldClient` nos [exemplos Java oficiais](https://github.com/grpc/grpc-java/tree/master/examples/src/main/java/io/grpc/examples/helloworld). Adapte contrato, servidor e cliente; não copie versões de dependências de outro projeto sem conferir. Use `grpc-java` diretamente, com servidor iniciado e encerrado pelo ciclo de vida do Spring; o tutorial não exige um starter Spring gRPC.

**Aula 2 — Construção, 4 h.**

1. Crie `src/main/proto/inventory.proto` no PedidoLab com `GetAvailability`, `Reserve`, `ConfirmReservation`, `Release` e `GetReservation(operationId)`. Inclua tenant, produtos, quantidades e identificadores estáveis da reserva e de cada operação; a consulta retorna seu resultado e estado, inclusive após perda da resposta original.
2. Crie o projeto/repositório independente `pedidolab-inventory` em uma pasta irmã, com o mesmo layout Maven, reaproveitando regras e testes da funcionalidade existente. Mantenha `inventory.proto` em `src/main/proto` nos dois projetos, com a mesma versão do contrato; registre a revisão de origem em `docs/repositories.md`. Nos dois POMs, gere os stubs a partir de `${project.basedir}/src/main/proto`, com saídas registradas sob `${project.build.directory}/generated-sources`. Cada projeto compila sozinho com seu wrapper; a verificação integrada compara os arquivos de contrato para detectar divergências. Gere a imagem e acrescente-a ao Compose seguindo a semana 07.
3. Migre estoque e reservas para uma base lógica própria; retire de `commerce` as implementações e mapeadores de persistência de estoque, repositórios e acesso direto a essas tabelas; mantenha apenas seus contratos de integração. Faça a migração com o laboratório parado e compare contagens e saldos.
4. Preserve os estados da semana 6: `Reserve` cria `RESERVED`; `ConfirmReservation` muda para `CONSUMED`; `Release` só muda `RESERVED` para `RELEASED`. Repita operações com resultado estável, sem consumir ou devolver estoque outra vez. Liberação de `CONSUMED` é inválida; devolução após venda exigiria outro fluxo. Grave parâmetros, transição e resultado na mesma transação local.
5. Substitua o adaptador interno por `InventoryGrpcClient`, configure prazo e traduza erros técnicos separadamente de falta de estoque.
6. Após pagamento aprovado, confirme a reserva antes de confirmar o pedido. Preserve `PENDING` quando o resultado remoto for desconhecido; reconcilie consultando a operação e a reserva. Timeout de confirmação não autoriza liberar estoque nem estornar pagamento cegamente. Mantenha chamadas fora de transações SQL longas.

**Aula 3 — Desafio e verificação, 1,5–2 h.** Interrompa a resposta depois de a reserva ser gravada; reenvie a mesma operação e reconcilie o pedido.

**Aceite:** repetição cria uma reserva e confirmação a consome uma vez; liberação repetida devolve somente uma reserva ainda não consumida; liberar `CONSUMED` é recusado; prazo excedido mantém pendência reconciliável; falta de estoque continua sendo rejeitada. Preserve testes anteriores e acrescente teste de contrato cliente/servidor.

**Evidência:** diagrama da fronteira de dados, `.proto`, testes e tag `semana-11`. **Explique:** por que uma transação local do pedido não desfaz automaticamente uma reserva remota?

## Semana 12 — Executar várias instâncias atrás do balanceador

**Ponto de partida:** três serviços com dados persistentes fora da memória. **Entrega:** acesso único pelo NGINX, com três réplicas de `commerce`. Reserve 6–7 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia upstreams, pesos, métodos de distribuição e tratamento de falhas em [HTTP Load Balancing do NGINX](https://docs.nginx.com/nginx/admin-guide/load-balancer/http-load-balancer/). Restrinja-se às funções Open Source. No [exemplo oficial Docker com NGINX](https://github.com/docker/awesome-compose/tree/master/nginx-golang), examine `compose.yaml` e `proxy/nginx.conf`; reaproveite a configuração do proxy, substituindo o backend Go pela imagem Java do PedidoLab.

**Aula 2 — Construção, 3,5 h.**

1. Acrescente `INSTANCE_ID` à configuração de `commerce` e um cabeçalho de resposta com esse identificador, sem alterar os contratos de negócio.
2. Declare três instâncias no Compose, usando a mesma imagem e a mesma base de pedidos. Mantenha sessões e deduplicação no armazenamento compartilhado adequado.
3. Prepare o publisher para réplicas: reivindique um lote do outbox em transação curta, usando bloqueio de linhas com `SKIP LOCKED` e registrando dono/prazo da posse. Implemente o SQL de seleção e atualização da posse com JdbcTemplate na mesma transação JDBC curta. Publique fora da transação; confirme no broker antes de marcar publicado. Posse expirada permite retomada; deduplicação continua necessária.
4. Crie `infra/nginx/nginx.conf` com upstream das três instâncias e publique somente a porta do proxy para o cliente.
5. Implemente verificações de vivacidade e prontidão; diferencie a detecção passiva de falhas do NGINX Open Source dos testes HTTP externos.
6. Faça 300 consultas, conte respostas por instância e registre duração/erros. Compare round robin e least connections sob a mesma carga.
7. Remova uma instância, inclusive após reivindicar outbox. Confira retomada após expirar a posse e reenvie pedidos com a mesma chave através de réplicas diferentes.

**Aula 3 — Desafio e verificação, 1,5 h.** Introduza atraso em uma instância e explique o comportamento observado. Não assuma que a distribuição será exatamente igual sob conexões persistentes.

**Aceite:** requisições alcançam várias réplicas; sobreviventes continuam respondendo; repetir pedido não duplica cobrança ou reserva; eventos reivindicados pelo processo morto são publicados após retomada, sem efeito duplicado no consumidor. Meça erros transitórios, sem prometer ausência total de erro.

**Evidência:** configuração, tabela por instância, teste durante queda e tag `semana-12`. **Explique:** qual componente continua sendo ponto único de falha e por que multiplicar a API não elimina o limite do banco?

## Semana 13 — Criar entrada autenticada e separar as lojas

**Ponto de partida:** entrada única no NGINX. **Entrega:** Kong controla credenciais e limites; a aplicação garante isolamento entre `shopA` e `shopB`. Reserve 7–8 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia configuração declarativa em [DB-less mode](https://developer.konghq.com/gateway/db-less-mode/), identidade encaminhada por [Key Auth](https://developer.konghq.com/plugins/key-auth/) e contadores de [Rate Limiting](https://developer.konghq.com/plugins/rate-limiting/). No [Compose oficial do Kong](https://github.com/Kong/docker-kong/tree/master/compose), examine serviços, redes e configuração; adapte para DB-less, sem acrescentar o banco administrativo do exemplo quando não for necessário.

**Aula 2 — Construção, 4 h.**

1. Crie `infra/kong/kong.yml`, uma rota pública para o PedidoLab e duas identidades de laboratório. Guarde chaves fora do Git; versione somente exemplos substituíveis.
2. Encaminhe Kong → NGINX → `commerce`. Retire a publicação das portas internas e mantenha a API administrativa do gateway inacessível ao cliente.
3. Mapeie a identidade autenticada pelo gateway para um tenant conhecido na aplicação. Remova ou sobrescreva cabeçalhos de identidade enviados pelo cliente; não aceite `tenantId` do corpo como autorização.
4. Introduza `TenantContext` e inclua tenant nas consultas, constraints e chaves de cache, idempotência e mensagens. Não permita que a loja A consulte um pedido da loja B.
5. Configure, por exemplo, dez requisições por minuto por consumidor para o teste. Esse é um limite didático ajustável, não capacidade medida.
6. Acrescente testes de credencial ausente, identidade forjada, acesso entre lojas e excesso de requisições, incluindo propagação da identidade às chamadas internas.

**Aula 3 — Desafio e verificação, 1,5–2 h.** Use a chave de A junto de um `X-Tenant-Id: shopB` forjado e tente obter o pedido de B. Em seguida, exceda o limite de A e faça uma requisição com B.

**Aceite:** sem credencial não há acesso; identidade forjada não troca tenant; o recurso de outra loja não é exposto; excesso produz 429 e o outro consumidor mantém seu limite independente. Documente que o laboratório autentica lojas, não implementa login completo de usuários.

**Evidência:** configuração, testes negativos e tag `semana-13`. **Explique:** por que autenticação no gateway não substitui autorização sobre cada pedido?

## Semana 14 — Entregar duas experiências de consulta e consolidar a compra

**Ponto de partida:** catálogo e pedidos isolados por loja. **Entrega:** consultas mobile e web específicas, sobre os mesmos serviços e regras. Reserve 6–8 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia agregação e múltiplas chamadas em [Backends for Frontends, de Sam Newman](https://samnewman.io/patterns/architectural/bff/). Compare a composição Java em [`MobileBff`](https://github.com/iluwatar/java-design-patterns/blob/master/backends-for-frontends/src/main/java/com/iluwatar/bff/bff/MobileBff.java) e a classe `DesktopBff` da mesma pasta. Observe a seleção de dados; preserve valores monetários em centavos no PedidoLab.

**Aula 2 — Construção, 3,5–4,5 h.**

1. Crie o projeto/repositório independente `pedidolab-bff` em uma pasta irmã, com `pom.xml`, wrapper e layout Maven próprios. Organize adaptadores `MobileOrderView` e `WebOrderView` próximos de suas funcionalidades, chamando APIs dos serviços. Gere a imagem, acrescente-a ao Compose e registre o projeto em `docs/repositories.md`; o BFF não acessa bancos e não precisa de dependências JDBC.
2. Exponha `GET /mobile/orders/{id}` com id, status e total; em `GET /web/orders/{id}`, inclua itens e detalhes disponíveis de reserva e pagamento.
3. Defina quais campos são obrigatórios. Se informações opcionais faltarem, retorne `partial: true`; falha ao obter o próprio pedido não pode gerar uma resposta de sucesso inventada.
4. Reutilize o tenant autenticado e os limites de concorrência e prazo já existentes. Mantenha cálculo de preço e decisões de compra fora do BFF.
5. Configure rotas no gateway e acrescente dois scripts de cliente, um mobile e outro web. Eles representam os clientes sem exigir a construção de interfaces gráficas.
6. Execute o fluxo completo: criar produto, comprar, consultar, observar notificação e conferir estoque/pagamento. Use também uma compra rejeitada e uma reentrega de mensagem.

**Aula 3 — Desafio e verificação, 1,5–2 h.** Atrase a consulta de detalhe de pagamento e compare as duas respostas, quantidade de chamadas e bytes transferidos.

**Aceite:** mobile retorna menos campos; web informa degradação parcial explicitamente; nenhuma loja enxerga dados da outra; uma compra aprovada resulta em uma cobrança e uma reserva, e o trabalhador não duplica o efeito da notificação.

**Evidência:** contratos de resposta, roteiro de compra, decisões do checkpoint e tag `semana-14`. **Explique:** qual necessidade real justifica manter esses dois contratos em vez de uma resposta única?

## Semana 15 — Medir o sistema e experimentar crescimento

**Ponto de partida:** compra completa e duas interfaces de consulta. **Entrega:** uma linha de base de desempenho e uma comparação de escalabilidade. Reserve 6–7 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia os limites de RPS em [Handling Overload, do Google SRE](https://sre.google/sre-book/handling-overload/) e os eixos X, Y e Z em [Scale Cube, da AKF](https://akfpartners.com/growth-blog/scale-cube). Examine [`http_get.js`, `stages.js` e `custom_metrics.js` do k6](https://github.com/grafana/k6/tree/master/examples). JavaScript fica restrito ao pequeno gerador de carga; a aplicação continua Java.

**Aula 2 — Construção, 3,5 h.**

1. Crie `tests/load/baseline.js`, parametrizando URL, credencial, duração e taxa. Defina uma mistura fixa, por exemplo 80% consultas e 20% compras.
2. Prepare estoque e produtos suficientes para não confundir rejeição comercial com falha técnica. Use chaves de pedido distintas e dados reproduzíveis.
3. Exponha medidas básicas da aplicação e do pool JDBC; registre CPU, conexões, latência p50/p95/p99 e erros. Não rotule cada pedido como uma série de métricas.
4. Execute três rodadas curtas com uma instância e três com duas, preservando dados, aquecimento e perfil. Identifique se o próprio gerador limita o experimento.
5. Desenhe X como réplicas, Y como separação de funções já existente e Z como divisão de tenants. Relacione cada opção a um gargalo observado ou a uma hipótese explícita.
6. Salve o cenário e uma tabela de resultados em `docs/experiments/15-capacidade.md`; escolha somente uma mudança para o próximo ensaio.

**Aula 3 — Desafio e verificação, 1,5 h.** Reduza deliberadamente o pool de conexões e repita a comparação entre uma e duas instâncias. Procure o gargalo por evidências.

**Aceite:** as rodadas têm carga documentada; médias não substituem percentis; a soma dos pools está registrada; o relatório distingue hipótese de observação e explica melhoria, estabilidade ou piora. Não é obrigatório obter ganho ao adicionar réplicas.

**Evidência:** script, resultados brutos, decisão e tag `semana-15`. **Explique:** por que duplicar processos pode aumentar contenção e piorar a latência?

## Semana 16 — Distribuir dados sem confundir partições com shards

**Ponto de partida:** linha de base medida. **Entrega:** partição temporal de auditoria e um perfil de sharding do catálogo no próprio projeto. Reserve 7–8 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia particionamento declarativo, pruning e restrições de unicidade na [documentação do PostgreSQL](https://www.postgresql.org/docs/current/ddl-partitioning.html). Como referência de código operacional, examine `301_customer_sharded.sh`, `303_reshard.sh` e `vschema.json` em [Vitess examples/local](https://github.com/vitessio/vitess/tree/main/examples/local). Vitess usa MySQL; os scripts servem para estudar distribuição e mudança de rotas, não para executar sobre PostgreSQL.

**Aula 2 — Construção, 4 h.**

1. Crie `order_audit`, uma visão histórica derivada dos eventos já disponíveis, particionada por mês de `occurred_at`. Inclua a coluna de partição nas constraints que o PostgreSQL exigir.
2. Gere registros de três meses e compare `EXPLAIN` de consulta com período explícito e consulta sem esse filtro. Auditoria não passa a decidir pagamentos ou estoque.
3. Crie `compose.shards.yml` com duas bases somente para catálogo. Mantenha o perfil padrão funcional.
4. Implemente um adaptador JdbcTemplate de catálogo que escolha o destino pela tabela estável `shopA → shardA`, `shopB → shardB`. Reutilize o tenant autenticado; não calcule o destino a partir de um header arbitrário. Configure DataSources e templates por destino, ou um DataSource roteável com gerenciador de transações correspondente. Escolha o destino antes de abrir a transação e adquirir a conexão; não troque o shard durante a operação nem abra uma transação sobre dois bancos como se fosse local.
5. Copie dados sintéticos por loja e teste criação/consulta pelo gateway. Declare que pedidos guardam seu preço contratado e que não haverá transação distribuída entre catálogo e pedido.
6. Concentre a carga em A; compare tamanho, latência e contagem dos shards. Desenhe uma mudança de tenant com pausa de escrita, cópia, conferência e troca de rota, sem implementar migração online nesta semana.

**Aula 3 — Desafio e verificação, 1,5–2 h.** Desligue shard A e demonstre quais operações de B continuam. Volte ao perfil padrão para a semana seguinte, preservando o perfil experimental versionado.

**Aceite:** o plano demonstra pruning; A e B ficam nos destinos corretos; tenant desconhecido falha explicitamente; indisponibilidade de A não redireciona seus dados para B.

**Evidência:** migrations, perfil, mapa de destinos, medições e tag `semana-16`. **Explique:** por que muitas partições no mesmo servidor não eliminam a falha desse servidor?

## Semana 17 — Observar replicação e escolher garantias de leitura

**Ponto de partida:** perfil padrão de banco e variantes preservadas. **Entrega:** réplica de leitura de `commerce` e política explícita para consultas após escrita. Reserve 7–8 horas.

**Aula 1 — Teoria e código, 1,5–2 h.** Leia streaming e confirmação síncrona em [PostgreSQL standby servers](https://www.postgresql.org/docs/current/warm-standby.html). Relacione o experimento ao modelo de [CAP](https://sites.cs.ucsb.edu/~rich/class/cs293b-cloud/papers/cap-proof.pdf) e ao compromisso latência/consistência de [PACELC](https://www.cs.umd.edu/~abadi/papers/abadi-pacelc.pdf), concentrando-se nas definições e conclusões. Compare a convergência eventual com a proposta de [BASE, de Dan Pritchett](https://awoc.wolski.fi/dlib/big-data/Pritchett08-baseACID-acmqueue.pdf), disponível em espelho acadêmico; não trate BASE como a mesma garantia de uma transação ACID. Examine a topologia em [`docker-compose.yml` do Patroni](https://github.com/patroni/patroni/blob/master/docker-compose.yml); failover automático e instalar Patroni ficam fora do exercício essencial.

**Aula 2 — Construção, 4 h.**

1. Acrescente `compose.replica.yml` e inicialize uma réplica com a mesma versão do PostgreSQL utilizada no projeto, seguindo a documentação dessa versão.
2. Configure usuário de replicação e acesso restrito à rede de laboratório. Documente quem escreve e quem apenas lê.
3. Configure DataSources/JdbcTemplates separados para primário e réplica. Mantenha a consulta de um pedido recém-criado no primário; use a réplica para uma listagem que aceite atraso. Se a operação precisar de transação, selecione o gerenciador vinculado ao mesmo DataSource antes de iniciá-la; `readOnly=true` sozinho não escolhe a réplica.
4. Pause o replay na réplica, crie um pedido e consulte ambos os caminhos. Registre identificador da transação ou posições de WAL e tempos observados.
5. Retome o replay e repita a consulta até observar convergência. Faça o mesmo após interromper temporariamente a comunicação.
6. Documente o comportamento quando o primário cai: neste estágio, o sistema não promove réplica automaticamente nem continua aceitando escrita silenciosamente.

**Aula 3 — Desafio e verificação, 1,5–2 h.** Explique ao cliente por que uma listagem pode omitir temporariamente um pedido que a consulta direta já retorna. Registre o atraso, sem fixar um número universal.

**Aceite:** réplica atrasada produz leitura demonstravelmente antiga; caminho forte consulta o primário; após retomada os dados convergem; tentativa de escrita na conexão somente leitura falha. Diferencie parada de processo, atraso e partição de rede.

**Evidência:** configuração, consultas, linha do tempo e tag `semana-17`. **Explique:** por que o C de ACID não é a definição formal de consistência usada em CAP, como a convergência eventual se relaciona com BASE e por que uma réplica não substitui backup?

## Semana 18 — Criar um modelo de leitura reconstruível

**Ponto de partida:** eventos publicados com outbox e consumidores deduplicados. **Entrega:** `order_summary` atende consultas de resumo sem executar todo o fluxo de escrita. Reserve 6–8 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia implementação básica, custos e limites de [CQRS](https://learn.microsoft.com/en-us/azure/architecture/patterns/cqrs). Examine os consumidores e a montagem do histórico em [`order-history-service`, do Eventuate](https://github.com/eventuate-tram/eventuate-tram-examples-customers-and-orders/tree/master/order-history-service). Adapte a ideia de projeção em Java; não copie o MongoDB ou o framework do exemplo para o PedidoLab.

**Aula 2 — Construção, 3,5–4,5 h.**

1. Crie tabela `order_summary` com tenant, pedido, status, total, `source_version` e instante de atualização. Continue usando PostgreSQL.
2. Separe `PlaceOrderCommand` de `GetOrderSummaryQuery`. `orders` e seus registros de domínio continuam autoritativos para decisões de compra.
3. Acrescente uma versão monotônica de pedido e eventos `OrderCreated`, `OrderCancelled` e `OrderConfirmed`, com os campos necessários ao resumo. Grave cada mudança de pedido e seu evento na mesma transação. Mantenha `tenantId:aggregateId` como chave no tópico `orders` e defina versão de esquema; o consumidor do grupo `notifications` processa apenas `OrderConfirmed` e avança o offset dos demais tipos sem notificar. Atualize os testes dos contratos anteriores.
4. Crie o grupo de consumidores independente `order-summary`, inscrito no tópico `orders`; ele recebe sua própria leitura dos eventos, sem dividir trabalho com o grupo `notifications`. Implemente no próprio `commerce` seu consumidor, com inbox e atualização transacional na base que ele possui, confirmando offsets após o commit. Ignore evento já aplicado ou de versão antiga; quando houver lacuna, reconcilie a partir da fonte autoritativa do pedido. O trabalhador de notificações mantém sua base independente.
5. Faça os BFFs consultarem o resumo para listagens; preserve consulta autoritativa para confirmação imediata. Exponha o instante da projeção quando necessário ao contrato.
6. Crie procedimento de reconstrução: pause escrita no laboratório, percorra a fonte de pedidos atual, recrie resumos e retome o consumo deduplicado. Histórico que não foi guardado não pode ser inventado na reconstrução.

**Aula 3 — Desafio e verificação, 1,5–2 h.** Pare o consumidor, altere um pedido e demonstre a diferença entre fonte e resumo. Entregue eventos duplicados e invertidos e reconcilie.

**Aceite:** leitura consulta a projeção; atraso é observável; evento antigo não regride o status; reconstrução produz os mesmos totais e estados atuais para a massa de teste. Não exija event sourcing para esta etapa.

**Evidência:** consultas, consumidor, procedimento de reconstrução e tag `semana-18`. **Explique:** qual custo de consistência você introduziu e qual consulta justifica esse custo?

## Semana 19 — Tornar o fluxo de compra recuperável com uma saga

**Ponto de partida:** reservas e pagamentos remotos já têm operação idempotente. **Entrega:** coordenador persistente substitui a reconciliação provisória por um fluxo retomável. Reserve 7–8 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia transações locais, compensação e ausência de isolamento global em [Saga](https://microservices.io/patterns/data/saga.html). Examine [`CreateOrderSaga.java`, do Eventuate](https://github.com/eventuate-tram/eventuate-tram-sagas-examples-customers-and-orders/blob/master/order-service/order-service-sagas/src/main/java/io/eventuate/examples/tram/sagas/customersandorders/orders/sagas/CreateOrderSaga.java). Use a sequência e as compensações como referência; implemente uma máquina de estados pequena com modelo Java, repositório JdbcTemplate e serviço transacional, sem introduzir o framework do exemplo.

**Aula 2 — Construção, 4 h.**

1. Crie `checkout_saga` com tenant, pedido, etapa, versão, próxima tentativa e último erro. A partir desta semana, `POST /orders` determina preços e total no servidor e grava apenas pedido `PENDING`, itens, saga e `OrderCreated` na outbox em uma transação local. Retire dessa requisição a reserva e a cobrança remotas: o processador executará essas etapas. Responda `202 Accepted` com `PENDING` e o total calculado; o cliente acompanha `GET /orders/{id}` até um estado final. Atualize os testes que antes esperavam conclusão síncrona.
2. Defina etapas `RESERVE_STOCK`, `CHARGE_PAYMENT`, `FINALIZE_STOCK` e `CONFIRM_ORDER`, cada uma com identificador estável de operação. `FINALIZE_STOCK` chama `ConfirmReservation` depois de conhecido o pagamento aprovado.
3. Crie um processador de saga dentro de `commerce`, buscando trabalho com posse temporária ou atualização condicional; duas réplicas não podem avançar a mesma etapa sem controle. O trabalhador de notificações não ganha acesso à base de pedidos.
4. Execute chamada externa fora de transação SQL longa. Grave resultado e próxima etapa em uma transação local; ao reiniciar, consulte o estado remoto antes de repetir algo ambíguo.
5. Na rejeição definitiva do pagamento, libere a reserva `RESERVED` idempotentemente e cancele. Timeout do pagamento ou de `FINALIZE_STOCK` mantém pendência para consulta e retomada; não libere nem estorne cegamente. Uma reserva `CONSUMED` não admite `Release`.
6. Confirme pedido somente após pagamento aprovado e reserva conhecida como `CONSUMED`. Grave `OrderConfirmed` no outbox; encaminhe conflito definitivo ou caso irrecuperável para revisão operacional, preservando motivo e ação de retomada.

**Aula 3 — Desafio e verificação, 1,5–2 h.** Pare o processador da saga após cada efeito remoto e antes de registrar a etapa. Reinicie e compare reservas, cobranças e pedidos.

**Aceite:** caminho feliz termina com pedido confirmado e reserva consumida; recusa cancela e libera uma vez; reinício retoma sem cobrar ou consumir novamente; confirmação de estoque ambígua mantém pendência até consulta; duplicar compensação não devolve uma reserva consumida nem aumenta estoque duas vezes.

**Evidência:** diagrama de estados, matriz de interrupções, testes e tag `semana-19`. **Explique:** quais ações podem ser compensadas e por que compensação não equivale a desfazer o tempo?

## Semana 20 — Adicionar entregas cujo estado nasce dos eventos

**Ponto de partida:** `OrderConfirmed` é confiável e deduplicável. **Entrega:** módulo `delivery` integrado à compra, com histórico autoritativo e consulta de acompanhamento. Reserve 7–8 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia reconstrução, concorrência e evolução do [padrão Event Sourcing](https://learn.microsoft.com/en-us/azure/architecture/patterns/event-sourcing). Examine o agregado [`Account.java`](https://github.com/rieske/event-sourced-account/blob/master/account-service/src/main/java/lt/rieske/accounts/domain/Account.java) e o armazenamento JDBC [`PostgresEventStore.java`](https://github.com/rieske/event-sourced-account/blob/master/eventstore/src/main/java/lt/rieske/accounts/eventstore/PostgresEventStore.java). É um projeto educacional Java independente; adapte separação entre comando, evento e replay à estrutura Maven do PedidoLab, sem instalar toda sua infraestrutura. Implemente o event store em um repositório JdbcTemplate; sua escrita e a inbox devem compartilhar a mesma transação local quando a atomicidade for exigida.

**Aula 2 — Construção, 4 h.**

1. Crie o pacote `com.example.pedidolab.delivery` em `pedidolab/src/main/java`, com agregado `Shipment` e eventos `ShipmentCreated`, `ShipmentDispatched` e `ShipmentDelivered`; espelhe testes no `src/test/java` da aplicação. Não migre pedidos e pagamentos para event sourcing.
2. Crie `shipment_events` com tenant, agregado, sequência, tipo, versão do esquema, payload e data; imponha unicidade por tenant/agregado/sequência.
3. Crie o grupo de consumidores independente `deliveries`, inscrito no tópico `orders`, separado de `notifications` e `order-summary`. Processe apenas `OrderConfirmed` e avance o offset dos demais tipos sem criar entrega. No consumidor em commerce, grave inbox e criação da entrega na mesma transação, confirmando o offset após o commit. Um pedido deve originar uma única entrega.
4. Implemente `POST /shipments/{id}/dispatch` e `/deliver`. Reconstitua estado, valide transição e acrescente evento usando versão esperada; concorrência conflitante deve falhar ou ser reavaliada com segurança.
5. Crie `shipment_view`, consulta de acompanhamento e campo correspondente no BFF web. Replay aplica eventos à visão sem publicar nova cobrança, reserva ou notificação.
6. Acrescente campo opcional a um evento e teste leitura de registros antigos. Reconstrua a visão a partir de eventos, preservando o armazenamento autoritativo.

**Aula 3 — Desafio e verificação, 1,5–2 h.** Apague somente a projeção descartável e reconstrua. Envie dois comandos concorrentes com a mesma versão e tente entregar antes de despachar.

**Aceite:** reentrega de `OrderConfirmed` cria uma entrega; transição inválida é recusada; concorrência não gera duas sequências iguais; projeção reconstruída é idêntica e não repete efeitos externos.

**Evidência:** testes de eventos e replay, endpoint de acompanhamento e tag `semana-20`. **Explique:** por que os eventos de entrega são fonte de verdade, enquanto o outbox anterior é um mecanismo de publicação?

## Semana 21 — Proteger a compra contra repetição e falha parcial

**Ponto de partida:** compra, saga, entrega e consultas já estão integradas. **Entrega:** proteções mensuráveis contra dependência lenta e requisições repetidas. Reserve 7–8 horas.

**Aula 1 — Teoria e código, 1,5 h.** Leia [timeouts, retries e jitter da AWS](https://aws.amazon.com/builders-library/timeouts-retries-and-backoff-with-jitter/) e os estados de [CircuitBreaker do Resilience4j](https://resilience4j.readme.io/docs/circuitbreaker). Examine o uso funcional em [`BackendBController`, do demo Resilience4j](https://github.com/resilience4j/resilience4j-spring-boot3-demo/blob/master/src/main/java/io/github/robwin/controller/BackendBController.java). O exemplo é Boot 3: use APIs Java programáticas compatíveis no Boot 4, sem copiar seu starter nem converter o projeto para Reactor.

**Aula 2 — Construção, 4 h.**

1. Revise idempotência do pedido e pagamento: tenant, chave, hash dos parâmetros e resultado persistente. Mesma chave com conteúdo diferente deve ser rejeitada, inclusive após reinício.
2. Passe a chamada de pagamento por [Toxiproxy](https://github.com/Shopify/toxiproxy), usando o README para configurar o proxy e um atraso de resposta.
3. Defina orçamento de tempo do fluxo; configure timeout real no cliente HTTP/gRPC. Um circuit breaker sozinho não interrompe uma chamada bloqueada.
4. Limite tentativas apenas para falhas transitórias apropriadas, com backoff e jitter. Preserve o mesmo identificador; rejeição de negócio não vira repetição automática.
5. Envolva o cliente de pagamento com circuito programático e registre transições. Quando aberto, mantenha a saga pendente para retomada, sem fabricar aprovação.
6. Execute o checkpoint: compra aprovada, estoque insuficiente, pagamento recusado, resposta perdida após cobrança e após consumo da reserva, mensagem duplicada e reinício do processador. Reutilize todos os testes anteriores.

**Aula 3 — Desafio e verificação, 1,5–2 h.** Faça o pagamento persistir e perder a resposta; envie vinte pedidos concorrentes com a mesma chave e restaure a conexão.

**Aceite:** há um pedido, uma cobrança e uma reserva consumida para a compra concluída; parâmetros diferentes são recusados; circuito abre e recupera; tentativas respeitam seus prazos; perder a resposta da finalização não devolve estoque vendido. A saga converge após consulta ou expõe pendência identificável.

**Evidência:** matriz de falhas, transições, contagens SQL e tag `semana-21`. **Explique:** onde repetir é seguro, onde é necessário consultar o resultado e como evitar amplificar uma indisponibilidade?

## Semana 22 — Proteja o catálogo quando pagamento ficar lento

**Ponto de partida:** semana 21, com prazo total, tentativas limitadas, idempotência e circuit breaker. **Incremento:** limites de concorrência e filas separados por dependência; catálogo continua atendendo enquanto pagamentos estão degradados.

**Aula 1 — Teoria, 1h30.** Leia a solução e os problemas do [padrão Bulkhead](https://learn.microsoft.com/en-us/azure/architecture/patterns/bulkhead); depois compare semáforo e pool com fila limitada na [documentação do Resilience4j](https://resilience4j.readme.io/docs/bulkhead). Pergunta: por que um circuit breaker não impede sozinho que várias chamadas lentas ocupem todos os recursos?

**Código para estudar:** [BulkheadTest.java](https://github.com/resilience4j/resilience4j/blob/master/resilience4j-bulkhead/src/test/java/io/github/resilience4j/bulkhead/BulkheadTest.java) e [ThreadPoolBulkheadTest.java](https://github.com/resilience4j/resilience4j/blob/master/resilience4j-bulkhead/src/test/java/io/github/resilience4j/bulkhead/ThreadPoolBulkheadTest.java). Observe decoração da chamada, permissão e rejeição; adapte a API Java ao projeto. Não copie versões ou um starter destinado a outro Spring Boot.

**Aula 2 — Construção, 4h.**

1. Registre a latência do catálogo e a quantidade máxima de chamadas simultâneas a pagamento sem falha.
2. Introduza atraso de cinco segundos no pagamento usando o Toxiproxy da semana anterior.
3. Envolva o cliente de pagamento em um limite inicialmente pequeno, por exemplo cinco chamadas simultâneas. Use espera nula ou curta e finita.
4. Separe esse limite dos recursos usados pelo catálogo. Se usar pool dedicado, limite também sua fila; semáforo não cria threads adicionais.
5. Converta saturação em uma resposta documentada. Um pedido já persistido permanece pendente para reconciliação; não informe que foi cancelado quando o resultado do pagamento é desconhecido.
6. Exponha contadores de chamadas admitidas, rejeitadas e em andamento. Repita a carga misturando consultas de catálogo e pedidos.

**Aula 3 — Desafio e verificação, 1h30.** Aumente a carga até esgotar pagamento. Aceite a semana quando: o limite configurado não for ultrapassado; a fila não crescer sem limite; o catálogo continuar dentro do objetivo local registrado; retirar a falha permitir a reconciliação dos pedidos sem cobrança repetida.

**Entrega:** testes de isolamento, gráfico antes/depois e decisão em docs/semanas/22.md; tag semana-22. Registre CPU, banco e host ainda compartilhados: o experimento limita uma causa de propagação, não toda falha possível.

## Semana 23 — Aplique um service mesh ao próprio PedidoLab

**Ponto de partida:** imagens Docker dos seus serviços já reproduzíveis. **Incremento:** perfil mesh-lab com os mesmos serviços e políticas verificáveis de comunicação. O Compose permanece a execução principal. Reserve oito horas; quem ainda não conhece Pod, Deployment e Service deverá acrescentar uma sessão preparatória, preservando o exercício completo.

**Aula 1 — Teoria e preparação, 2h.** Estude criação de cluster e carregamento de imagem no [quick start do kind](https://kind.sigs.k8s.io/docs/user/quick-start/); leia os procedimentos de [migração para mTLS do Istio](https://istio.io/latest/docs/tasks/security/authentication/mtls-migration/) e [divisão de tráfego](https://istio.io/latest/docs/tasks/traffic-management/traffic-shifting/). Pergunta: que diferença existe entre criptografar a comunicação e autorizar uma operação de negócio?

**Código para estudar:** adapte os manifests [destination-rule-all-mtls.yaml](https://github.com/istio/istio/blob/master/samples/bookinfo/networking/destination-rule-all-mtls.yaml) e [virtual-service-reviews-50-v3.yaml](https://github.com/istio/istio/blob/master/samples/bookinfo/networking/virtual-service-reviews-50-v3.yaml). Leia a associação entre host, rótulo de versão, subset e peso; substitua os nomes pelo seu serviço de pagamento.

**Aula 2 — Construção, 4h.**

1. Crie infra/mesh-lab com versões de kind/Istio registradas. Use o modo sidecar indicado nos procedimentos, sem misturar exemplos de ambient.
2. Carregue as imagens de commerce e payments; crie Deployment, Service, configuração e bancos de laboratório. Configure `mesh-lab` para não iniciar scheduler de outbox/saga nem listeners, e desative adaptadores obrigatórios de Kafka, Redis e inventory nesse perfil. O único caminho ativo deste ensaio é o diagnóstico HTTP de pagamento; ele não demonstra a compra inteira.
3. Adicione somente nesse perfil um diagnóstico interno que chama o cliente de pagamento existente e consulta um pagamento fictício previamente criado. Ele não pertence à API pública.
4. Habilite a injeção de sidecar e verifique uma chamada de commerce para payments.
5. Exija mTLS em payments. Compare uma chamada do commerce com outra de um pod de diagnóstico sem sidecar.
6. Suba payments v1 e v2 com comportamento de negócio idêntico e identificação de versão. Distribua tráfego entre elas e observe os contadores.

**Aula 3 — Desafio, 2h.** Aceite quando: o cliente com identidade do mesh conseguir comunicar; o cliente sem mTLS deve falhar na porta protegida; ambas as versões devem receber tráfego segundo a configuração, considerando variação amostral. Remover v2 deve permitir retornar integralmente à v1. Não habilite repetição automática de cobrança no mesh.

**Entrega:** manifests, resultados e passos de remoção apenas do cluster de laboratório; tag semana-23. Você aplicou mesh ao seu código, sem substituir o projeto por Bookinfo.

## Semana 24 — Publique uma versão e reverta com segurança

**Ponto de partida:** aplicação protegida e imagens versionadas. **Incremento:** publicação blue/green, canary e flag em um perfil do Compose, com procedimento de reversão.

**Aula 1 — Teoria, 1h30.** Compare as estratégias nos [conceitos do Argo Rollouts](https://argo-rollouts.readthedocs.io/en/stable/concepts/). Leia segmentação e consistência de exposição nas [estratégias do Unleash](https://docs.getunleash.io/concepts/activation-strategies). Pergunta: por que reverter a imagem não desfaz uma migração destrutiva no banco?

**Código para estudar:** os [exemplos Java do Unleash](https://github.com/Unleash/unleash-java-sdk/tree/main/examples/cli-example/src/main/java/io/getunleash/example), especialmente KnownToggles.java e AdvancedConstraints.java. Adapte o ponto de decisão e o contexto do tenant. Rodar um servidor Unleash é extensão; uma flag local persistida com atualização controlada basta para o exercício.

**Aula 2 — Construção, 4h.**

1. Crie v2 adicionando um campo opcional de apresentação ao catálogo, sem alterar preço ou pedidos históricos.
2. Se precisar de coluna, acrescente-a de forma compatível com v1. Separe a remoção futura de campos em outra migração.
3. Suba v1 e v2 com identificadores visíveis, apontando para o banco compatível. Verifique ambas antes de encaminhar usuários.
4. Faça a troca blue/green pelo proxy. Registre o momento, erros e chamadas que ainda estavam em andamento.
5. Volte à v1 e configure um canary com uma parcela pequena do tráfego para v2. Injete uma falha apenas na nova versão e execute a reversão.
6. Adicione a flag de apresentação por tenant; persista sua configuração e forneça uma operação administrativa restrita ao laboratório para alterá-la sem novo deploy.

**Aula 3 — Desafio, 1h30.** Aceite quando: v1 e v2 conseguirem ler os mesmos dados durante a transição; o proxy mostrar tráfego nas versões esperadas; a falha de v2 disparar o critério de reversão definido antes do teste; desligar a flag remover o comportamento sem reconstruir a imagem.

**Entrega:** infra/releases, procedimento de rollback e evidências; tag semana-24. Mantenha a flag fora da decisão de cobrança. Registre responsável e condição para sua remoção: flags abandonadas também aumentam a complexidade.

## Semana 25 — Calcule quanto o PedidoLab precisa suportar

**Ponto de partida:** medições de desempenho da semana 15 e sistema funcional. **Incremento:** modelo de capacidade ligado a uma carga reproduzível, com premissas explícitas e margem para falha.

**Aula 1 — Teoria, 1h30.** Leia a sequência de requisitos, estimativas e desenho concreto em [Non-Abstract Large System Design](https://sre.google/workbook/non-abstract-design/). Estude a diferença entre sinais e objetivos em [Implementing SLOs](https://sre.google/workbook/implementing-slos/). Pergunta: por que capacidade medida em requisições por segundo perde significado sem a mistura de operações?

**Código para estudar:** [http_get.js](https://github.com/grafana/k6/blob/master/examples/http_get.js) e [stages.js](https://github.com/grafana/k6/blob/master/examples/stages.js). Reaproveite a estrutura para executar seu fluxo, mantendo os parâmetros de carga fora da lógica de negócio. Os scripts de carga usam JavaScript; o backend permanece Java.

**Aula 2 — Construção, 4h.**

1. Crie docs/capacidade.md com usuários ativos, operações por usuário/dia, fator de pico, proporção entre leituras e pedidos, retenção e tamanho médio dos registros.
2. Use valores fictícios claramente identificados. Calcule média diária dividida por 86.400, aplique o fator de pico e estime crescimento de armazenamento.
3. Separe objetivos para consulta de catálogo e criação de pedido. Uma resposta PENDING rápida não equivale a pagamento concluído: meça também tempo até estado final.
4. Transforme as premissas em parâmetros do cenário k6 e execute em carga moderada, preservando massa de dados e recursos atribuídos.
5. Compare previsão com uma e duas réplicas. Interrompa uma réplica e registre capacidade restante, filas e conexões.
6. Escreva o primeiro limite encontrado e a mudança que faria para dobrar a demanda; inclua custo operacional e recurso ainda compartilhado.

**Aula 3 — Desafio, 1h30.** Dobre apenas a taxa de pedidos, mantendo consultas constantes. Aceite quando fórmulas e unidades forem verificáveis; taxas oferecida e concluída estiverem separadas; crescimento das filas for contabilizado; estimativa e medição aparecerem em colunas distintas.

**Entrega:** modelo de capacidade, cenário parametrizado e objetivos locais; tag semana-25. Você não precisa atingir uma vazão universal. Precisa demonstrar onde seu ambiente deixa de atender às metas e por quê.

## Semana 26 — Encontre saturação e recuperação sob carga

**Ponto de partida:** perfil e objetivos da semana 25. **Incremento:** suíte de testes de desempenho que aprova ou reprova hipóteses usando dados.

**Aula 1 — Teoria, 1h30.** Leia [modelos aberto e fechado](https://grafana.com/docs/k6/latest/using-k6/scenarios/concepts/open-vs-closed/) e [thresholds](https://grafana.com/docs/k6/latest/using-k6/thresholds/). Foque chegada de carga, duração, percentis e critérios automáticos. Pergunta: como um gerador que aguarda respostas pode esconder a queda da taxa de chegada quando o sistema fica lento?

**Código para estudar:** [thresholds.js](https://github.com/grafana/k6/blob/master/examples/thresholds.js) e [stages.js](https://github.com/grafana/k6/blob/master/examples/stages.js). Adapte endpoints, nomes de operações e critérios aos seus objetivos; os números do exemplo não são metas obrigatórias para PedidoLab.

**Aula 2 — Construção, 4h.**

1. Crie tests/load/smoke.js, tests/load/normal.js e tests/load/stress.js reaproveitando o cliente de criação/consulta de pedido.
2. Gere massa suficiente; use chaves idempotentes distintas para compras diferentes e mantenha reenvios intencionais em cenário separado.
3. Execute um smoke curto, dez minutos na carga normal e aumento gradual até exceder um objetivo. Use taxa de chegada quando quiser manter a pressão apesar da lentidão.
4. Registre p50/p95/p99, erros técnicos, rejeições de negócio, taxa concluída, filas e tempo até pedido terminal.
5. Meça CPU, memória, conexões e o próprio gerador. Identifique iterações não iniciadas; um teste incapaz de produzir a carga não comprova a capacidade do servidor.
6. Altere uma decisão — índice, pool ou quantidade de réplicas — e repita sob as mesmas condições. Diminua a carga e observe a recuperação.

**Aula 3 — Desafio, 1h30.** Execute um ensaio contínuo local de 30 minutos, investigando crescimento de memória e backlog. Aceite quando o critério automático acusar uma rodada deliberadamente ruim; cada comparação apresentar mesma carga/massa; o relatório explicar o primeiro recurso saturado; a aplicação recuperar sem pedidos inexplicáveis.

**Entrega:** scripts e resultados brutos em docs/semanas/26, mais interpretação curta; tag semana-26. Melhora de desempenho não é pré-condição para aprender: um resultado pior precisa ser explicado e poder ser repetido.

## Semana 27 — Divida clientes entre duas células

**Ponto de partida:** serviços extraídos, identificação confiável de tenant e perfil de carga. **Incremento:** duas instalações independentes do mesmo código, com roteamento de shopA e shopB.

**Aula 1 — Teoria, 1h30.** Leia isolamento e capacidade limitada em [Why use a cell-based architecture?](https://docs.aws.amazon.com/wellarchitected/latest/reducing-scope-of-impact-with-cell-based-architecture/why-to-use-a-cell-based-architecture.html). Pergunta: qual dependência compartilhada ainda permitiria que uma falha atingisse as duas células?

**Código para estudar:** [AssignTenantToCell](https://github.com/aws-samples/aws-saas-cell-based-architecture/blob/main/lib/saas-management/cell-management-system/src/lambdas/AssignTenantToCell/assignTenantToCell.py) e o [stack de gestão de células](https://github.com/aws-samples/aws-saas-cell-based-architecture/blob/main/Solution/lab01/cell-management-system-stack.ts). Observe associação explícita entre tenant e célula. A referência usa AWS/Python/TypeScript; implemente o roteamento local existente em Java ou na configuração do proxy, sem provisionar nuvem.

**Aula 2 — Construção, 4h.**

1. Crie infra/cells a partir do Compose. Parametrize nome do projeto, portas e nomes de rede/volume para impedir colisões.
2. Suba célula A e B, cada uma com commerce, payments, inventory, worker, seus bancos e seu broker. Dentro de cada célula, um PostgreSQL pode hospedar bancos lógicos separados; não compartilhe a instância entre células.
3. Use uma réplica por serviço, carga pequena e limites de memória registrados. Desligue mesh, réplicas de leitura e dashboards auxiliares durante este ensaio.
4. Configure shopA → A e shopB → B no roteador, tomando identidade somente da autenticação de laboratório já criada.
5. Verifique que eventos, pagamentos e estoque permanecem na célula correta. Não mova um tenant automaticamente quando ela ficar indisponível: os dados não apareceriam na outra célula.
6. Interrompa os serviços da célula A; faça novas compras na B e recupere A, drenando seu backlog.

**Aula 3 — Desafio, 1h30.** Aceite quando B concluir pedidos durante a falha de A; A sinalizar indisponibilidade sem desviar escritas; não existir evento ou registro do tenant na célula errada; recuperar A preservar idempotência.

**Entrega:** configuração reproduzível, tabela de roteamento e matriz de alcance de falhas; tag semana-27. O host e o roteador continuam compartilhados. Se a máquina não comportar as duas células, acrescente recursos ou tempo; executar uma por vez não comprova isolamento simultâneo.

## Semana 28 — Restaure o sistema e meça a perda

**Ponto de partida:** implantação principal estável; use apenas uma célula no exercício inicial. **Incremento:** backup, restauração e reconciliação documentados.

**Aula 1 — Teoria, 1h30.** Leia [planejamento de disaster recovery](https://docs.aws.amazon.com/wellarchitected/latest/reliability-pillar/plan-for-disaster-recovery-dr.html) e [SQL Dump e restauração no PostgreSQL](https://www.postgresql.org/docs/current/backup-dump.html). Pergunta: por que restaurar os bancos de pedidos e pagamentos em instantes diferentes pode produzir um pedido que desconhece uma cobrança?

**Código para estudar:** a organização HTTP em [OwnerControllerTests](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java) e a leitura SQL em [RelationalDataAccessApplication](https://github.com/spring-guides/gs-relational-data-access/blob/0fc4abb8d69547c3f82eb0e834665b575ebf75e3/complete/src/main/java/com/example/relationaldataaccess/RelationalDataAccessApplication.java). Escreva testes JdbcTemplate que consultem explicitamente o banco restaurado e confiram suas invariantes; essa verificação não deve inicializar novamente o esquema nem carregar fixtures sobre a restauração. Os comandos de backup vêm da documentação do PostgreSQL, não desses exemplos.

**Aula 2 — Construção, 4h.**

1. Liste pontos únicos de falha e defina metas locais de RTO/RPO antes do teste, com limites ajustáveis à máquina.
2. Crie pedidos marcados por horário. Para o primeiro backup consistente entre serviços, suspenda novas escritas, aguarde sagas/trabalhadores estabilizarem, confirme que não restam mensagens em trânsito e registre o último pedido confirmado.
3. Gere dumps dos bancos de commerce, payments, inventory e worker, preservando tabelas de outbox, inbox, idempotência e eventos. Guarde também configuração e versões; não inclua credenciais reais.
4. Retome a atividade, crie novos pedidos e provoque a interrupção do banco. Restaure os dumps em volumes novos, sem apagar os originais.
5. Reaponte os serviços, execute migrações compatíveis e confira preços, estoque, cobrança, estado RESERVED/CONSUMED/RELEASED das reservas e sequência dos eventos. Recrie tópicos e configurações em um Kafka de restauração separado; inicialize os grupos para consumir desde o início dos tópicos recriados, sem reutilizar offsets do cluster original nem mensagens posteriores ao backup. Documente reenvio a partir da outbox preservada e reconciliação, respeitando a inbox de cada consumidor.
6. Cronometre até a compra voltar a funcionar. Identifique a última escrita recuperada e os pedidos posteriores ausentes, comparando perda observada e objetivo.

**Aula 3 — Desafio, 1h30.** Aceite quando um backup for realmente restaurado; os quatro invariantes forem conferidos; uma compra nova terminar; RTO e RPO atingidos estiverem medidos, com toda divergência explicada.

**Entrega:** scripts de backup/restauração, inventário e runbook; tag semana-28. Como extensão, restaure bancos de instantes diferentes e repare a inconsistência por reconciliação, sem cobrar novamente.

## Semana 29 — Acompanhe uma compra pelos serviços

**Ponto de partida:** logs, métricas e identificadores existentes. **Incremento:** rastreamento distribuído, painel e alerta conectados ao fluxo de negócio.

**Aula 1 — Teoria, 1h30.** Estude os quatro sinais em [Monitoring Distributed Systems](https://sre.google/sre-book/monitoring-distributed-systems/) e instalação/configuração do [Java Agent do OpenTelemetry](https://opentelemetry.io/docs/zero-code/java/agent/). Pergunta: por que HTTP 202 com baixa latência pode coexistir com pedidos que nunca chegam ao estado final?

**Código para estudar:** o [exemplo JavaAgent com Spring Boot](https://github.com/open-telemetry/opentelemetry-java-examples/tree/main/javaagent), especialmente [collector-config.yaml](https://github.com/open-telemetry/opentelemetry-java-examples/blob/main/javaagent/collector-config.yaml), Dockerfile e docker-compose.yml. Adapte exportação OTLP e nome do serviço. O exemplo exporta ao diagnóstico; acrescente o backend de traces que você escolheu, sem duplicar agentes e instrumentação.

**Aula 2 — Construção, 4h.**

1. Crie um perfil observability com Collector, Prometheus, Grafana e um backend de traces, por exemplo Jaeger. Registre versões e exposição apenas local.
2. Instrumente commerce, payments, inventory e worker com o agente Java compatível. Use nomes estáveis dos serviços.
3. Faça uma compra e verifique propagação por HTTP/gRPC. Na publicação/consumo de eventos, confirme os cabeçalhos de contexto; adicione propagação explícita se sua combinação de bibliotecas não a produzir.
4. Correlacione logs com traceId e requestId. Trate reentregas como execuções observáveis sem apagar evidência da tentativa anterior.
5. Crie painéis de latência, tráfego, erros, saturação, backlog e pedidos pendentes por idade. Não use orderId como label de métrica.
6. Defina um alerta para atraso de conclusão e outro para falhas técnicas. Introduza pagamento lento e observe disparo, diagnóstico e recuperação.

**Aula 3 — Desafio, 1h30.** Receba apenas um orderId e encontre a causa da demora. Aceite quando conseguir localizar o pedido, ligar chamadas e processamento assíncrono, apontar a dependência lenta e mostrar o alerta recuperando após a correção.

**Entrega:** configuração, painel exportado, uma captura de trace e roteiro de diagnóstico; tag semana-29. Não grave tokens, senhas ou dados pessoais nos sinais.

## Semana 30 — Transforme a jornada completa em uma verificação automática

**Ponto de partida:** PedidoLab funcional, operável e rastreável. **Incremento:** suíte final de aceitação e preparação para reprodução por outra pessoa.

**Aula 1 — Teoria, 1h30.** Leia integração com serviços reais em [Testcontainers no Spring Boot](https://docs.spring.io/spring-boot/4.0/reference/testing/testcontainers.html) e o exemplo oficial [Testcontainers Spring Boot Quickstart](https://github.com/testcontainers/testcontainers-java-spring-boot-quickstart). O exemplo contém dependências e imports de outra geração; adapte os padrões à documentação versionada de Boot 4.0, sem substituir seu gerenciamento de versões.

**Código para estudar:** [OwnerControllerTests](https://github.com/spring-projects/spring-petclinic/blob/1a87d2987d2cb7bd4247859db286b068cad1c40c/src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java) para MVC e [BookingService](https://github.com/spring-guides/gs-managing-transactions/blob/e026425c7bfedb611ceef87fa80cbae3fb2398c1/complete/src/main/java/com/example/managingtransactions/BookingService.java)/[AppRunner](https://github.com/spring-guides/gs-managing-transactions/blob/e026425c7bfedb611ceef87fa80cbae3fb2398c1/complete/src/main/java/com/example/managingtransactions/AppRunner.java) para operação JDBC e verificação de rollback. Converta os cenários em testes JUnit: `@JdbcTest` para repositórios explicitamente importados, `@SpringBootTest` para a aplicação completa e Testcontainers para PostgreSQL/Kafka reais. Pergunta: quais falhas de banco e mensageria um teste que simula todas as dependências não consegue detectar?

**Aula 2 — Construção, 4h.**

1. Reúna testes de domínio, integração e jornada; mantenha os testes rápidos separados do ambiente completo. Testes Java ficam no `src/test/java` de cada aplicação, espelhando as funcionalidades; fixtures específicas ficam em `src/test/resources` quando necessárias. Scripts externos de jornada/carga permanecem em `tests/`. Use nomes de teste reconhecidos pelo ciclo configurado, como `*Tests`; não suponha descoberta automática de classes `*IT` sem configurar a execução correspondente. Confira nos relatórios Maven que as classes esperadas foram executadas, inclusive as que exigem Docker, sem aceitar skips como evidência do cenário.
2. Crie um teste para catálogo → pedido → reserva → pagamento → confirmação → despacho → entrega, consultando até um limite de tempo em vez de usar espera fixa arbitrária.
3. Acrescente cenários de estoque insuficiente, pagamento rejeitado, reenvio e tenant tentando acessar pedido alheio. O tenant autorizado vem da credencial, nunca do corpo da requisição.
4. Reinicie o worker durante um evento e verifique entrega sem duplicação dos efeitos.
5. Prepare uma coleção de chamadas HTTP ou script cliente com dados fictícios e variáveis de ambiente. Ela será a interface demonstrável do backend.
6. Documente `./mvnw verify` dentro de cada aplicação para compilar/testar e validar formatação/Checkstyle configurados; a automação prepara os checkouts nas revisões de `docs/repositories.md` e verifica cada projeto em sua própria raiz. A verificação integrada confere também a versão dos contratos compartilhados. Documente também a geração de imagens Maven e `docker compose -f docker-compose.yml up -d` na raiz para o perfil principal. Prepare o workflow de integração contínua com esses comandos e os serviços necessários aos testes; publicá-lo é opcional, executá-lo localmente e manter a definição fazem parte da entrega.

**Aula 3 — Desafio, 1h30.** Rode a suíte duas vezes com ambientes descartáveis. Aceite quando não houver dependência de IDs fixos deixados por execução anterior; as credenciais de shopA não acessarem shopB; as falhas conhecidas produzirem estados previstos; a jornada terminar em entrega sem edição manual do banco.

**Entrega:** suíte, cliente HTTP, workflow e README atualizado; tag semana-30.

## Semana 31 — Execute o ensaio final de falhas

**Ponto de partida:** comandos de aceitação e observabilidade. **Incremento:** relatório de comportamento comprovado sob falhas, com correções e repetições.

**Aula 1 — Teoria, 1h30.** Releia a definição dos seus objetivos e o capítulo [Handling Overload](https://sre.google/sre-book/handling-overload/). Consulte os exemplos de criação e remoção de falhas no [Toxiproxy](https://github.com/Shopify/toxiproxy). Pergunta: como distinguir atraso recuperável de um pedido preso que nunca será reconciliado?

**Código para estudar:** [ToxiproxyContainerTest.java](https://github.com/testcontainers/testcontainers-java/blob/main/modules/toxiproxy/src/test/java/org/testcontainers/toxiproxy/ToxiproxyContainerTest.java). Observe rede, proxy, introdução do defeito e verificação da exceção; transfira o padrão para payment ou banco. Ajuste imports/dependências à versão que o seu projeto gerencia.

**Aula 2 — Construção, 4h.**

1. Crie uma matriz com cenário, hipótese, efeito esperado, métrica, invariante, procedimento de recuperação e resultado real.
2. Execute separadamente: resposta perdida após pagamento persistido; consumer interrompido antes de confirmar o offset; estoque concorrido; Redis indisponível; remoção de uma réplica da aplicação.
3. Para cada cenário, gere poucos pedidos identificáveis e repita a chave somente quando representar a mesma operação.
4. Inspecione trace, banco e outbox/inbox. Aguarde reconciliação até o prazo definido; identifique explicitamente qualquer caso que exija reparo.
5. Execute uma rodada na carga normal da semana 26 e outra com célula indisponível. A validação das células usa o perfil próprio, não exige ligar mesh simultaneamente.
6. Reexecute a restauração da semana 28. Corrija uma falha descoberta e guarde os resultados anterior e posterior, sem reescrever o histórico.

**Aula 3 — Desafio, 1h30.** Aceite quando cada hipótese possuir evidência; nenhum estoque ficar negativo; não ocorrer cobrança duplicada; pedidos concluírem ou ficarem pendentes com causa e ação conhecidas; a recuperação restabelecer a jornada. Se uma meta de tempo falhar, corrija a causa ou justifique sua revisão antes de nova rodada.

**Entrega:** matriz preenchida, evidências e uma análise de incidente; tag semana-31. Números de desempenho e disponibilidade devem vir dessas execuções.

## Semana 32 — Entregue o projeto completo e explique suas decisões

**Ponto de partida:** todos os incrementos implementados e verificados. **Incremento:** versão final reproduzível, documentação e demonstração.

**Aula 1 — Revisão, 1h30.** Releia [Non-Abstract Large System Design](https://sre.google/workbook/non-abstract-design/), focando a ligação entre hipótese, recurso e limite. Reabra o [exemplo oficial JavaAgent](https://github.com/open-telemetry/opentelemetry-java-examples/tree/main/javaagent) como referência de aplicação, configuração e ambiente executável apresentados juntos. A comparação serve para melhorar a reprodução do PedidoLab, não para trocar seu projeto pelo exemplo.

**Código para estudar:** confira Dockerfile, docker-compose.yml e collector-config.yaml dessa pasta como referência da configuração operacional. No PedidoLab, compare o empacotamento com `spring-boot:build-image` nos seus POMs e a configuração com seu Compose e Collector. Pergunta: se alguém recebesse somente seu repositório, que informação ainda precisaria pedir para demonstrar a compra completa?

**Aula 2 — Finalização, 4h.**

1. Em outra pasta, faça um clone limpo de `pedidolab` na revisão da entrega e dos projetos extraídos nos commits registrados em `docs/repositories.md`; use volumes novos. Siga exclusivamente o README: pré-requisitos, configuração, Maven Wrapper e diretório de cada aplicação, build de imagens, migração, seed explícito, inicialização e teste.
2. Corrija qualquer passo que dependa da sua IDE, de arquivo não versionado ou de dado anterior. Documente segredos de laboratório por placeholders e parâmetros, não por credenciais reais.
3. Demonstre catálogo → pedido → reserva → cobrança fictícia → confirmação → projeção de consulta → despacho → entrega.
4. Reenvie a mesma compra; mostre ausência de efeito duplicado. Demonstre rejeição de estoque, consulta isolada por tenant e uma recuperação após falha.
5. Entregue diagrama, contratos HTTP/gRPC/eventos, decisões, resultados de capacidade, testes, painéis e runbooks. Liste os perfis main, replication, sharding, cells e mesh-lab com seus usos; não exija todos simultaneamente.
6. Crie a tag semana-32 e uma versão final identificada. Confira que o histórico mostra a evolução a partir da API inicial.

**Aula 3 — Apresentação e avaliação, 2h.** Faça uma apresentação de 45 minutos: requisitos e volumes (10), arquitetura/dados (10), consistência/comunicação (10), falhas/operação (10), alternativa descartada (5). Depois atue como avaliador da gravação, formulando três perguntas de aprofundamento.

**Conclua quando:** o clone limpo executar a jornada; todos os cenários críticos da semana 31 tiverem evidência; você explicar cada componente e uma alternativa; conseguir identificar uma limitação real e a próxima mudança motivada por requisito. Use a rubrica de conclusão abaixo e reexecute qualquer item sem evidência.

**Entrega final:** backend completo do PedidoLab, suíte, cliente HTTP e dossiê reproduzível. Interface gráfica e publicação em nuvem são extensões, sem bloquear o resultado contratado da trilha.

## Rubrica de conclusão do projeto

Use esta avaliação própria junto dos critérios de cada semana. Atribua **0** a ausência/erro, **1** a uma explicação sem evidência suficiente e **2** a uma demonstração reproduzível com os limites reconhecidos.

| Dimensão | Evidência para 2 pontos |
|---|---|
| Requisitos e contratos | Jornadas, estados, identidade da loja e invariantes coerentes; contratos HTTP/gRPC/eventos documentados |
| Dados e consistência | Concorrência, reserva consumida/liberada, pagamento idempotente, réplica e reconstrução demonstrados |
| Comunicação | Mensagens recuperadas, efeitos deduplicados, contratos compatíveis e escolha síncrona/assíncrona justificada |
| Capacidade | Perfil de carga reproduzível, premissas com unidades e gargalo identificado por medições |
| Resiliência | Timeout, repetição, circuito, isolamento e retomada da saga exercitados sob falha |
| Publicação | Versões convivendo, reversão funcional e flag desligada sem novo build |
| Recuperação | Bancos restaurados, invariantes conferidas e RTO/RPO alcançados medidos |
| Observabilidade | Compra rastreável, atraso de negócio visível e diagnóstico sustentado por sinais |

Considere concluído ao obter **pelo menos 13 de 16 pontos**, sem zero em dados, resiliência ou recuperação, e cumprir os critérios da semana 32. A pontuação é uma referência pedagógica; uma lacuna exige corrigir e repetir o exercício. O resultado final é o backend executável, seu histórico de evolução, testes e evidências. Os perfis experimentais continuam disponíveis no repositório principal `pedidolab`, com instruções para ativar cada um.

## Correspondência com os 28 temas da grade


| Tema da grade | Semanas |
|---|---|
| 01 Redes e protocolos | 01, 07, 11 |
| 02 Storage, RAID e I/O | 02 |
| 03 CAP, ACID, BASE e PACELC | 04, 17 |
| 04 Modelos de dados e índices | 02, 03 |
| 05 Cache | 05 |
| 06 Monólitos, microsserviços e domínios | 06, 07, 11 |
| 07 Balanceamento e proxies | 12 |
| 08 API gateway | 13 |
| 09 BFF | 14 |
| 10 Service mesh | 23 |
| 11 Concorrência e paralelismo | 04, 10 |
| 12 Comunicação síncrona | 01, 07, 11 |
| 13 Comunicação assíncrona | 08, 09 |
| 14 Performance e escalabilidade | 15, 26 |
| 15 Scale Cube | 15, 16, 27 |
| 16 Sharding e partições | 16 |
| 17 Replicação | 17 |
| 18 CQRS | 18 |
| 19 Saga | 19 |
| 20 Event sourcing | 20 |
| 21 Idempotência e proteção contra falhas | 04, 07, 09, 21 |
| 22 Estratégias de publicação | 24 |
| 23 Planejamento de capacidade | 25 |
| 24 Carga e estresse | 26 |
| 25 Bulkhead e alcance da falha | 22 |
| 26 Células | 27 |
| 27 SPOF e recuperação | 28 |
| 28 Observabilidade | 01, 15, 29 |

O calendário respeita dependências; as semanas finais integram conhecimentos. A conclusão depende dos critérios de cada aula e da reprodução final, não apenas da passagem das semanas.
