# Beginner Guide — How My Chatbot Works

Very simple words. Short parts. Read one part, then the next.

**This guide has 2 halves:**
- **Part 0** = my **full journey**, from the first message to the end (what I did, in order, and why).
- **Parts 1–15** = **how the chatbot works** (the ideas behind it).

---

# Part 0: My full journey, from the first message to the end

## Phase 1 — Understanding the task 📄

**What:** I received the assignment files:
- `PROJECT_REQUIREMENTS.md` and the PDF: the rules of the project
- `knowledge-base/`: 9 text files (7 company policies + 2 helper files)
- `API_EXAMPLE.md`, `application-example.yml`, `ARCHITECTURE.txt`: examples

**Why:** The task: build a **Java chatbot** that answers **only from these policy files**, and **controls tokens, cost and speed**.

---

## Phase 2 — Installing the tools 🛠️

I installed 3 programs with the `winget` command in PowerShell:

| Tool | Command | How I checked it |
|---|---|---|
| Java 17 | `winget install Microsoft.OpenJDK.17` | `java -version` → showed **17** |
| Git | `winget install Git.Git` | `git --version` → showed a version |
| IntelliJ | `winget install JetBrains.IntelliJIDEA.Community` | It opened |

**Lesson:** Java is **not an app you open**. It works in the background. IntelliJ and the terminal use it.
**Lesson:** after installing, **close and reopen** PowerShell, so it finds the new program.

---

## Phase 3 — Creating the project in IntelliJ 🏗️

**What I did:**
1. IntelliJ → **New Project** → **Spring Boot** (on the left, under "Generators").
2. Settings:
   - Name: `chatbot`
   - Location: `Desktop\Project\Intern_Chatbot_RAG_Token_Cost_Project`
   - Type: **Maven**, Group: `com.intern`, Java: **17**, Packaging: **Jar**
3. Spring Boot version: **4.2.0** (version 3 was **not offered** any more, so I used 4.2; this is written in the README).
4. Add-ons ("dependencies"): **Spring Web**, **Validation**, **OpenAI**, **Spring Boot Actuator**.
5. Clicked **Create**.

**Problem I saw:** a red error, *"Unable to create injector"*, in IntelliJ's **Sync** panel.
**Fix:** Settings (**Ctrl + Alt + S**) → Maven → **Maven home path** → **Bundled (Maven 3)** → reload. It was only IntelliJ's helper; the project itself was fine.
**How I checked:** `.\mvnw compile` → **BUILD SUCCESS**.

**Then:** I copied the policy files into the project:
`Copy-Item -Recurse ..\knowledge-base src\main\resources\`
**Why:** so the files are **packed inside** the app.

---

## Phase 4 — The "shopping list" and the settings 📝

**`pom.xml`** (the list of libraries):
- Kept **Spring AI** (to talk to OpenAI).
- Added **Bucket4j** (speed limit) and **JTokkit** (token counter).

**`application.yml`** (all the limits and prices, in one place):
- OpenAI model and key, top-5 search, max 4,000 tokens in, 500 out, 1,200 history,
  prices, daily budget, 10 requests per minute.

**Why a settings file?** To change a limit, I change **one number**, not the Java code. And prices must **not** be written in the code (a project rule).

---

## Phase 5 — The OpenAI account, money and key 🔑

1. **Learned:** my **ChatGPT** subscription does **not** work for programs. The **API** is billed separately.
2. Went to **platform.openai.com** → Billing → **Add payment details**:
   - Amount: **$5** (+ $0.90 tax = **$5.90**)
   - **Auto-reload: OFF** (so it never charges my card again by itself)
   - Credits expire after 1 year.
3. **API keys** → **Create new secret key** (name: `chatbot`, expiry: 90 days) → copied it.
4. Saved the key **on my computer**, not in the code:
   `setx OPENAI_API_KEY "sk-..."` → *"SUCCESS: Specified value was saved."*
5. Restarted IntelliJ, then checked:
   `if ($env:OPENAI_API_KEY) { "KEY FOUND" } else { "KEY MISSING" }` → **KEY FOUND**
6. Listed the available models and chose **gpt-4o-mini** (cheap, and its token counts are predictable).

**Why the key is not in the code:** anyone who sees the code would be able to spend my money. A secret belongs in an **environment variable**.

---

## Phase 6 — Writing the code 💻

Claude wrote the code (about 36 files) **into my project**, after first testing it in a separate copy.
The code is split into folders, each with one job: `chat`, `config`, `llm`, `memory`, `prompt`, `rag`, `token`, `usage`, `web` (see the table in Part 6).

**Checked with tests:** `.\mvnw test` → **34 tests passed** (later 36).

---

## Phase 7 — First run, and fixing real bugs 🐛

**Started it:** `.\mvnw spring-boot:run` → *"Started ChatbotApplication"* → opened `localhost:8080`.

**Lesson:** the terminal **never finishes**. The chatbot is a website that **waits** for questions. To stop it: **Ctrl + C** → `Y` → **Enter**.

**Bugs found and fixed:**

| What I saw | Why it happened | Fix |
|---|---|---|
| "227 in + **227 out**" for a 1-sentence answer | Spring AI ignored my model and used a "thinking" model with hidden extra tokens | Tell OpenAI "use gpt-4o-mini" with **every** question → now ~14 out |
| No "Sources" line | The answer was partly "not found", so the code hid all sources | Hide sources only when the **whole** answer is "not found" |
| Big red `favicon.ico` error in the log | The browser asks for a tab icon; my error handler shouted about it | Return a quiet "not found" |
| Fixes didn't work at first | I hadn't **restarted** the chatbot | Ctrl + C → `Y` → start again |

---

## Phase 8 — The experiment 🧪

**Why:** the project asks me to **prove** the money-saving tricks work.

**How:**
1. Started in **optimized** mode: `.\mvnw spring-boot:run "-Dspring-boot.run.profiles=experiment"`
2. Opened a **second terminal** (the **+** button), because the first one is busy running the chatbot.
3. Ran: `powershell -ExecutionPolicy Bypass -File .\experiment\run-experiment.ps1` → **20 / 20 correct**
4. Restarted in **baseline** mode: `"-Dspring-boot.run.profiles=experiment,baseline"`
5. Ran the script again → **20 / 20** + a comparison table in `experiment/comparison.md`

**Result:** **−53% tokens, −50% cost**, same quality (see Part 11).

---

## Phase 9 — The README 📘

**What:** `README.md`: the official project documentation for my mentor.
It has: setup steps, architecture diagram, settings, API examples, how it works, the experiment, tests, security, design decisions.
I also made a **PDF** of it (`README.pdf`, in the parent folder).

---

## Phase 10 — Uploading to GitHub ☁️

1. Made a **GitHub** account (username `mohammed-shoyeb-khan`).
2. Created an **empty** repository: `ai-policy-chatbot`, **Public**, **no** README / .gitignore / license.
3. **Safety check:** searched all files for an OpenAI key → **none found**. `.gitignore` keeps secret files out.
4. In IntelliJ's terminal, one command at a time:

| Command | Simple meaning |
|---|---|
| `git config --global user.name "..."` and `user.email "..."` | Tell Git who I am (once per computer) |
| `git init` | Start Git in this folder |
| `git add .` | Choose all files |
| `git status` | See which files will be uploaded |
| `git commit -m "..."` | Save a snapshot with a label |
| `git branch -M main` | Name the main version "main" |
| `git remote add origin https://github.com/...` | Connect to my GitHub repository |
| `git push -u origin main` | Upload (the first time, it asks me to sign in) |

