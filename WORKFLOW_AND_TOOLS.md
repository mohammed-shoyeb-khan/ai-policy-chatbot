# Workflow and Tools — WHY, WHAT, HOW

Every tool in my project, in the order I use them.

For each tool:
- **WHY** → what problem it solves
- **WHAT** → what it is, in one sentence
- **HOW** → what I actually do with it

# 🗺️ The whole workflow in one picture

```
 1. SET UP          2. BUILD             3. RUN & USE          4. CHECK
 ─────────          ───────              ───────────           ───────
 Terminal           IntelliJ             mvnw (Maven)          JUnit tests
 winget             Spring Boot          localhost:8080        experiment script
 Java 17            pom.xml              Chrome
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

# STAGE 1: SET UP (done once)

## 🔧 Terminal (inside IntelliJ)
- **WHY:** some jobs have no buttons; you must type commands (start the chatbot, run tests, upload to GitHub).
- **WHAT:** a text window where I type commands. I use the terminal **built into IntelliJ**. It runs **PowerShell** (Windows' command language), which is why every line starts with `PS`:
  `PS C:\...\chatbot>`
- **HOW:** in IntelliJ, press **Alt + F12**. Type a command and press **Enter**.
- **Why IntelliJ's terminal and not a separate PowerShell window?** It **opens in my project folder automatically**, so commands like `.\mvnw spring-boot:run` just work. A separate window (from the Start menu) opens somewhere else (for example `C:\WINDOWS\system32`), and then `mvnw` is "not recognized".
- **Need two at once?** Click **+** next to the **Local** tab: one terminal runs the chatbot, the other runs commands.

## 📦 winget
- **WHY:** installing programs by hand (website → download → click Next...) is slow.
- **WHAT:** Windows' built-in "app store" for the terminal.
- **HOW:** `winget install Microsoft.OpenJDK.17` (and the same for Git and IntelliJ).

## ☕ Java 17
- **WHY:** the project rules say "Java 17 or newer", and the code is written in Java.
- **WHAT:** the language **and** the engine that runs Java programs.
- **HOW:** I never "open" it. Check it with `java -version`.

## 💡 IntelliJ IDEA
- **WHY:** I need one place to see, edit and run all my project files.
- **WHAT:** a code editor plus tools (an "IDE").
- **HOW:** open the `chatbot` project. Files are on the left, the terminal at the bottom (**Alt + F12**), the preview icon shows `.md` files nicely.

## 🔑 OpenAI account + API key
- **WHY:** the chatbot needs an AI to write answers, and to understand meaning (embeddings).
- **WHAT:** a paid service. The **key** is a secret password that proves "this is me, charge my account".
- **HOW:** `platform.openai.com` → add $5 (auto-reload **off**) → create a key → save it with `setx OPENAI_API_KEY "PASTE-YOUR-REAL-KEY-HERE"` → restart IntelliJ.
- ⚠️ **Never put the key in the code.** Anyone who sees it could spend my money.
- ⚠️ **Replace the placeholder.** `PASTE-YOUR-REAL-KEY-HERE` (or `sk-...`) is only an example. If I type it literally, my real key is overwritten and the chatbot fails with "AI service error".

---

# STAGE 2: BUILD (the project itself)

## 🌱 Spring Boot
- **WHY:** building a web server from zero in Java would take weeks.
- **WHAT:** a ready-made "kit" for Java web apps: web server, settings, errors, JSON, and more.
- **HOW:** IntelliJ → New Project → **Spring Boot**. Version **4.2.0** (3.x wasn't offered).

## 📋 pom.xml (and Maven)
- **WHY:** my project uses code written by others (libraries). Something must download them, in the right versions.
- **WHAT:** the **shopping list** of libraries. Maven reads it and downloads everything.
- **HOW:** I rarely touch it. It lists: Spring Web, Validation, Actuator, Spring AI, Bucket4j, JTokkit, test tools.

## ⚙️ application.yml
- **WHY:** limits and prices change. I shouldn't have to change Java code for that, and prices **must not** be in the code (project rule).
- **WHAT:** the **settings page** of the chatbot.
- **HOW:** open `src/main/resources/application.yml`, change a number (for example `requests-per-minute: 10`), save, and restart.

## 🤝 Spring AI
- **WHY:** talking to OpenAI by hand needs a lot of code.
- **WHAT:** a Spring helper that connects to OpenAI's chat and embedding models.
- **HOW:** used inside `SpringAiLlmClient.java`. It reads the key and model names from `application.yml`.

## 🧠 gpt-4o-mini (the chat model)
- **WHY:** something must **write** the final answer in good English.
- **WHAT:** OpenAI's cheap, fast AI model.
- **HOW:** it gets "rules + policy lines + short memory + question", and writes 1 to 3 sentences.
- **The rules it follows:** only use facts from the policy lines; for yes/no questions ("Can I ...?") answer **yes or no + the real limit**; if the answer isn't there, say *"I could not find that information..."*.
  - Example: *"Can I work from home three days every week?"* → *"No, ... up to 2 working days per week..."*

## 🗺️ text-embedding-3-small (the embedding model)
- **WHY:** the search must understand **meaning**, not just exact words ("holidays" = "leave").
- **WHAT:** turns text into a list of numbers, a spot on a "meaning map".
- **HOW:** all 33 policy lines are mapped once; each question is mapped, then the 5 closest lines are picked.

## 🚦 Bucket4j
- **WHY:** stop one person from sending hundreds of questions (spam = cost).
- **WHAT:** a ready-made speed-limit tool ("token bucket").
- **HOW:** each person gets 10 "coins" per minute. Each question uses 1. No coins → **HTTP 429** "Too many requests".

## 🔢 JTokkit
- **WHY:** to stop a message from being too big, I must count tokens **before** sending it.
- **WHAT:** a token counter that counts the same way OpenAI does.
- **HOW:** used in `TokenCounter.java` to keep the input under 4,000 tokens.

## ❤️ Actuator
- **WHY:** someone (like Render) needs to ask "is the app alive?"
- **WHAT:** a built-in health page.
- **HOW:** `/actuator/health` → `{"status":"UP"}`.

---

# STAGE 3: RUN & USE

## ▶️ mvnw (Maven wrapper)
- **WHY:** to build and start the project with **one command**, without installing Maven.
- **WHAT:** a small script inside my project that runs Maven for me.
- **HOW:**

| Command | What it does |
|---|---|
| `.\mvnw spring-boot:run` | Build + **start** the chatbot |
| `.\mvnw test` | Run the 36 tests |
| `.\mvnw compile` | Only check that the code builds |

⚠️ Always run it **in the chatbot folder** (IntelliJ's terminal does this automatically).

## 🌐 localhost:8080 + Chrome
- **WHY:** I need a way to **talk** to the running chatbot.
- **WHAT:** `localhost` = "this computer", `8080` = the "door number". The chatbot serves a web page there.
- **HOW:** open `localhost:8080` in Chrome → **Ctrl + Shift + R** → **New conversation** → ask.
- The terminal **never finishes** while it runs. Stop it with **Ctrl + C** → `Y` → **Enter**.

---

# STAGE 4: CHECK

## ✅ JUnit tests
- **WHY:** after every change, I must know quickly that nothing broke, without paying for the AI.
- **WHAT:** 36 small programs that check the code automatically, using a **pretend AI**.
- **HOW:** `.\mvnw test` → expect **Tests run: 36, Failures: 0** and **BUILD SUCCESS**.

## 🧪 Experiment script
- **WHY:** the project asks me to **prove** the savings with numbers.
- **WHAT:** a script that asks the 20 questions in 2 modes and compares tokens and cost.
- **HOW:** start in experiment mode → in a **second** terminal run `powershell -ExecutionPolicy Bypass -File .\experiment\run-experiment.ps1` → switch to baseline → run again → read `experiment/comparison.md`.
- **Latest result:** optimized uses **51% fewer tokens** and **48% less cost**, with **20 / 20 correct** in both modes.
- **Re-run it** whenever I change the AI rules or limits, so the README numbers stay true.

---

# STAGE 5: SAVE & SHARE

## 📸 Git
- **WHY:** save versions of my work, see what changed, and go back if something breaks.
- **WHAT:** a "snapshot" tool for code.
- **HOW:**

| Command | Meaning |
|---|---|
| `git add .` | Choose all changed files |
| `git commit -m "label"` | Take a snapshot (on my laptop) |
| `git push` | Send it to GitHub |
| `git status` | See what changed |

What `git status` tells me:

| It says | Meaning |
|---|---|
| `nothing to commit, working tree clean` | ✅ Everything is uploaded |
| Red file names | I have changes → `git add .` → `git commit` → `git push` |
| `Your branch is ahead of 'origin/main'` | I committed but didn't push → `git push` |

## ☁️ GitHub
- **WHY:** my mentor needs to see my code, and Render needs to download it.
- **WHAT:** a website that stores Git projects online.
- **HOW:** `github.com/mohammed-shoyeb-khan/ai-policy-chatbot`. It updates every time I `git push`.

## 🙈 .gitignore
- **WHY:** some files must **never** be uploaded (secrets, build junk).
- **WHAT:** a list of files Git skips.
- **HOW:** already set up. I don't need to touch it.

---

# STAGE 6: GO ONLINE

## 🐳 Dockerfile (Docker)
- **WHY:** my app must run on **someone else's** computer (Render), exactly like on mine.
- **WHAT:** a **recipe** that packs my app and Java into a "lunch box" (container).
- **HOW:** I don't run it myself. Render reads the recipe and builds the box.

## 🚀 Render
- **WHY:** so anyone can use the chatbot from any device, without my laptop being on.
- **WHAT:** a free website that runs my app 24/7 (it sleeps when nobody uses it).
- **HOW:** set up once (Web Service + `OPENAI_API_KEY` + health check). After that, **every `git push` updates the site automatically** (5 to 10 minutes).
- **If the live site still behaves the old way after ~10 minutes:** `dashboard.render.com` → **My project** → **ai-policy-chatbot** → **Manual Deploy** → **Deploy latest commit** → wait for **Live**.
- **How I know which version is live:** the **Deploys** page shows the commit message and code (e.g. `a1b6fb9`) next to **Live**.
- The free plan **sleeps** after ~15 minutes without visitors; the first visit then takes about 1 minute.

## 🔐 Environment variable
- **WHY:** the app needs the key, but the key must not be in the code or on GitHub.
- **WHAT:** a setting stored **outside** the code, in the computer or in Render.
- **HOW:** locally with `setx OPENAI_API_KEY "..."`; online in Render's **Environment** page.
- **Lost or broke the key on my laptop?** Render still has it:
  1. Render → **ai-policy-chatbot** → **Environment** → 👁 next to `OPENAI_API_KEY` → copy it.
  2. IntelliJ terminal: `setx OPENAI_API_KEY "PASTE-YOUR-REAL-KEY-HERE"` (paste the real key between the quotes).
  3. Restart IntelliJ, then check: `if ($env:OPENAI_API_KEY.Length -gt 20) { "KEY OK" } else { "KEY BROKEN" }`

---

# 🔁 My everyday workflow (most important)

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
| 10 | Check the live site | Chrome | Open `ai-policy-chatbot.onrender.com` → **New conversation** → ask a test question. Still old? Render → **Manual Deploy** |

---

# 🔍 Deep dive: tools explained in more detail


# 1. winget

## 1. The problem winget solves 🤔

To install a program the **normal way**, I have to:

1. Open a browser
2. Search *"download Java 17"*
3. Find the **real** website (and avoid fake or unsafe ones)
4. Click **Download**
5. Open the downloaded file
6. Click **Next → I agree → Next → Install → Finish**

That's **6 steps, for every program**, and it's easy to download the wrong or a fake one.

## 2. What winget is 📦

Think of my **phone**: to install an app, I open the **Play Store**, search, and tap **Install**. Done.

**winget is the "Play Store" for Windows, but I type instead of tap.**

- Full name: **Windows Package Manager**
- Made by **Microsoft**
- **Already inside Windows 10 and 11**, so I don't install it

## 3. How I use it ⌨️

I type **one line** in the terminal:

```powershell
winget install Microsoft.OpenJDK.17
```

The line has 3 parts:

| Part | Meaning |
|---|---|
| `winget` | "Hey, Windows app store..." |
| `install` | "...please install..." |
| `Microsoft.OpenJDK.17` | "...this exact program" (its **ID**, like its official name tag) |

## 4. What happens after I press Enter ⚙️

```
1. winget searches Microsoft's official list for "Microsoft.OpenJDK.17"
          ↓
