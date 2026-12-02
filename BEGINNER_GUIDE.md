# Beginner Guide — How My Chatbot Works

Very simple words. Short parts. Read one part, then the next.

**This guide has 3 sections:**
- **Part 0** = my **full journey**, from the first message to the end (what I did, in order, and why).
- **Parts 1–15** = **how the chatbot works** (the ideas behind it).
- **Part 16** = **every tool**: WHY it's needed, WHAT it is, HOW I use it, plus my everyday workflow.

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
   `setx OPENAI_API_KEY "PASTE-YOUR-REAL-KEY-HERE"` → *"SUCCESS: Specified value was saved."*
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

**Result:** **−51% tokens, −48% cost**, same quality (see Part 11). (Re-run after the WFH fix in Phase 14.)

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

**Then I re-checked the requirement's 4 example questions** and found one mistake:
*"Can I work from home three days every week?"* was answered *"I could not find..."*.
The policy says **2** days, so the strict "not found" rule made the AI refuse.

| Step | What I did |
|---|---|
| Fix | Added one rule for the AI: *for yes/no questions, answer yes or no and state the real limit* |
| Test | All 20 questions + the 4 examples again with the real AI → all correct |
| Online | `git push`, then Render → **Manual Deploy** (the automatic deploy hadn't switched to the new version) |
| Result | *"No, eligible employees may work from home up to 2 working days per week..."* ✅ |
| Experiment | Re-run, because the new rule adds ~31 tokens to every question → **−51% tokens, −48% cost**, 20/20 in both modes |

**Lesson:** test with the **exact** example questions from the requirements, and always check the online version after deploying.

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
- One question ≈ **265 tokens** ≈ **$0.00005** (very, very small).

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
| Tokens per question | 911 | 448 |
| Money per question | $0.000145 | $0.000076 |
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
> In my test, the smart mode used **51% fewer tokens** and **48% less money** than the wasteful mode, with **20 out of 20 correct**. It has **36 automatic tests**, it's on **GitHub**, and it's **online** on Render."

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

# Part 16: Every tool — WHY, WHAT, HOW

For each tool:
- **WHY** → what problem it solves
- **WHAT** → what it is, in one sentence
- **HOW** → what I actually do with it

## 🗺️ The whole workflow in one picture

```
 1. SET UP          2. BUILD             3. RUN & USE          4. CHECK
 ─────────          ───────              ───────────           ───────
 winget             IntelliJ             mvnw (Maven)          JUnit tests
 Java 17            Spring Boot          localhost:8080        experiment script
 Git                pom.xml              Chrome
 IntelliJ           application.yml      OpenAI (AI brain)
 OpenAI key         Spring AI, Bucket4j,
                    JTokkit

 5. SAVE & SHARE    6. GO ONLINE
 ──────────────     ───────────
 Git                Dockerfile
 GitHub             Render
                    (env variable = key)
```

**The daily loop:** edit code → `mvnw` run → try in Chrome → `mvnw test` → `git push` → Render updates the online site.

---

## STAGE 1: SET UP (done once)

### 🔧 Terminal (inside IntelliJ)
- **WHY:** some jobs have no buttons; you must type commands (start the chatbot, run tests, upload to GitHub).
- **WHAT:** a text window where I type commands. I use the terminal **built into IntelliJ**. It runs **PowerShell** (Windows' command language), which is why every line starts with `PS`:
  `PS C:\...\chatbot>`
- **HOW:** in IntelliJ, press **Alt + F12**. Type a command and press **Enter**.
- **Why IntelliJ's terminal and not a separate PowerShell window?** It **opens in my project folder automatically**, so commands like `.\mvnw spring-boot:run` just work. A separate window (from the Start menu) opens somewhere else (for example `C:\WINDOWS\system32`), and then `mvnw` is "not recognized".
- **Need two at once?** Click **+** next to the **Local** tab: one terminal runs the chatbot, the other runs commands.

### 📦 winget
- **WHY:** installing programs by hand (website → download → click Next...) is slow.
- **WHAT:** Windows' built-in "app store" for the terminal.
- **HOW:** `winget install Microsoft.OpenJDK.17` (and the same for Git and IntelliJ).

### ☕ Java 17
- **WHY:** the project rules say "Java 17 or newer", and the code is written in Java.
- **WHAT:** the language **and** the engine that runs Java programs.
- **HOW:** I never "open" it. Check it with `java -version`.

### 💡 IntelliJ IDEA
- **WHY:** I need one place to see, edit and run all my project files.
- **WHAT:** a code editor plus tools (an "IDE").
- **HOW:** open the `chatbot` project. Files are on the left, the terminal at the bottom (**Alt + F12**), the preview icon shows `.md` files nicely.

### 🔑 OpenAI account + API key
- **WHY:** the chatbot needs an AI to write answers, and to understand meaning (embeddings).
- **WHAT:** a paid service. The **key** is a secret password that proves "this is me, charge my account".
- **HOW:** `platform.openai.com` → add $5 (auto-reload **off**) → create a key → save it with `setx OPENAI_API_KEY "PASTE-YOUR-REAL-KEY-HERE"` → restart IntelliJ.
- ⚠️ **Never put the key in the code.** Anyone who sees it could spend my money.

---

## STAGE 2: BUILD (the project itself)

### 🌱 Spring Boot
- **WHY:** building a web server from zero in Java would take weeks.
- **WHAT:** a ready-made "kit" for Java web apps: web server, settings, errors, JSON, and more.
- **HOW:** IntelliJ → New Project → **Spring Boot**. Version **4.2.0** (3.x wasn't offered).

### 📋 pom.xml (and Maven)
- **WHY:** my project uses code written by others (libraries). Something must download them, in the right versions.
- **WHAT:** the **shopping list** of libraries. Maven reads it and downloads everything.
- **HOW:** I rarely touch it. It lists: Spring Web, Validation, Actuator, Spring AI, Bucket4j, JTokkit, test tools.

### ⚙️ application.yml
- **WHY:** limits and prices change. I shouldn't have to change Java code for that, and prices **must not** be in the code (project rule).
- **WHAT:** the **settings page** of the chatbot.
- **HOW:** open `src/main/resources/application.yml`, change a number (for example `requests-per-minute: 10`), save, and restart.

### 🤝 Spring AI
- **WHY:** talking to OpenAI by hand needs a lot of code.
- **WHAT:** a Spring helper that connects to OpenAI's chat and embedding models.
- **HOW:** used inside `SpringAiLlmClient.java`. It reads the key and model names from `application.yml`.

### 🧠 gpt-4o-mini (the chat model)
- **WHY:** something must **write** the final answer in good English.
- **WHAT:** OpenAI's cheap, fast AI model.
- **HOW:** it gets "rules + policy lines + short memory + question", and writes 1 to 3 sentences.

### 🗺️ text-embedding-3-small (the embedding model)
- **WHY:** the search must understand **meaning**, not just exact words ("holidays" = "leave").
- **WHAT:** turns text into a list of numbers, a spot on a "meaning map".
- **HOW:** all 33 policy lines are mapped once; each question is mapped, then the 5 closest lines are picked.

### 🚦 Bucket4j
- **WHY:** stop one person from sending hundreds of questions (spam = cost).
- **WHAT:** a ready-made speed-limit tool ("token bucket").
- **HOW:** each person gets 10 "coins" per minute. Each question uses 1. No coins → **HTTP 429** "Too many requests".

### 🔢 JTokkit
- **WHY:** to stop a message from being too big, I must count tokens **before** sending it.
- **WHAT:** a token counter that counts the same way OpenAI does.
- **HOW:** used in `TokenCounter.java` to keep the input under 4,000 tokens.

### ❤️ Actuator
- **WHY:** someone (like Render) needs to ask "is the app alive?"
- **WHAT:** a built-in health page.
- **HOW:** `/actuator/health` → `{"status":"UP"}`.

---

## STAGE 3: RUN & USE

### ▶️ mvnw (Maven wrapper)
- **WHY:** to build and start the project with **one command**, without installing Maven.
- **WHAT:** a small script inside my project that runs Maven for me.
- **HOW:**

| Command | What it does |
|---|---|
| `.\mvnw spring-boot:run` | Build + **start** the chatbot |
| `.\mvnw test` | Run the 36 tests |
| `.\mvnw compile` | Only check that the code builds |

⚠️ Always run it **in the chatbot folder** (IntelliJ's terminal does this automatically).

### 🌐 localhost:8080 + Chrome
- **WHY:** I need a way to **talk** to the running chatbot.
- **WHAT:** `localhost` = "this computer", `8080` = the "door number". The chatbot serves a web page there.
- **HOW:** open `localhost:8080` in Chrome → **Ctrl + Shift + R** → **New conversation** → ask.
- The terminal **never finishes** while it runs. Stop it with **Ctrl + C** → `Y` → **Enter**.

---

## STAGE 4: CHECK

### ✅ JUnit tests
- **WHY:** after every change, I must know quickly that nothing broke, without paying for the AI.
- **WHAT:** 36 small programs that check the code automatically, using a **pretend AI**.
- **HOW:** `.\mvnw test` → expect **Tests run: 36, Failures: 0** and **BUILD SUCCESS**.

### 🧪 Experiment script
- **WHY:** the project asks me to **prove** the savings with numbers.
- **WHAT:** a script that asks the 20 questions in 2 modes and compares tokens and cost.
- **HOW:** start in experiment mode → in a **second** terminal run `powershell -ExecutionPolicy Bypass -File .\experiment\run-experiment.ps1` → switch to baseline → run again → read `experiment/comparison.md`.

---

## STAGE 5: SAVE & SHARE

### 📸 Git
- **WHY:** save versions of my work, see what changed, and go back if something breaks.
- **WHAT:** a "snapshot" tool for code.
- **HOW:**

| Command | Meaning |
|---|---|
| `git add .` | Choose all changed files |
| `git commit -m "label"` | Take a snapshot (on my laptop) |
| `git push` | Send it to GitHub |
| `git status` | See what changed |

### ☁️ GitHub
- **WHY:** my mentor needs to see my code, and Render needs to download it.
- **WHAT:** a website that stores Git projects online.
- **HOW:** `github.com/mohammed-shoyeb-khan/ai-policy-chatbot`. It updates every time I `git push`.

### 🙈 .gitignore
- **WHY:** some files must **never** be uploaded (secrets, build junk).
- **WHAT:** a list of files Git skips.
- **HOW:** already set up. I don't need to touch it.

---

## STAGE 6: GO ONLINE

### 🐳 Dockerfile (Docker)
- **WHY:** my app must run on **someone else's** computer (Render), exactly like on mine.
- **WHAT:** a **recipe** that packs my app and Java into a "lunch box" (container).
- **HOW:** I don't run it myself. Render reads the recipe and builds the box.

### 🚀 Render
- **WHY:** so anyone can use the chatbot from any device, without my laptop being on.
- **WHAT:** a free website that runs my app 24/7 (it sleeps when nobody uses it).
- **HOW:** set up once (Web Service + `OPENAI_API_KEY` + health check). After that, **every `git push` updates the site automatically** (5 to 10 minutes).

### 🔐 Environment variable
- **WHY:** the app needs the key, but the key must not be in the code or on GitHub.
- **WHAT:** a setting stored **outside** the code, in the computer or in Render.
- **HOW:** locally with `setx OPENAI_API_KEY "..."`; online in Render's **Environment** page.

---

## 🔁 My everyday workflow (most important)

| # | Step | Tool | Command or action |
|---|---|---|---|
| 1 | Open the project | IntelliJ | Open the `chatbot` folder |
| 2 | Open the terminal | IntelliJ | **Alt + F12** |
| 3 | Change something | IntelliJ | Edit a file → **Ctrl + S** |
| 4 | Start the chatbot | Maven | `.\mvnw spring-boot:run` |
| 5 | Try it | Chrome | `localhost:8080` → **Ctrl + Shift + R** |
| 6 | Stop it | Terminal | **Ctrl + C** → `Y` → **Enter** |
| 7 | Check nothing broke | JUnit | `.\mvnw test` |
| 8 | Save + upload | Git, GitHub | `git add .` → `git commit -m "..."` → `git push` |
| 9 | Online update | Render | Automatic. Wait for **Live**, then **Ctrl + Shift + R** |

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
