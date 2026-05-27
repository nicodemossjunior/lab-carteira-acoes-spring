# Carteira de Acoes com Padroes Spring

Projeto Spring Boot inspirado no laboratorio `lab-padroes-projeto-spring`, aplicando padroes de projeto em uma API para gestao de compras de acoes.

Padroes explorados:

- **Singleton**: componentes Spring gerenciados pelo container.
- **Strategy/Repository**: interface de servico e repositorios Spring Data.
- **Facade**: controllers REST expondo uma interface simples para persistencia e integracao externa.

## Funcionalidades

- Cadastro, edicao e exclusao de compras de acoes.
- Consulta de compras por ID, listagem completa e busca por ticker.
- Consolidado da posicao atual de um ticker com quantidade total, valor total e preco medio.
- Consulta de maiores altas e maiores baixas do mercado brasileiro via brapi.dev.

## Endpoints

- `GET /compras`
- `GET /compras/{id}`
- `GET /compras/ticker/{ticker}`
- `POST /compras`
- `PUT /compras/{id}`
- `DELETE /compras/{id}`
- `GET /carteira/consolidado`
- `GET /carteira/consolidado/{ticker}`
- `GET /mercado/maiores-altas?limite=10`
- `GET /mercado/maiores-baixas?limite=10`

## Configuracao

O token da brapi.dev e opcional para a aplicacao iniciar:

```properties
brapi.token=
```

Quando preenchido, ele sera enviado como `Authorization: Bearer <token>`.

## Executando localmente

Pre-requisitos:

- Java 11+
- Maven

Para compilar e executar os testes:

```bash
mvn clean test
```

Para iniciar a aplicacao localmente:

```bash
mvn spring-boot:run
```

A API ficara disponivel em:

```text
http://localhost:8080
```

Swagger/OpenAPI:

```text
http://localhost:8080/swagger-ui.html
```

Console H2:

```text
http://localhost:8080/h2-console
```

Dados do H2:

```properties
JDBC URL=jdbc:h2:mem:carteiradb
User Name=sa
Password=
```

## Executando com Docker Compose

Pre-requisitos:

- Docker
- Docker Compose
- Jar da aplicacao gerado em `target/`

O `Dockerfile` usa o pacote ja gerado em `target/lab-carteira-acoes-spring-0.0.1-SNAPSHOT.jar`. Portanto, gere o jar antes de construir a imagem:

```bash
mvn clean package
```

Suba a aplicacao em container:

```bash
docker compose up --build -d
```

A API ficara disponivel em `http://localhost:8080`.

Para acompanhar os logs:

```bash
docker compose logs -f carteira-acoes
```

Para parar e remover o container:

```bash
docker compose down
```

Variaveis opcionais podem ser configuradas em um arquivo `.env` baseado em `.env.example`:

```properties
BRAPI_URL=https://brapi.dev
BRAPI_TOKEN=
JAVA_OPTS=
```

## Exemplos de uso

Cadastrar uma compra:

```bash
curl -X POST http://localhost:8080/compras \
  -H "Content-Type: application/json" \
  -d '{
    "ticker": "petr4",
    "quantidade": 100,
    "preco": 28.50,
    "dataAquisicao": "2026-05-26"
  }'
```

Listar compras:

```bash
curl http://localhost:8080/compras
```

Buscar compras por ticker:

```bash
curl http://localhost:8080/compras/ticker/PETR4
```

Consultar consolidado do estoque atual de um ticker:

```bash
curl http://localhost:8080/carteira/consolidado/PETR4
```

Consultar lista consolidada de ativos em carteira:

```bash
curl http://localhost:8080/carteira/consolidado
```

Consultar maiores altas:

```bash
curl "http://localhost:8080/mercado/maiores-altas?limite=10"
```

Consultar maiores baixas:

```bash
curl "http://localhost:8080/mercado/maiores-baixas?limite=10"
```