2. It downloads the installer from the OFFICIAL source
          ↓
3. It installs it by itself (no clicking Next, Next, Next)
          ↓
4. Done ✅  (Windows may ask "Allow changes?" → click Yes)
```

**6 steps by hand became 1 line.**

## 5. What I installed with it in this project

| I typed | What it installed | Why I needed it |
|---|---|---|
| `winget install Microsoft.OpenJDK.17` | **Java 17** | Runs my chatbot |
| `winget install Git.Git` | **Git** | Uploads my code to GitHub |
| `winget install JetBrains.IntelliJIDEA.Community` | **IntelliJ** | Where I open and run the project |

## 6. One important thing after installing ⚠️

**Close the terminal and open it again.**

Why? The terminal only "learns" about new programs when it **starts**. That's why `java -version` only worked **after** I reopened PowerShell.

## 7. Why it's better (3 reasons)

| | By hand | winget |
|---|---|---|
| Steps | ~6 | **1 line** |
| Safe source? | I must find the real website | ✅ **Always official** |
| Same on another computer? | I repeat all the clicks | ✅ **Same command** works everywhere |

## 8. Other useful winget commands

| Command | What it does | Example |
|---|---|---|
| `winget search NAME` | **Find** a program and its ID | `winget search java` |
| `winget install ID` | **Install** a program | `winget install Git.Git` |
| `winget list` | **Show** programs on my computer | `winget list` |
| `winget upgrade` | Show programs that have **updates** | `winget upgrade` |
| `winget upgrade ID` | **Update** one program | `winget upgrade Git.Git` |
| `winget uninstall ID` | **Remove** a program | `winget uninstall Git.Git` |

**Good to know:**
- **The first time**, winget may ask me to **agree to terms**. Type `Y` and press **Enter**.
- **"winget is not recognized"?** Update **App Installer** from the **Microsoft Store**.
- **Not sure of the ID?** Search first: `winget search intellij`.

## 9. If someone asks me in an interview 🎤

> **"winget is Windows' built-in package manager, like an app store you use from the terminal. Instead of downloading installers from websites, I installed Java 17, Git and IntelliJ with one command each, for example `winget install Microsoft.OpenJDK.17`. It's faster, it always uses the official source, and the same commands work on any Windows computer."**

## Summary in 3 lines

1. **winget = an app store I type into.**
2. **`winget install <name>`** installs a program in one line, from the official source.
3. **After installing, reopen the terminal.**

---

# 2. Java 17

## The simple version (3 ideas)

### 1️⃣ What is Java?

My chatbot is made of **code**, like a **recipe** 📝.

**Java** is the **cook** 👨‍🍳 that reads the recipe and **makes the food** (runs my chatbot).

No Java → nobody can "cook" my code → the chatbot **can't run**.

### 2️⃣ Why can't I see Java?

Java has **no window and no icon**. It works **hidden, in the background**.

When I type:
```powershell
.\mvnw spring-boot:run
```
Java **wakes up by itself** and starts my chatbot.

Like a **car engine** 🚗: I don't open the engine, I just turn the key.

### 3️⃣ What does "17" mean?

Java has **versions**, like **Android 13, 14, 15** on phones.

My project rules said **"Java 17 or newer"**, so I installed **Java 17**. It's a **long-term support (LTS)** version: it gets updates and security fixes for many years.

| Question | Answer |
|---|---|
| What is Java? | The "cook" that runs my chatbot's code |
| Why can't I see it? | It works in the background |
| What is 17? | The version my project needs |
| How to check? | `java -version` → shows 17 |

---

## A bit more detail

### Java is two things

| | What it is | Simple example |
|---|---|---|
| **The language** | The words and rules I write code with (`ChatService.java`, ...) | Like **English** for writing a recipe |
| **The engine** (the JVM) | The program that **reads and runs** that code | Like the **chef** who cooks the recipe |

### How to check it's installed

```powershell
java -version
```
I see something like `openjdk version "17.0.21"`:
- `openjdk` = a free, official Java (mine is from Microsoft)
- `17` = the main version ✅ (`.0.21` = small updates)

`'java' is not recognized` → Java isn't installed, or I need to reopen the terminal.

### How Java works in my project

```
1. I WRITE (the language)      ChatService.java, RetrievalService.java, ...
          ↓
