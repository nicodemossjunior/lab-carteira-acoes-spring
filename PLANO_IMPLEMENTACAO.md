# Plano: Carteira de Acoes com Padroes Spring

## Resumo

Criar um novo projeto Spring Boot inspirado no `lab-padroes-projeto-spring`, mantendo os mesmos padroes didaticos:

- `RestController` como **Facade**
- interface de servico como **Strategy**
- implementacao `@Service` como **Singleton** gerenciado pelo Spring
- `CrudRepository` para persistencia
- OpenFeign para integracao externa

O projeto sera uma API REST para registrar compras de acoes, consultar operacoes, consolidar a posicao atual de uma acao especifica por ticker com preco medio e buscar maiores altas/baixas do mercado brasileiro via brapi.dev.

## Principais mudancas

- Criar novo modulo Maven `lab-carteira-acoes-spring`, com Java 11, Spring Boot 2.5.4, Spring Web, Spring Data JPA, H2, OpenFeign e Springdoc.
- Usar pacote base `one.digitalinnovation.carteira`.
- Criar entidade `CompraAcao` com `id`, `ticker`, `quantidade`, `preco` e `dataAquisicao`.
- Normalizar `ticker` em maiusculas antes de persistir.
- Criar `CompraAcaoRepository extends CrudRepository<CompraAcao, Long>` com `findByTickerIgnoreCase(String ticker)`.
- Criar `CompraAcaoService` com CRUD, consulta por ticker, consolidado por ticker e consulta de mercado.
- Calcular o consolidado dinamicamente com base no estoque atual da acao especifica:
  - `quantidadeTotal = soma(quantidade)`
  - `valorTotal = soma(quantidade * preco)`
  - `precoMedio = valorTotal / quantidadeTotal`, escala 2 e `RoundingMode.HALF_UP`

## API REST

- `GET /compras`: lista todas as compras.
- `GET /compras/{id}`: busca compra por ID.
- `GET /compras/ticker/{ticker}`: lista compras de um ticker.
- `POST /compras`: cadastra compra.
- `PUT /compras/{id}`: atualiza compra existente.
- `DELETE /compras/{id}`: remove compra.
- `GET /carteira/consolidado/{ticker}`: retorna posicao atual consolidada do ticker.
- `GET /mercado/maiores-altas?limite=10`: consulta maiores altas.
- `GET /mercado/maiores-baixas?limite=10`: consulta maiores baixas.

## Integracao externa

- Usar OpenFeign com `@FeignClient(name = "brapi", url = "${brapi.url:https://brapi.dev}")`.
- Consumir `GET /api/quote/list` com `sortBy=change`, `sortOrder=asc|desc`, `limit` e `type=stock`.
- Configurar token opcional em `application.properties` com `brapi.token=`.
- Se o token estiver preenchido, enviar `Authorization: Bearer <token>` via `RequestInterceptor`.

## Testes

- Manter teste de contexto `contextLoads()`.
- Testar cadastro com ticker normalizado.
- Testar busca por ticker ignorando caixa.
- Testar calculo de preco medio com multiplas compras.
- Testar atualizacao e exclusao.
- Testar chamadas de maiores altas e maiores baixas com ordenacao correta.

## Assumptions

- O novo projeto sera separado do `lab-padroes-projeto-spring`.
- O banco sera H2 em memoria.
- Quantidade de acoes sera `Integer`; compras fracionarias nao entram no escopo inicial.
- O consolidado considera apenas compras, sem vendas, dividendos, taxas ou splits.
- O preco medio sera calculado sob demanda a partir das compras cadastradas.
