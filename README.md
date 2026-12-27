# OpsPilot

AI support assistant built with Java 25 and Spring AI. **Work in progress.**

It currently exposes a chat endpoint backed by a local LLM running on Ollama, so no API keys are needed and no data leaves your machine.

## Tech stack

- Java 25, Spring Boot 4.2, Spring AI 2.1
- Ollama (`qwen3:8b`)
- PostgreSQL + pgvector with Docker Compose (ready, not used yet)

## Getting started

Requirements: JDK 25, Docker and [Ollama](https://ollama.com).

```bash
ollama pull qwen3:8b
docker compose up -d
./mvnw spring-boot:run
```

On Windows, use `.\mvnw spring-boot:run`.

Then open: `http://localhost:8080/chat?q=Hello`

## Roadmap

- [x] Chat endpoint with a local LLM
- [ ] Structured output and incident REST API
- [ ] Angular chat UI with streaming
- [ ] Tool calling to query and create incidents
- [ ] RAG with citations and per-user permissions
- [ ] Automated evaluations
- [ ] Agent with human approval and audit log
- [ ] Cloud deployment with tracing and cost metrics
