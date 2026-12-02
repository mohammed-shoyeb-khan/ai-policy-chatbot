# Beginner Guide — How My Chatbot Works

Very simple words. Short parts. Read one part, then the next.

---

## Part 1: What did I build?

I built a **chatbot**.

- A person types a **question**.
- The chatbot gives a **short answer**.
- The answer comes **only from the company's rule files**.
- It also says **which file** the answer came from.

Example:
- **Question:** "How many leave days do I get?"
- **Answer:** "24 working days." **From:** Leave_Policy.txt

---

## Part 2: The company files

There are **7 rule files**: Leave, Travel, Expenses, Work From Home, IT Support, Security, Benefits.

They are in `src/main/resources/knowledge-base/`.

The chatbot **reads these files**. It does **not** use the internet.

---

## Part 3: The "AI brain" (OpenAI)

The chatbot uses an **AI** from a company called **OpenAI**. Its name is **gpt-4o-mini**.

- The AI is very good at **reading** and **writing** sentences.
- But the AI **does not know my company's rules**.
- So we must **give it the right rule** first, then it writes the answer.

---

## Part 4: The AI costs money 💰

The AI is like a **taxi**: the longer the ride, the more you pay.

- The AI counts text in small pieces called **tokens** (1 token ≈ half a word).
- You pay for tokens you **send** to it, and tokens it **writes back**.
- One question ≈ **235 tokens** ≈ **$0.00004** (very, very small).

**My project's big goal:** send the AI **only what it needs**, so I pay **less**.

---

## Part 5: Finding the right rule (the "search")

**Problem:** the person may use **different words** than the file.
- Question says **"holidays"**. File says **"annual leave"**.

**Solution: a "meaning map" 🗺️**
- Every sentence gets a **spot on a map**.
- Sentences with **the same meaning** are placed **close together**.
- "holidays" and "annual leave" → **close**.
- "hotel price" → **far away**.

How the search works:
1. Put the **question** on the map.
2. Find the **5 rule lines closest** to it.
3. Keep only the **good** ones.

The map spot of a sentence is called an **embedding**.
Finding close rules and giving them to the AI is called **RAG** ("find first, then answer").

---

## Part 6: What happens when I click "Send" (the workflow)

Think of it like **sending a letter through an office**:

1. **Door guard** 🚪: "Max 10 questions per minute." Too fast? → "Too many requests, wait."
2. **Money check** 💵: "Did this person spend too much today?" Yes? → "Daily limit reached." The AI is **not** used.
3. **Search** 🔎: find the 5 closest rule lines.
4. **Clean up** 🧹: throw away lines that are **not related** or **repeated**.
5. **Nothing found?** → "I could not find that information." The AI is **not** used (it costs **$0**).
6. **Memory** 🧠: add a **short** version of the chat so far.
7. **Write a letter to the AI** ✉️: "Answer ONLY from these rules. If the answer is not here, say you don't know." + the rules + the memory + the question.
8. **Size check** 📏: the letter must not be too long (max 4,000 tokens).
9. **The AI answers** 🤖 (max 500 tokens).
10. **Count the cost** 🧮: tokens × price.
11. **Write it in the logbook** 📒: who used how much, today.
12. **Show the answer** on the screen, with the file name, tokens and cost.

### Which Java file does each step

| Step | Java file |
|---|---|
| 1. Door guard (speed limit) | `web/RateLimitFilter.java` |
| Receives the question | `web/ChatController.java` |
| Runs all the steps in order | `chat/ChatService.java` |
| 2. Money check | `usage/BudgetService.java` |
| 3–5. Search and clean up | `rag/RetrievalService.java`, `rag/VectorStore.java` |
| Reads the rule files | `rag/DocumentLoader.java` |
| 6. Short memory | `memory/ConversationMemory.java` |
| 7–8. Letter to the AI + size check | `prompt/PromptBuilder.java`, `token/TokenCounter.java` |
| 9. Talks to OpenAI | `llm/SpringAiLlmClient.java` |
| 10. Cost | `usage/CostCalculator.java` |
| 11. Logbook | `usage/UsageTracker.java` |
| Error messages | `web/GlobalExceptionHandler.java` |
| The web page | `src/main/resources/static/index.html` |
| All the limits and prices | `src/main/resources/application.yml` |

---

## Part 7: Why each control exists

| Control | Simple meaning | Why |
|---|---|---|
| **Only answer from the files** | No guessing | So the chatbot never tells lies |
| **Throw away bad and repeated lines** | Send less text | Saves money |
| **Short memory** | Remember the last 5 questions, plus a tiny note about older ones | Remembers the chat, without sending everything again and again |
| **Letter size limit** | Max 4,000 tokens in, 500 out | The cost can never explode |
| **Daily money limit** | Each person: max $0.10 a day. Everyone together: max $0.50 a day | Protects my money |
| **Speed limit** | Max 10 questions a minute | Stops people from spamming it |
| **Usage page** | Shows tokens and money used | So I can see where the money goes |

---

## Part 8: The tools, and why I needed each one

