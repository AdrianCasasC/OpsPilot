# OpsPilot

AI support assistant built with Java 25 and Spring AI. **Work in progress.**

It currently exposes a chat API backed by a local LLM running on Ollama, so no API keys are needed and no data leaves your machine. The chat can remember each conversation: its history is stored in PostgreSQL and survives restarts.

## Tech stack

- Java 25, Spring Boot 4.2, Spring AI 2.1
- Ollama (`qwen3:8b`)
- PostgreSQL with Docker Compose, used to store the chat history (the image includes pgvector, which will be used for RAG)

## Getting started

Requirements: JDK 25, Docker and [Ollama](https://ollama.com).

```bash
ollama pull qwen3:8b
docker compose up -d
./mvnw spring-boot:run
```

On Windows, use `.\mvnw spring-boot:run`.

## API

| Endpoint | Description |
| --- | --- |
| `GET /chat?q=...` | Answers a question, without memory |
| `GET /chat/uso?q=...` | Same as above, but also returns the input and output token counts |
| `POST /chat/{sesionId}` | Answers a message and remembers the previous ones in that session. Also returns the token counts |
| `POST /incidencias/clasificar` | Turns free text into a structured incident: title, category and urgency |

Example body for `POST /chat/{sesionId}`, sent as JSON:

```json
{"q": "My laptop won't start"}
```

Example for `POST /incidencias/clasificar`. The prompt and its evaluation are in Spanish:

```json
{"texto": "No sé cómo cambiar la firma del correo"}
```

It returns `titulo`, `categoria` (`HARDWARE`, `SOFTWARE`, `RED`, `ACCESOS` or `OTROS`) and `urgencia` (`ALTA`, `MEDIA` or `BAJA`). The model's answer is validated against a JSON schema generated from the Java types.

## Roadmap

- [x] Chat endpoint with a local LLM
- [x] Persistent chat memory per session
- [x] Structured output to classify incidents
- [ ] Incident REST API
- [ ] Angular chat UI with streaming
- [ ] Tool calling to query and create incidents
- [ ] RAG with citations and per-user permissions
- [ ] Automated evaluations
- [ ] Agent with human approval and audit log
- [ ] Cloud deployment with tracing and cost metrics

## Known limitations

- The model can be tricked into revealing its system prompt (see the failing cases in [evals/casos.md](evals/casos.md), in Spanish). For that reason the prompt contains no secrets, and permissions will be enforced in Java, not in the prompt.
- The classifier has only been evaluated with 20 short, clear cases. It consistently overrates the urgency of one of them: a slow printer needed the same afternoon (see [evals/clasificador.md](evals/clasificador.md), in Spanish).
