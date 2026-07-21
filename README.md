# CineSearch AI

Backend Spring Boot 3 para busca de filmes TMDb, cache Redis, favoritos e histórico por usuário com JWT.

## Arquitetura

- API REST: controllers e DTOs
- Serviços: regras de negócio e integração TMDb
- Persistência: PostgreSQL/JPA, schema versionado por Flyway
- Cache: Redis
- Segurança: JWT stateless e BCrypt
- Observabilidade: Actuator e endpoint Prometheus

## Variáveis de ambiente

Copie `.env.example` para `.env`. `POSTGRES_*` definem o banco, `TMDB_API_KEY` é a chave da API externa e `JWT_SECRET` deve ter pelo menos 32 caracteres aleatórios. `CORS_ALLOWED_ORIGINS` aceita origens separadas por vírgula.

## Executar com Docker

```bash
cp .env.example .env
docker compose up --build
```

A API estará em `http://localhost:8080`. As migrations Flyway são aplicadas automaticamente quando o backend inicia.

## Executar localmente

É necessário Java 25, Maven, PostgreSQL e Redis. Exporte `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`, `TMDB_API_KEY` e `JWT_SECRET`, então execute:

```bash
cd backend
mvn clean test
mvn spring-boot:run
```

## Endpoints úteis

- Swagger: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`
- Métricas: `http://localhost:8080/actuator/metrics`
- Prometheus: `http://localhost:8080/actuator/prometheus`

Para rotas autenticadas, obtenha um token em `POST /auth/login` e envie `Authorization: Bearer <token>`. Toda resposta inclui `X-Correlation-Id`, que pode ser informado pelo cliente para rastrear uma requisição nos logs.

## Testes

```bash
cd backend
mvn clean test
```

Os testes de integração usam Testcontainers e requerem Docker disponível.
