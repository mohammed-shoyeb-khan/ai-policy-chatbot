# AI Knowledge Chatbot — RAG, Rate Limiting & Token/Cost Controls

A Java / Spring Boot chatbot that answers questions **only** from the supplied (fictional) company policy files.
Besides answering, it controls **retrieval quality**, **conversation size**, **token usage**, **request rate** and **estimated LLM cost**.

| | |
|---|---|
| Language / framework | Java 17, Spring Boot 4.2.0 (see [note](#why-spring-boot-42)) |
| LLM | OpenAI `gpt-4o-mini` via Spring AI 2.1.0 |
| Embeddings | OpenAI `text-embedding-3-small` |
| Vector store | In-memory (cosine similarity) — see [design decisions](#design-decisions) |
| Rate limiting | Bucket4j (token bucket, per user/IP) |
| Token counting | JTokkit (`o200k_base`) before the call + real usage returned by OpenAI after the call |
| UI | Single static page (`src/main/resources/static/index.html`) |
| Tests | JUnit 5 — 36 tests, no network and no cost (fake LLM) |
| Deployment | Dockerfile (runs on Render's free plan or any Docker host) |

---

## Contents
1. [Results at a glance](#results-at-a-glance)
2. [Architecture](#architecture)
3. [Setup and run](#setup-and-run)
4. [Configuration](#configuration)
5. [API](#api)
6. [How it works](#how-it-works)
7. [Optimization experiment](#optimization-experiment-baseline-vs-optimized)
8. [Testing](#testing)
9. [Security](#security)
10. [Deployment](#deployment)
11. [Design decisions](#design-decisions)
12. [Limitations and next steps](#limitations-and-next-steps)
13. [Project structure](#project-structure)

---

## Results at a glance

- **20 / 20** validation questions answered correctly (17 known answers + 3 "not found" hallucination checks).
- Optimized mode uses **51 % fewer tokens** and **48 % less cost** per request than the baseline, with the same accuracy.
- Average optimized request: **~431 input + ~18 output tokens ≈ $0.000076**.
- Questions with no relevant policy text are answered "not found" **without calling the LLM** when retrieval finds nothing.

---

## Architecture

```
[User / Browser / API client]
        |
        v
[Spring Boot REST API]  POST /api/chat
        |
        +--> [RateLimitFilter]        Bucket4j, 10 req/min per user/IP  -> HTTP 429
        |
        +--> [BudgetService]          daily tokens / cost per user       -> blocked, recorded
        |
        v
[RetrievalService]
   query cleanup -> embed question -> [VectorStore] top-K (cosine)
   -> drop weak matches (min-similarity) -> drop duplicates (Jaccard >= 0.8)
   -> keep max-context-chunks
        |                                   (nothing relevant? -> "not found", LLM not called)
        v
[ConversationMemory]       last 5 exchanges + summary of older ones, capped at max-history-tokens
        |
        v
[PromptBuilder]            rules + policy context + history + question
                           enforced <= max-input-tokens (drop oldest history, then lowest chunks)
        |
        v
[SpringAiLlmClient]        OpenAI chat (max-output-tokens) — returns real token usage
        |
        +--> [CostCalculator]  tokens x configured prices
        |
        v
[Answer + sources + usage]  --> [UsageTracker]  GET /api/usage
```

**Indexing (once, on the first question):** `knowledge-base/*.txt` → `DocumentLoader` (one chunk per policy line, title prefixed)
→ OpenAI embeddings → in-memory `VectorStore` (33 chunks, ~754 embedding tokens).

---

## Setup and run

### Prerequisites
- Java 17+ (`java -version`)
- An OpenAI API key with credit (API billing is separate from a ChatGPT subscription)
- No Maven install needed — the Maven wrapper (`mvnw`) is included

### 1. Set the API key (never put it in a file)
Windows PowerShell:
```powershell
setx OPENAI_API_KEY "PASTE-YOUR-REAL-KEY-HERE"
```
Close and reopen the terminal / IDE afterwards. Check (without printing the key):
```powershell
if ($env:OPENAI_API_KEY) { "KEY FOUND" } else { "KEY MISSING" }
```
macOS / Linux: `export OPENAI_API_KEY=PASTE-YOUR-REAL-KEY-HERE`

### 2. Run
```powershell
.\mvnw spring-boot:run
```
Wait for `Started ChatbotApplication`, then open **http://localhost:8080**.

### 3. Run the tests (no API key or credit needed)
```powershell
.\mvnw test
```

### 4. Build a runnable jar
```powershell
.\mvnw -DskipTests package
java -jar target\chatbot-0.0.1-SNAPSHOT.jar
```

---

## Configuration

All limits and prices live in `src/main/resources/application.yml`. Nothing is hard-coded in Java.

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}          # from the environment, never committed
      chat:
        options:
          model: gpt-4o-mini
          temperature: 0.0
      embedding:
        options:
          model: text-embedding-3-small

ai:
  mode: optimized                 # optimized | baseline
  top-k: 5                        # chunks retrieved
  min-similarity: 0.30            # weaker chunks are dropped
  max-input-tokens: 4000          # hard limit for the whole prompt
  max-output-tokens: 500          # sent to OpenAI as max_completion_tokens
  max-context-chunks: 5
  max-history-tokens: 1200
  recent-exchanges: 5             # question+answer pairs kept word for word

  baseline:                       # only used when mode = baseline
    top-k: 15
    max-output-tokens: 1000

  pricing:                        # USD per 1K tokens — copy from the provider's price page
    input-cost-per-1k-tokens: 0.00015
    output-cost-per-1k-tokens: 0.0006
    embedding-cost-per-1k-tokens: 0.00002

  budget:
    max-daily-tokens-per-user: 10000
    max-daily-cost-per-user: 0.10
    max-daily-cost-total: 0.50    # all users together (0 = off)

rate-limit:
  requests-per-minute: 10

security:
  cors-allowed-origins: ${CORS_ALLOWED_ORIGINS:http://localhost:8080}

server:
  port: ${PORT:8080}              # hosting sites pass the port in PORT
  forward-headers-strategy: native  # real visitor IP behind a hosting proxy
```

Any value can be overridden at start-up, e.g. `--ai.mode=baseline` or `--rate-limit.requests-per-minute=20`.

Extra profiles used only for the experiment:
- `application-experiment.yml` — raises the daily budget and rate limit so 20 questions in a row are not blocked.
- `application-baseline.yml` — sets `ai.mode: baseline`.

---

## API

Callers are identified by the optional `X-User-Id` header (letters, digits, `-`, `_`; max 64). Without it, the client IP is used.
This identity is used for the rate limit, the daily budget and conversation ownership.

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/chat` | Ask a question (creates the conversation if the id is new or empty) |
| `POST` | `/api/conversations` | Start a new conversation, returns its id |
| `GET` | `/api/conversations/{id}` | Conversation history |
| `DELETE` | `/api/conversations/{id}` | Clear (delete) a conversation |
| `GET` | `/api/usage` | Token / cost usage and breakdown |
| `DELETE` | `/api/usage` | Reset usage statistics (used by the experiment; daily budgets are **not** reset) |
| `GET` | `/actuator/health` | Health check |

### POST /api/chat
Request:
```json
{
  "conversationId": "abc123",
  "message": "How many annual leave days do I get?"
}
```
Response (from a real run; `embeddingTokens` is approximate):
```json
{
  "conversationId": "abc123",
  "answer": "Eligible employees receive 24 working days of annual leave per calendar year.",
  "sources": ["Leave_Policy.txt"],
  "usage": {
    "inputTokens": 221,
    "outputTokens": 14,
    "totalTokens": 235,
    "estimatedCost": 0.000042,
    "contextTokens": 138,
    "historyTokens": 0,
    "embeddingTokens": 9,
    "contextChunks": 5,
    "mode": "optimized"
  },
  "blocked": false
}
```
`estimatedCost` includes the chat call and the question embedding.

PowerShell example:
```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/chat `
  -ContentType "application/json" -Headers @{ "X-User-Id" = "alice" } `
  -Body '{"conversationId":"abc123","message":"How many annual leave days do I get?"}'
```
curl example:
```bash
curl -X POST http://localhost:8080/api/chat -H "Content-Type: application/json" -H "X-User-Id: alice" \
     -d '{"conversationId":"abc123","message":"How many annual leave days do I get?"}'
```

Unsupported question:
```json
{ "answer": "I could not find that information in the available knowledge base.", "sources": [], ... }
```

Daily budget reached (HTTP 200, the LLM is **not** called, the block is recorded):
```json
{
  "answer": "The configured daily AI budget has been reached (daily token budget of 10000 tokens). The question was not sent to the AI. Please try again tomorrow.",
  "sources": [],
  "blocked": true
}
```

### Errors
| Status | `error` | When |
|---|---|---|
| 400 | `INVALID_REQUEST` | Empty message, message > 1000 chars, invalid conversation id, broken JSON |
| 404 | `CONVERSATION_NOT_FOUND` | Unknown conversation, or one owned by another user |
| 429 | `RATE_LIMIT_EXCEEDED` | More than `requests-per-minute` chat requests (has a `Retry-After` header) |
| 502 | `AI_SERVICE_ERROR` | OpenAI unreachable or returned an error |

```json
{ "error": "RATE_LIMIT_EXCEEDED", "message": "Too many requests. The limit is 10 per minute. Please wait 6 seconds and try again." }
```

### GET /api/usage
Real output after the optimized experiment run (20 questions; experiment profile, so the limits are raised):
```json
{
  "mode": "optimized",
  "requests": 20,
  "llmCalls": 19,
  "answeredWithoutLlm": 1,
  "blockedByBudget": 0,
  "rateLimited": 0,
  "inputTokens": 8613,
  "outputTokens": 354,
  "totalTokens": 8967,
  "estimatedCost": 0.001524,
  "breakdown": {
    "systemPromptTokens": 1729,
    "contextTokens": 2417,
    "historyTokens": 4029,
    "questionTokens": 172,
    "queryEmbeddingTokens": 204,
    "indexingEmbeddingTokens": 754
  },
  "averages": {
    "inputTokensPerRequest": 430.7,
    "outputTokensPerRequest": 17.7,
    "totalTokensPerRequest": 448.4,
    "costPerRequest": 0.000076
  },
  "today": { "userId": "experiment-optimized", "tokensUsed": 8967, "tokenLimit": 1000000, "costUsed": 0.001508, "costLimit": 10.0 },
  "serviceToday": { "costUsed": 0.001524, "costLimit": 10.0 },
  "recentBlockedRequests": []
}
```
`serviceToday` is what all users together have spent today (the normal limit is $0.50; the experiment profile raises it).

The `breakdown` shows **where input tokens are spent**: fixed rules, retrieved policy text, conversation history and the question.
`estimatedCost` also includes the one-time indexing of the knowledge base (754 embedding tokens).
In this run, history (4,029) was the largest part of the input, ahead of policy context (2,417), because all 20 questions were in one conversation.

---

## How it works

### 1. RAG pipeline
| Step | Class | Detail |
|---|---|---|
| Load | `DocumentLoader` | Reads `classpath:knowledge-base/*.txt`; skips `RAG_Validation_Questions.txt` and `README_KNOWLEDGE_BASE.txt` (not policies) and the `Purpose:` / `Important:` lines repeated in every file |
| Chunk | `DocumentLoader` | One chunk per policy line, prefixed with the document title (e.g. `Employee Leave Policy - Annual Leave: ...`) so each chunk stands alone |
| Embed + store | `VectorStore` | Embeds all chunks once (lazily, on the first question) and keeps them in memory |
| Retrieve | `RetrievalService` | Cleans the query, embeds it, cosine similarity, top-K |
| Filter | `RetrievalService` | Drops chunks below `min-similarity`, removes near-duplicates (word-set Jaccard ≥ 0.8), keeps at most `max-context-chunks` |
| Prompt | `PromptBuilder` | Rules + `[source] chunk` lines + history + question, within `max-input-tokens` |
| Answer | `SpringAiLlmClient` | OpenAI chat with `max_completion_tokens`, temperature 0 |

**Hallucination control (two layers):**
1. If retrieval finds no chunk above `min-similarity`, the app answers *"I could not find that information in the available knowledge base."* **without calling the LLM**.
2. Otherwise the system prompt instructs the model to answer only from the context and to reply with exactly that sentence when the answer is missing. Sources are hidden when the whole answer is "not found".

**Yes/no questions:** the rules also tell the model to answer "Can I ...?" questions with yes or no and the actual limit. Example: *"Can I work from home three days every week?"* → *"No, eligible employees may work from home up to 2 working days per week..."* (without this rule, the strict "not found" rule made the model refuse).

**Follow-up questions:** short questions (< 6 words, e.g. "And sick leave?") get the previous user question added to the *search text* only, so retrieval still finds the right policy.

### 2. Conversation memory (`ConversationMemory`)
- **Recent window:** the last `recent-exchanges` (5) question+answer pairs are sent word for word.
- **Summary of older messages:** older turns are replaced by a one-line summary of the questions asked. It is built in code (no extra LLM call), so making the summary costs nothing.
- **Cap:** if summary + window exceed `max-history-tokens`, the oldest window pairs are dropped first, then the summary is shortened.
- The full history is still stored for `GET /api/conversations/{id}`; only the controlled part is sent to the LLM.

### 3. Token limits (`TokenCounter`, `PromptBuilder`)
- Tokens are counted **before** the call with JTokkit, so limits are enforced locally.
- If rules + question + history exceed `max-input-tokens`, the oldest history messages are dropped; policy chunks are then added best-score-first only while they fit.
- `max-output-tokens` is sent to OpenAI as `max_completion_tokens`.
- After the call, the **real** `prompt_tokens` / `completion_tokens` returned by OpenAI are used for usage and cost.

### 4. Cost and budget (`CostCalculator`, `BudgetService`, `UsageTracker`)
- Cost = `input/1000 × input price + output/1000 × output price + embedding/1000 × embedding price`, all prices from configuration.
- Every request records input, context, history, question, output, embedding tokens and cost.
- Before any spending, `BudgetService` checks the user's tokens and cost **for today**. If a limit is reached: the LLM call is stopped, a clear message is returned (`blocked: true`), and the blocked request is recorded (`blockedByBudget`, `recentBlockedRequests`). Counters restart each new day.
- A **service-wide** daily cost limit (`max-daily-cost-total`) applies to all users together. Users are identified by a header or IP, so someone could switch ids to get a fresh per-user budget; the service-wide limit caps the total spend anyway. `DELETE /api/usage` resets only the statistics, never the budgets.

### 5. Rate limiting (`RateLimitFilter`)
- Bucket4j token bucket per user/IP: `requests-per-minute` tokens, refilled every minute.
- Applies to `POST /api/chat` (the endpoint that costs money). Exceeding it returns **HTTP 429** with `Retry-After`.
- Independent from the budget: the rate limit controls **how often**, the budget controls **how much**.

---

## Optimization experiment (baseline vs optimized)

**Method:** the same 20 questions from `RAG_Validation_Questions.txt` were asked **in one conversation** (so history grows like a real chat), once per mode, with the same model and prices.
Script: `experiment/run-experiment.ps1` → results in `experiment/`.

| | Baseline | Optimized |
|---|---|---|
| Retrieved chunks | top-15, all sent | top-5, weak matches and duplicates removed |
| History | entire conversation | last 5 exchanges + summary, ≤ 1200 tokens |
| Input limit | none | ≤ 4000 tokens |
| Output limit | 1000 | 500 |
| No relevant context | LLM still called | answered without the LLM |

### Results (gpt-4o-mini)

| Metric (average per request) | Baseline | Optimized | Change |
|---|---:|---:|---:|
| Input tokens | 893.0 | 430.6 | **−52 %** |
| – of which policy context | 438.7 | 120.8 | **−72 %** |
| – of which conversation history | 340.3 | 201.4 | **−41 %** |
| Output tokens | 17.9 | 17.7 | −1 % |
| Total tokens | 910.8 | 448.4 | **−51 %** |
| Policy chunks sent | 15 | 4.1 | **−73 %** |
| Estimated cost per request (USD) | 0.000145 | 0.000076 | **−48 %** |
| Total cost, 20 questions (USD) | 0.002898 | 0.001511 | **−48 %** |
| Correct answers | 20 / 20 | 20 / 20 | same |

### Explanation
- **Context trimming and de-duplication** gave the biggest saving (−72 % context tokens): most questions need 1–2 policy lines, but the baseline sent 15.
- **History window + summary** cut history tokens by 41 %. The gap grows with longer conversations: baseline history grows without limit (input reached 1,246 tokens at question 20), while optimized history stops at the cap.
- **Output tokens barely changed**: answers are short anyway; the output limit is a safety cap, not a saving here.
- **Skipping the LLM** when retrieval finds nothing saved a full call for one of the three "not found" questions.
- The cost saving (−48 %) is a little smaller than the token saving (−51 %) because output tokens cost 4× more than input tokens and were not reduced.
- The fixed rules (system prompt, ~91 tokens) are sent in both modes, so they are not reduced either.

### Trade-offs
- A higher `min-similarity` or a lower `top-k` saves more tokens but risks dropping a useful chunk for vaguely worded questions. 0.30 / 5 kept 20/20 correct.
- The code-built summary is free but keeps only the earlier *questions*, not the answers. An LLM-written summary would keep more meaning but costs an extra call.
- Dropping old history saves tokens but the bot can forget early context in very long chats.
- For two "not found" questions (CEO salary, number of employees), some chunks still scored above 0.30, so the LLM was called and correctly refused. A higher threshold would avoid those calls but needs re-checking against all known-answer questions.

---

## Testing

```powershell
.\mvnw test        # 36 tests, ~30 s, no network, no cost
```
Tests use `FakeLlmClient` (bag-of-words embeddings + an answer picked from the context), so they are deterministic and free.

| Required test | Where |
|---|---|
| RAG retrieval | `RagTest` — loading, skipped files/lines, chunk titles, right document retrieved, de-duplication, query cleanup |
| Known-answer | `ChatServiceTest.answersKnownQuestionsWithSources` — leave, WFH, hotel limit, IT ticket (answer + source) |
| Unsupported question / hallucination | `ChatServiceTest.doesNotInventAnswersAndSkipsTheAiCall` — CEO salary, revenue, employees |
| Rate limit | `RateLimitFilterTest` (11th request → 429, per-user buckets) and `ChatControllerTest.rateLimitReturns429` |
| Token limit | `TokenAndMemoryTest` — prompt ≤ `max-input-tokens`, history dropped first, baseline not trimmed |
| Cost budget | `ChatServiceTest.stopsTheAiCallWhenTheDailyBudgetIsReached`, `budgetIsPerUserAndStartsAgainTomorrow`, `serviceWideBudgetBlocksEveryUser`, `resettingStatisticsDoesNotResetTheBudget` |
| Conversation memory | `TokenAndMemoryTest` (window + summary, history cap) and `ChatServiceTest.keepsAMultiTurnConversation` |
| Controller / service | `ChatControllerTest` (chat, validation 400, history, ownership 404, clear 204, usage), `ChatServiceTest` |

The real OpenAI path was validated with the experiment script (20/20 correct in both modes).

---

## Security
- The API key is read from the `OPENAI_API_KEY` environment variable; it is not in any file in the repository.
- Request validation: message required, ≤ 1000 characters; conversation id and `X-User-Id` restricted to `[A-Za-z0-9_-]`, ≤ 64 characters.
- Logs contain only ids and numbers (tokens, cost, chunk counts) — never questions, answers, prompts or keys.
- CORS allows only the configured origin (`security.cors-allowed-origins`) for `/api/**`.
- Users can only read or delete their own conversations (others get 404).
- Error responses do not expose stack traces; unexpected errors return a generic 500.
- Only the `health` actuator endpoint is exposed.

---

## Deployment

The project has a `Dockerfile`: it builds the jar, then runs it on a small Java 17 runtime image as a non-root user.
The OpenAI key is **not** in the image; it is passed as the `OPENAI_API_KEY` environment variable.

### Render (free plan)
1. Push the project to GitHub.
2. On render.com: **New → Web Service** → pick the repository. Render detects the `Dockerfile`.
3. Instance type: **Free**.
4. Environment variables: `OPENAI_API_KEY` = your key.
5. Health check path: `/actuator/health`.
6. **Deploy**. The app is then available at `https://<service-name>.onrender.com`.

Notes:
- Render passes the port in `PORT`; the app reads it (`server.port: ${PORT:8080}`).
- `forward-headers-strategy: native` makes the rate limit and budgets use the real visitor IP instead of Render's proxy.
- The JVM is limited to 70 % of the container memory (`JAVA_TOOL_OPTIONS`); the app uses about 300 MB, within the free plan's 512 MB.
- Free instances sleep when idle; the first request after a pause takes longer.
- Spending is capped by the service-wide daily budget (`max-daily-cost-total: 0.50`) and by the prepaid OpenAI credit (auto-recharge off).

### Any Docker host
```bash
docker build -t ai-policy-chatbot .
docker run -p 8080:8080 -e OPENAI_API_KEY=PASTE-YOUR-REAL-KEY-HERE ai-policy-chatbot
```

---

## Design decisions

- **Spring AI** for the OpenAI connection (chat + embeddings), hidden behind a small `LlmClient` interface. The rest of the app does not depend on Spring AI, and tests swap in a fake client.
- **Model name passed on every request.** In Spring AI 2.1, per-request options replace the configured defaults, so the client sets the model, temperature and output limit explicitly. Without this, Spring AI fell back to its own default reasoning model, which added hidden reasoning tokens (227 output tokens instead of 14).
- **A yes/no rule in the prompt.** Re-checking the requirement's example questions showed that *"Can I work from home three days every week?"* was answered "not found": the policy says 2 days, so the strict rule made the model refuse. One extra rule (answer yes/no and state the real limit) fixed it; all 20 validation questions were re-run with the real model afterwards (20/20).
- **`gpt-4o-mini`** — cheap, and its token usage is predictable (no hidden reasoning tokens), which makes the token/cost numbers easy to measure and explain.
- **In-memory vector store** — the knowledge base is 33 chunks; a database (pgvector/Chroma) would add setup without benefit at this size. The `VectorStore` class is small and could be replaced.
- **Line-based chunking** — every policy line is one self-contained rule, so line chunks give precise retrieval and accurate sources. The title prefix keeps meaning.
- **Code-built history summary** instead of an LLM summary — zero extra cost and deterministic; documented trade-off above.
- **Budget checked before spending** — a request is blocked once today's usage has reached the limit. One request can push usage slightly over the limit; the next one is blocked.
- **Budget block returns HTTP 200 with `blocked: true`** so the UI can show the message as a normal reply; HTTP 429 is reserved for the rate limit, keeping the two controls distinct.
- **Usage data in memory** — simple for this assignment; it resets on restart.

### Why Spring Boot 4.2
The requirements mention Spring Boot 3.x. Spring Initializr (start.spring.io) and IntelliJ only offered 4.x at the time this project was created, so 4.2.0 was used. It still targets Java 17, and the code uses no 4.x-only features.

---

## Limitations and next steps
- Conversations, usage and buckets are in memory: lost on restart and not shared between instances (Redis or a database would fix this).
- Users are identified by a header or IP, not by login.
- Re-indexing happens on each start (~754 embedding tokens, about $0.000015).
- The keyword check in the experiment script is a simple heuristic; answers marked `CHECK` should be read manually.

---

## Project structure
```
chatbot/
├── pom.xml
├── README.md
├── Dockerfile                      container build for deployment
├── experiment/
│   ├── run-experiment.ps1          baseline vs optimized script
│   ├── comparison.md               results table
│   └── results-*.csv, summary-*.json
└── src/
    ├── main/java/com/intern/chatbot/
    │   ├── ChatbotApplication.java
    │   ├── chat/      ChatService (pipeline), ChatDtos (request/response JSON)
    │   ├── config/    AiProperties, RateLimitProperties, WebConfig (CORS, clock)
    │   ├── llm/       LlmClient (interface), SpringAiLlmClient (OpenAI), LlmException
    │   ├── memory/    Conversation, ConversationStore, ConversationMemory (window + summary)
    │   ├── prompt/    PromptBuilder (prompt + input-token limit)
    │   ├── rag/       DocumentLoader, VectorStore, RetrievalService
    │   ├── token/     TokenCounter (JTokkit)
    │   ├── usage/     CostCalculator, UsageTracker, BudgetService
    │   └── web/       ChatController, RateLimitFilter, UserIdResolver, GlobalExceptionHandler
    ├── main/resources/
    │   ├── application.yml, application-experiment.yml, application-baseline.yml
    │   ├── knowledge-base/*.txt
    │   └── static/index.html
    └── test/java/com/intern/chatbot/   36 JUnit tests + FakeLlmClient
```