2. JAVA TRANSLATES (compile)   .java files  →  .class files
          ↓
3. MAVEN PACKS IT              everything  →  chatbot-0.0.1-SNAPSHOT.jar
          ↓
4. JAVA RUNS IT (the engine)   the chatbot starts on localhost:8080
```
`.\mvnw spring-boot:run` does all 4 steps automatically.

### Where "17" appears in my project

| File | Line | Meaning |
|---|---|---|
| `pom.xml` | `<java.version>17</java.version>` | Build this project for Java 17 |
| `Dockerfile` | `FROM eclipse-temurin:17-jdk` | Render uses Java 17 to **build** the app |
| `Dockerfile` | `FROM eclipse-temurin:17-jre` | Render uses Java 17 to **run** the app |

**JDK vs JRE:**
- **JDK** (Java Development Kit) = engine **+ translator**, needed to **build** code. I installed this one.
- **JRE** (Java Runtime Environment) = **engine only**, enough to **run** a finished app. Render uses it online because it's smaller.

### How I installed it

```powershell
winget install Microsoft.OpenJDK.17
```
Then I **closed and reopened** the terminal, and checked with `java -version`.

## If someone asks me in an interview 🎤

> **"Java is both the language my chatbot is written in and the engine, the JVM, that runs it. I used Java 17 because it's a long-term-support version and the project required 17 or newer. I installed OpenJDK 17 with winget and checked it with `java -version`. When I run `mvnw spring-boot:run`, Maven uses Java to compile my code and start the app. Online, Render uses a Java 17 runtime image from my Dockerfile."**

## Summary in 4 lines

1. **Java = a language (to write code) + an engine (to run it).**
2. **17** = the version; long-term support, and the project required it.
3. I **never open** Java. Maven and IntelliJ use it in the background.
4. Check it with **`java -version`** → should show **17**.

---

# 3. IntelliJ IDEA

## What is IntelliJ IDEA?

**IntelliJ IDEA** is the **program where my project lives**. I open it to **see**, **change** and **run** my code.

Simple example:
- **Microsoft Word** is the program for writing **letters**.
- **IntelliJ** is the program for writing **code**.

But IntelliJ does **much more** than Word, so it's called an **IDE**.

## What does "IDE" mean?

**IDE = Integrated Development Environment.** In simple words: **"many developer tools in one window."**

| Without an IDE | With IntelliJ |
|---|---|
| Notepad to write code | ✅ A smart editor (colours, help, errors in red) |
| A separate window to see files | ✅ All files on the left |
| A separate black window for commands | ✅ A terminal at the bottom |
| A separate program to run the app | ✅ Run buttons at the top |
| A separate program for Git | ✅ Git built in (it shows my branch, **main**) |

**Everything in one place**, which is why it's called **"integrated"**.

## Why do I need it?

My project has **many files** (about 40) in **many folders**. I need **one place** to:
1. **See** all the files
2. **Open and change** them
3. **Run** commands (start the chatbot, run tests, upload to GitHub)
4. **Read** guides nicely (`README.md`, `BEGINNER_GUIDE.md`)

## The parts of the IntelliJ window

```
┌──────────────────────────────────────────────────────────────┐
│  TOP BAR:  chatbot ▾   main ▾        ChatbotApplication ▶    │
├───────────────────┬──────────────────────────────────────────┤
│                   │  TABS: pom.xml | application.yml |       │
│  PROJECT PANEL    │        README.md | WORKFLOW_AND_TOOLS.md │
│  (left side)      │                                          │
│                   │  EDITOR (middle)                         │
│  src              │  the file I opened                       │
│  pom.xml          │                                          │
│  README.md ...    │                                          │
├───────────────────┴──────────────────────────────────────────┤
│  TERMINAL (bottom):  PS C:\...\chatbot>                      │
└──────────────────────────────────────────────────────────────┘
```

| Part | Where | What it's for |
|---|---|---|
| **Project panel** | Left | The list of all my files and folders. **Double-click** a file to open it. |
| **Editor** | Middle | Shows the open file. I read and change code here. |
| **Tabs** | Top of the editor | Each open file has a tab. Click to switch; **✕** to close. |
| **Terminal** | Bottom | The black box where I type commands like `.\mvnw spring-boot:run`. |
| **Top bar** | Top | Project name (**chatbot**), Git branch (**main**), run buttons ▶. |
| **Preview icons** | Top right of a `.md` file | Switch between plain text and the nice formatted view. |

## How I use it in this project

| I want to... | I do this |
|---|---|
| Open my project | Open IntelliJ (it reopens **chatbot** by itself), or **File → Open** → `chatbot` folder |
| See a file | **Double-click** it on the left |
| Open the terminal | **Alt + F12** |
| Start the chatbot | In the terminal: `.\mvnw spring-boot:run` |
| Change a setting | Open `application.yml` → change → **Ctrl + S** |
| Read a guide nicely | Open the `.md` file → click the **preview** icon |
| Search for a file | **Ctrl + Shift + N** → type the name |
| Upload to GitHub | In the terminal: `git add .` → `git commit -m "..."` → `git push` |

## Useful shortcuts

| Keys | What they do |
|---|---|
| **Alt + F12** | Open / close the terminal |
| **Ctrl + S** | Save the file |
| **Ctrl + Shift + N** | Find a file by name |
| **Ctrl + F** | Search inside the open file |
| **Esc** | Close a search bar or popup |
| **Ctrl + Z** | Undo a change |
| **Alt + 1** | Show / hide the project panel |

## Things I can ignore (for now)

- The **"Trial"** button at the top: IntelliJ's paid features. I don't need them.
- The **AI Chat / AI Assistant** panel: JetBrains' own AI, not Claude. I don't need it.
- The **yellow ⚠️ warnings** in files: tips only, not errors.
- A **grey highlight** in the preview: just a selection on screen. Close and reopen the tab to clear it.

## Say it simply (interview)

> "I used IntelliJ IDEA as my IDE. It's where I open the Spring Boot project, edit the code and settings, run the app and tests from the built-in terminal, and use Git to push to GitHub, all in one window."

---

# 4. OpenAI account + API key

## 1️⃣ WHAT is it?

There are **3 words** here:

| Word | Simple meaning | Example |
|---|---|---|
| **OpenAI** | The company that makes the AI (the same company as ChatGPT) | 🏢 A restaurant |
| **API** | A way for **my program** (not me) to talk to their AI | 🚪 The kitchen's back door, for delivery apps |
| **API key** | A **secret password** that tells OpenAI *"this request is from me, charge my account"* | 🔑 My personal delivery-app login |

So: **an OpenAI account + API key = permission for my chatbot to use OpenAI's AI, paid from my account.**

## 2️⃣ WHY do I need it?

My chatbot needs AI for **2 jobs**, done by **2 models** (a model = one AI "brain"):

| Job | Model | What it does |
|---|---|---|
| 🗺️ **Understand meaning** (the searcher) | `text-embedding-3-small` | Turns text into numbers, a spot on the "meaning map", so "holidays" finds "annual leave" |
| ✍️ **Write the answer** (the writer) | `gpt-4o-mini` | Turns the policy line into a nice sentence: *"Eligible employees receive 24 working days..."* |

**Why two models?** Each is good at **one job**: the searcher is very cheap and fast at comparing meaning; the writer is good at writing sentences.
🏪 Like a shop: one person **finds** the item on the shelf, another **packs** it nicely for me.

My laptop **can't do these jobs by itself**. These AI models live on **OpenAI's computers**, so my chatbot **sends a request** to OpenAI for every question, and the **key** proves it's allowed.

```
Question: "How many holidays do I get?"
      │
      ▼