**Lesson:** the yellow `LF will be replaced by CRLF` warnings are **harmless**.

---

## Phase 11 — Getting ready to go online 🛡️

Before putting it on the internet, 3 safety changes:

| Change | Why |
|---|---|
| **Total daily limit: $0.50** for everyone together | Strangers can't spend more than $0.50 a day of my money |
| Reset button **doesn't** reset budgets | Nobody can cheat the limits |
| Port comes from the hosting site (`PORT`) + real visitor IP | The hosting site chooses the "door number" |
| New file: **`Dockerfile`** | The "recipe" the hosting site uses to build and run my app |

Then: tests → **36 passed** → `git add .` → `git commit` → `git push`.

---

## Phase 12 — Deploying on Render 🚀

1. Signed up at **render.com** with my GitHub account.
2. **+ New** → **Web Service** → chose `ai-policy-chatbot`.
3. Render found the **Dockerfile** by itself (Language: Docker).
4. Instance: **Free**. Region: **Singapore** (closest to India).
5. **Environment variable:** Key = `OPENAI_API_KEY`, Value = my key.
   (I copied it without showing it: `$env:OPENAI_API_KEY | Set-Clipboard`, then Ctrl + V.)
6. **Advanced** → Health Check Path: `/actuator/health`
7. **Deploy web service** → waited → **Live**.

**My public link:** https://ai-policy-chatbot.onrender.com

---

## Phase 13 — The online bug, and the fix 🔧

**What I saw online:** *"Conversation not found"* after every question (but it worked on my laptop).

**Why:** the chatbot recognised people by their **internet address (IP)**. On Render, requests pass through Render's servers, and the IP **changes** each time. So the chatbot thought every question came from a **different person**.

**Fix:** the web page now gives each browser its **own fixed ID** and sends it with every question.
Then: `git push` → Render rebuilt by itself → **Ctrl + Shift + R** in Chrome (to load the new page) → **working**.

**Lesson:** something that works on `localhost` can behave differently online.

---

## Phase 14 — Final checks ✅

All 20 validation questions + memory + empty-message checks → **22 / 22 passed**.

| Check | Result |
|---|---|
| 17 normal questions | All correct, with sources |
| CEO salary, revenue, employee count | "I could not find..." (nothing made up) |
| "And how many can I carry forward?" after the leave question | 5 days (memory works) |
| Empty message | Rejected (HTTP 400) |

Cost of the whole check: **$0.00085**.

---

## Phase 15 — Saving everything 💾

| File | What it is |
|---|---|
| `README.pdf` | The project documentation |
| `Study_Guide.pdf` | Deep explanation + 38 interview questions |
| `How_To_Continue.pdf` | How to open, run, change, upload, and fix problems |
| `Chat_History.pdf` | My whole conversation with Claude |
| `BEGINNER_GUIDE.md` | This file |

The PDFs are in `Desktop\Project\Intern_Chatbot_RAG_Token_Cost_Project\`.
The chat with Claude is **pinned** in the Claude app (Code tab → Pinned).

---

## Phase 16 — Mistakes I made, and what I learned 🎓

| Mistake | What it meant | What to do |
|---|---|---|
| Typed a folder path as a command | The terminal expects **commands**, not paths | Use `cd "folder"` to go to a folder |
| Ran `.\mvnw` in `C:\WINDOWS\system32` | Wrong folder, `mvnw` isn't there | Use **IntelliJ's** terminal (it opens in the right folder) |
| "Port 8080 was already in use" | The chatbot was **already running** | Just open `localhost:8080`, or stop the old one first |
| Old page in Chrome ("Conversation not found") | Chrome kept an **old saved copy** | **Ctrl + Shift + R** |
| Changes didn't show | I didn't **restart** | Ctrl + C → `Y` → start again |
| Thought the terminal was "stuck" | A server **waits** forever | That's normal |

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
