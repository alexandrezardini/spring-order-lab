# Semana 01 — Entrega

## Status da entrega

- **Commit:** `d3c2df0` em `main` — "Semana 01: catálogo de produtos HTTP em memória".
- **Tag anotada:** `semana-01` apontando para esse commit.
- **Testes:** 13 testes, `BUILD SUCCESS` (`@WebMvcTest` de sucesso e erro + testes do
  repositório in-memory + context load).
- **Não publicado:** não houve `push`. Commit e tag estão locais; para publicar:
  `git push origin main --tags`.

Conteúdo da entrega: `ProductController` (listar, consultar por ID, criar com ID gerado
no servidor), validação + corpo de erro padronizado `{code, message}`, filtro de log
(`method/path/status/durationMs/requestId` + eco de `X-Request-Id`), Actuator exposto só
em `/health`, `README.md` com comandos do Maven Wrapper, `requests/semana-01.http` e
`docs/semana-01/report.md`.

## Por que um HTTP 500 prova que a requisição chegou mais longe que uma falha de DNS

Pense na pilha de camadas que a requisição atravessa, de baixo para cima:
**DNS (nome) → TCP (transporte) → HTTP (aplicação)**. Cada degrau só é alcançado se o
anterior teve sucesso.

Um **HTTP 500** é uma resposta de status HTTP. Para o cliente receber *qualquer* linha
`HTTP/1.1 500`, foi obrigatório que, em ordem:

1. **DNS resolveu** — o nome virou um IP. Sem isso, nem haveria para onde abrir socket.
2. **TCP conectou** — houve handshake (SYN/SYN-ACK/ACK) e um socket aberto até o servidor.
3. **HTTP trafegou** — a requisição foi enviada, chegou até a **aplicação**, que a
   processou, entrou no seu código, estourou uma exceção não tratada (ou equivalente) e
   **o próprio servidor gerou e devolveu** o `500`.

Ou seja, o `500` é a aplicação dizendo "recebi sua requisição e falhei ao processá-la". É
um erro **do servidor**, produzido no topo da pilha — a prova mais forte possível de que
a mensagem percorreu o caminho inteiro.

Uma **falha de DNS** morre no primeiro degrau: o cliente nem obtém um IP. Nenhum pacote é
enviado ao servidor, nenhum socket é aberto, nenhum byte HTTP existe. No `curl` isso
aparece como `curl: (6) Could not resolve host` — um erro **do lado do cliente/resolvedor**,
não uma resposta do servidor.

O contraste decisivo: **quem emitiu a mensagem**. No `500`, foi o servidor (logo, a
requisição chegou lá). Na falha de DNS, foi a stack local do cliente (logo, a requisição
nunca saiu da origem). Por isso o `500` prova um alcance estritamente maior — na verdade,
alcance **máximo**: topo da pilha, dentro do código da aplicação. (Compare com os três
casos do `report.md`: `curl: (6)` morre no DNS, `curl: (7)` morre no TCP, e qualquer
`HTTP/1.1 <status>` — inclusive `500` — significa que a aplicação respondeu.)

## Aprofundando DNS com a RFC 1034

A RFC 1034 ("Domain Names — Concepts and Facilities") formaliza o degrau que, quando
falha, produz o `curl: (6)`:

- **Espaço de nomes como árvore (§3.1).** O domínio é uma árvore de nós; cada nó tem um
  *label* de 0 a 63 octetos, e o nome é "a lista dos labels no caminho do nó até a raiz".
  A raiz é o label vazio (o `.` final). A comparação é case-insensitive.
- **Resource Records (§3.6).** A informação vive em RRs, cada um com *owner, type, class,
  TTL e RDATA*. Tipos relevantes: `A` (endereço IPv4), `AAAA` (IPv6), `CNAME` (apelido →
  nome canônico), `NS` (servidor autoritativo de uma zona), `SOA` (autoridade da zona).
  Resolver um nome para IP é, no fim, buscar o RR `A`/`AAAA` daquele owner.
- **Servidores de nomes, zonas e autoridade (§4.1–4.2).** O espaço é cortado em *zones*
  ("cuts"); um name server é **autoridade** sobre as zonas que administra. Uma zona guarda
  seus dados autoritativos, as **delegações** para subzonas (via `NS`) e os RRs de *glue*
  com os endereços desses servidores delegados.
- **Resolvedores e o algoritmo de resolução (§5.3.3).** O *resolver* (a biblioteca que o
  `getaddrinfo` do `curl` usa) executa, em laço:
  1. **Busca local** — se a resposta já está no cache/informação local, retorna.
  2. **Achar os melhores servidores** — localiza os `NS` mais específicos para o `SNAME`,
     caminhando em direção à raiz.
  3. **Consultar e analisar** — pergunta aos servidores até um responder; então cacheia
     respostas autoritativas, **segue delegações** para servidores "melhores",
     **persegue `CNAME`** trocando o `SNAME` pelo nome canônico, e tenta de novo em falha
     de servidor.
- **Recursivo vs. iterativo (§4.3.1).** Em modo **recursivo** o servidor age como resolver
  e devolve "ou um erro ou a resposta, nunca um *referral*"; em modo **iterativo** devolve
  *referrals* (os `NS` da próxima zona) para o cliente seguir sozinho. A resolução típica
  de um stub resolver é: pergunta recursiva a um resolver recursivo, que por sua vez itera
  root → TLD → autoritativo.
- **TTL e cache (§3.6).** Cada RR carrega um TTL que "descreve por quanto tempo o RR pode
  ser cacheado antes de ser descartado". É o que permite o cache em todos os níveis — e
  também por que mudanças de DNS demoram a propagar.

Ligando de volta ao lab: `http://nao-existe.invalid/` falha porque o TLD `.invalid` é
reservado para **nunca** existir no espaço de nomes — nenhuma zona o delega, a resolução
no §5.3.3 termina sem RR `A`, e o resolver devolve o erro que o `curl` reporta como
`(6) Could not resolve host`, **antes** de qualquer tentativa de TCP.