| Tool | Simple meaning | Why |
|---|---|---|
| **Java** | The programming language | The project rules say Java |
| **Spring Boot** | A ready-made "kit" for building web programs in Java | Saves a lot of work |
| **Spring AI** | A helper to talk to OpenAI | Easy connection to the AI |
| **IntelliJ** | The app where the code lives and runs | To open, edit and run the project |
| **Terminal** | A black window where you type commands | To start the chatbot and run tests |
| **Maven (`mvnw`)** | A tool that builds and starts the project | `.\mvnw spring-boot:run` uses it |
| **OpenAI key** | A secret password for the AI | Proves it's me (and my money) |
| **Bucket4j** | A ready-made "speed limit" tool | For the 10-per-minute rule |
| **JTokkit** | A token counter | To count tokens **before** sending |

---

## Part 9: What "localhost:8080" means

- When I run `.\mvnw spring-boot:run`, my **laptop becomes a small website**.
- **localhost** = "this computer".
- **8080** = the "door number" the website uses.
- So `localhost:8080` = "the website running **on my own laptop**".
- Only **I** can open it, and only **while it's running**.
- That's why the terminal **never finishes**: the website is **waiting** for questions.
- **"Port 8080 already in use"** = the website is **already running**. I can't start it twice.

---

## Part 10: Tests ✅

- A **test** is a small program that **checks my code automatically**.
- I have **36 tests**. Command: `.\mvnw test`
- They use a **pretend AI** (not the real one), so they are **free** and **fast**.
- They check: right answers, "not found" answers, speed limit, money limit, memory, size limits.
- They are in `src/test/java/`.

---

## Part 11: The experiment 🧪

My project asked: **"Prove your tricks save money."**

I ran the same **20 questions** in two ways:

| | 🐢 Wasteful way (baseline) | 🚀 Smart way (optimized) |
|---|---|---|
| Rule lines sent | 15 | about 4 |
| Chat memory | everything | short version |
| Tokens per question | 881 | 417 |
| Money per question | $0.000141 | $0.000071 |
| Correct answers | 20 / 20 | 20 / 20 |

**Result:** the smart way uses **half the money**, with the **same good answers**. 🎉

The script and results are in the `experiment/` folder.

---

## Part 12: GitHub and going online 🌍

| Step | Simple meaning |
|---|---|
| **Git** | Saves "snapshots" of my code on my laptop |
| **GitHub** | Keeps my code **online**, so my mentor can see it |
| `git push` | Sends my snapshots to GitHub |
| **Docker** | Packs my app into a **"lunch box"** with everything it needs, so it runs on any computer (`Dockerfile`) |
| **Render** | A website that **runs my lunch box for free**, so anyone can use the chatbot |

My online chatbot: **https://ai-policy-chatbot.onrender.com**
- Works on **any phone or laptop**.
- My laptop **doesn't** need to be on.
- When I `git push`, Render **updates it automatically**.

---

## Part 13: The whole picture in one view

```
ME (Chrome)
   |
   v
CHATBOT PROGRAM (my laptop, or Render online)
   |-- speed limit check
   |-- money limit check
   |-- search the 33 rule lines (meaning map)
   |-- clean up + short memory + size check
   |
   v
OPENAI (the AI writes the answer)
   |
   v
ANSWER + file name + tokens + cost  -->  back to ME
```

---

## Part 14: How to explain it to my mentor (simple)

> "I built a chatbot in Java with Spring Boot. It answers questions **only from the company's policy files**, using **RAG**: first it finds the right policy lines by meaning, then OpenAI writes a short answer from them, with the source file.
>
> To control cost, it sends **only the useful lines**, keeps a **short chat memory**, limits the **size** of what goes in and out, counts **tokens and cost** for every question, has a **daily money limit**, and a **10-per-minute speed limit**.
>
> In my test, the smart mode used **53% fewer tokens** and **50% less money** than the wasteful mode, with **20 out of 20 correct**. It has **36 automatic tests**, it's on **GitHub**, and it's **online** on Render."

---

## Part 15: Quick check (test myself 🙂)

Cover the answers and try:

1. **Why not ask the AI directly?** → It doesn't know our company rules, and it might guess.
2. **What is a token?** → A small piece of a word. The AI charges per token.
3. **What does the "meaning map" do?** → Finds rule lines that **mean** the same as the question, even with different words.
4. **What happens if no rule matches?** → It says "I could not find...", and the AI is not used, so it's free.
5. **Speed limit vs money limit?** → Speed = how **often** (10 a minute). Money = how **much** (per day).
6. **Why does the terminal never finish?** → The chatbot is a website that keeps **waiting** for questions.

---

## How to run it (quick card)

| Step | Do this |
|---|---|
| 1 | Open IntelliJ |
| 2 | Press **Alt + F12** (terminal) |
| 3 | Stop any old copy: `Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue \| ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }` |
| 4 | `.\mvnw spring-boot:run` → wait for **Started ChatbotApplication** |
| 5 | Chrome → `localhost:8080` → **Ctrl + Shift + R** → **New conversation** |
| 6 | Done? **Ctrl + C** → `Y` → **Enter** |

For more detail, see `README.md`, and `Study_Guide.pdf` in the parent folder (38 interview questions with answers).