① text-embedding-3-small  (the SEARCHER 🗺️)
   turns the question into numbers → finds the closest policy line:
   "Annual Leave: 24 working days..."
      │
      ▼
② gpt-4o-mini  (the WRITER ✍️)
   gets: rules + that policy line + the question
   writes: "Eligible employees receive 24 working days of annual leave..."
      │
      ▼
Answer shown to the user  (+ source + tokens + cost)

Both calls go to OpenAI through the API, with my API key 🔑
💰 a tiny amount is taken from my $5 each time
```

In my code, **`SpringAiLlmClient.java`** does the talking to OpenAI, with the help of **Spring AI**.

## 3️⃣ HOW did I set it up?

| Step | What I did | Why |
|---|---|---|
| 1 | Logged in at `platform.openai.com` with my ChatGPT email | That's the **API** website, separate from chatgpt.com |
| 2 | Added **$5** (+ tax = $5.90) | The API is **pay-per-use**. ChatGPT Plus does **not** cover it |
| 3 | Turned **auto-reload OFF** | So OpenAI can **never** charge my card again by itself |
| 4 | **API keys** → **Create new secret key** → copied it | My chatbot's "password" |
| 5 | Saved it on my laptop: `setx OPENAI_API_KEY "my-real-key"` | So the chatbot can find it, **outside** the code |
| 6 | Restarted IntelliJ | IntelliJ only reads new settings when it starts |
| 7 | Added the same key in **Render → Environment** | So the **online** chatbot can use it too |

**How does the chatbot find the key?** In `application.yml`:
```yaml
api-key: ${OPENAI_API_KEY}
```
This means: *"Don't write the key here. Read it from the computer's setting called `OPENAI_API_KEY`."*

## 4️⃣ Keeping it safe ⚠️

### Rule 1: never put the key in the code
My code is **public** on GitHub. If the key were in a file, **anyone in the world** could copy it and **spend my money**. That's why it's stored **outside** the code, in an "environment variable" (a setting on my computer, and on Render).

### Rule 2: replace the example text
In the guides I see:
```powershell
setx OPENAI_API_KEY "PASTE-YOUR-REAL-KEY-HERE"
```
`PASTE-YOUR-REAL-KEY-HERE` is only an **example**. If I type it **exactly like that**, my real key gets **replaced by those words**, and the chatbot breaks with **"AI service error"**.
(This happened once: the key became `sk-...`. I fixed it by copying the real key back from Render → Environment.)

### Other safety I already have ✅

| Protection | How it protects me |
|---|---|
| **Prepaid $5** + auto-reload **OFF** | The most I can ever lose is the $5 |
| Daily limit **$0.10 per user** | One person can't spend much |
| Daily limit **$0.50 for everyone** | Strangers online can't spend much |
| **Key expires** (90 days) | An old leaked key stops working by itself |

## 💰 How much does it cost?

| | Cost |
|---|---|
| One question | about **$0.00005** (much less than 1 paisa) |
| All 20 test questions | about **$0.0015** |
| My $5 | Enough for **about 100,000 questions** |

## 🎤 If someone asks me in an interview

> **"The chatbot uses two OpenAI models: gpt-4o-mini to write the answers, and text-embedding-3-small for the meaning-based search. My program talks to them through OpenAI's API, using an API key. The key is never in the code: it's read from the `OPENAI_API_KEY` environment variable, set on my laptop with `setx` and in Render's settings online. I used $5 of prepaid credit with auto-reload off, and the app has daily cost limits, so the spending is always capped."**

**In my own simple words:**
> *"I use two AI models from OpenAI. One finds the right policy line by meaning, and the other writes the answer. My Java app sends them requests through the OpenAI API, with a secret key that's stored outside the code."*

### Follow-up questions they might ask

**Q: "Why gpt-4o-mini and not a bigger model?"**
> "It's cheap and fast, and good enough for short answers from policy text. It also has no hidden 'thinking' tokens, so my token and cost numbers are exact."

**Q: "What is an embedding?"**
> "A list of numbers that represents the meaning of a text. Texts with similar meaning get similar numbers, so I can find the right policy line by comparing numbers."

**Q: "Where is the API key stored?"**
> "Not in the code. It's in an environment variable called `OPENAI_API_KEY`: on my laptop with `setx`, and in Render's settings online. The code reads it with `${OPENAI_API_KEY}` in `application.yml`."

**Q: "What happens if OpenAI is down?"**
> "The chatbot returns a clear error, HTTP 502 'AI service error', instead of crashing."

**Q: "How much does one question cost?"**
> "About $0.00005. Each answer shows its token count and estimated cost, and there are daily limits per user and for the whole service."

## Summary in 4 lines

1. **OpenAI** makes the AI. The **API** lets my program use it. The **key** is the secret password.
2. **Why:** the chatbot needs AI to **understand meaning** (search) and to **write answers**.
3. **How:** $5 credit → create a key → save it with `setx` (and in Render) → restart IntelliJ.
4. **Safety:** never put the key in code, type the **real** key (not the example), and costs are capped.
