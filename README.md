# Tutor IA — Perguntas e Respostas Distribuido

React → **Gateway** (Spring Boot, JWT) → RabbitMQ `perguntas.queue` → **Worker** (Spring AI + Ollama) → `respostas.queue` → Gateway (`@RabbitListener`) → **SSE** → React.

```
frontend/         React + TypeScript (Vite)
backend/gateway/  Spring Boot Web + Security (JWT) + AMQP + JPA (MySQL)
backend/worker/   Spring Boot sem Web (Spring AI -> Ollama)
docker-compose.yml  RabbitMQ, MySQL, Ollama
```

## Como rodar
1. `cp .env.example .env` (e ajuste os valores)
2. `docker compose up -d`
3. Baixar o modelo: `docker compose exec ollama ollama pull llama3.2:3b`
4. Gateway: `cd backend/gateway && gradle bootRun` (ou rode pela IntelliJ; porta 8080)
5. Worker: `cd backend/worker && gradle bootRun`
6. Frontend: `cd frontend && npm install && npm run dev` (http://localhost:5173)

> Os projetos Gradle nao trazem o wrapper. A IntelliJ configura sozinha; ou rode `gradle wrapper` dentro de cada pasta.
> Variaveis do `.env` precisam estar no ambiente ao rodar gateway/worker (na IntelliJ: Run Configuration > Environment variables); sem elas valem os padroes do `application.yml`.

Painel do RabbitMQ: http://localhost:15672 (guest/guest).

## Decisoes
- SSE (stream por usuario, JWT no header via `@microsoft/fetch-event-source`); uma unica instancia do gateway (mapa de emitters em memoria).
- Filas/exchanges duraveis, mensagens persistentes; JSON (Jackson) nos dois lados.
- Retry da LLM: `spring.ai.retry.*` (3 tentativas, 2 s). Se esgotar, o worker publica resposta com status `ERRO`.
- Historico em MySQL; limite de perguntas por usuario/minuto (`RATE_LIMIT_PER_MINUTE`, HTTP 429).
