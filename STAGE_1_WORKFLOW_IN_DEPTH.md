# Stage 1 Workflow — In Depth (Set Up)

**Stage 1** of my project workflow, explained **in depth**, **in the order I actually did it**.
Each tool: **what** it is, **why** I need it, **how** I use it, mistakes I made, and what to say in an interview.

> This file covers **only Stage 1 (Set up)**. Each later stage gets its own file.

---

## 🗺️ The 6 stages of my workflow

```
 1. SET UP  ◄── this file      2. BUILD               3. RUN & USE          4. CHECK
 ─────────                     ───────                ───────────           ───────
 Terminal                      IntelliJ               mvnw (Maven)          JUnit tests
 winget                        Spring Boot            localhost:8080        experiment script
 Java 17                       pom.xml                Chrome
 IntelliJ                      application.yml        OpenAI (AI brain)
 OpenAI key                    Spring AI, Bucket4j,
                               JTokkit

 5. SAVE & SHARE               6. GO ONLINE
 ──────────────                ───────────
 Git                           Dockerfile
 GitHub                        Render
                               (env variable = key)
```

---

# STAGE 1: SET UP (done once)

**Goal of Stage 1:** prepare my computer, so I can build and run the chatbot.

| # | Tool | In one line | Done when |
|---|---|---|---|
| 1 | **Terminal** (inside IntelliJ) | Where I type commands | Alt + F12 shows `PS C:\...\chatbot>` |
| 2 | **winget** | Installs programs with one command | `winget install ...` finishes |
| 3 | **Java 17** | The "cook" that runs my code | `java -version` shows **17** |
| 4 | **IntelliJ IDEA** | Where my project lives | The `chatbot` project opens |
| 5 | **OpenAI account + API key** | Lets my chatbot use the AI | `KEY OK` / `KEY FOUND` |

# 1. Terminal (inside IntelliJ)

## 1. What is a terminal? ⌨️

Normally I use the computer by **clicking** (buttons, icons, menus).

A **terminal** is a different way: I **type** what I want, and press **Enter**.

| Clicking | Typing in a terminal |
|---|---|
| Double-click an app to open it | Type a command, press Enter |
| Only works if someone made a button | Works for things that have **no button** |

**Why I need it:** starting the chatbot, running tests and uploading to GitHub have **no buttons**. I must type them:
- `.\mvnw spring-boot:run` → start the chatbot
- `.\mvnw test` → run the tests
- `git push` → upload to GitHub

## 2. What is PowerShell? 🗣️

The terminal understands a **language**. On Windows, that language is called **PowerShell**.

Simple example: the terminal is the **phone** 📞, and PowerShell is the **language I speak** on the phone.

**How do I know it's PowerShell?** Every line starts with **`PS`** (**P**ower**S**hell).

## 3. Reading the line in my terminal 🔎

My terminal shows this line:

```
PS C:\Users\rkpav\Desktop\Project\Intern_Chatbot_RAG_Token_Cost_Project\chatbot>
```

It has 3 parts:

| Part | Meaning |
|---|---|
| `PS` | "I am PowerShell." |
| `C:\Users\...\chatbot` | "**I am standing in this folder.**" |
| `>` | "I'm ready. Type your command." |

## 4. The most important idea: "the folder I am standing in" 📂

The terminal is always **"standing" inside one folder**, like a person standing **inside one room** of a house.

When I type `.\mvnw spring-boot:run`:
- `.\` means **"in the folder where I am standing"**
- `mvnw` is a file that lives **only** in my `chatbot` folder

| Where the terminal is standing | What happens with `.\mvnw spring-boot:run` |
|---|---|
| `...\chatbot>` ✅ | It finds `mvnw` → **the chatbot starts** |
| `C:\WINDOWS\system32>` ❌ | `mvnw` isn't in that room → **"not recognized"** |

🏠 It's like asking someone to *"switch on the lamp **in this room**"* while they're standing in the **kitchen**, and the lamp is in the **bedroom**.

**To "walk" to the right folder** (only needed in a separate PowerShell window):
```powershell
cd "C:\Users\rkpav\Desktop\Project\Intern_Chatbot_RAG_Token_Cost_Project\chatbot"
```

## 5. Why I use IntelliJ's terminal 🪟

**It's the same PowerShell.** The only difference is **where it starts standing**, and convenience:

| | IntelliJ's terminal ✅ | PowerShell from the Start menu |
|---|---|---|
| How to open | **Alt + F12** inside IntelliJ | Windows key → type "PowerShell" |
| Starts standing in | **My `chatbot` folder** | Somewhere else (like `C:\WINDOWS\system32`) |
| `.\mvnw spring-boot:run` | **Works right away** | "not recognized" until I `cd` |
| Code + terminal in one window | ✅ | ❌ |
| Second terminal | Click **+** | New window + `cd` again |
| Runs as | Normal user (safer) | Sometimes **Administrator** |

That's exactly what happened to me once:
```
PS C:\WINDOWS\system32> .\mvnw spring-boot:run
.\mvnw : The term '.\mvnw' is not recognized...
```
The terminal was standing in the **wrong room**.

A separate PowerShell window is **not wrong**, I just have to `cd` to the chatbot folder first.

## 6. Why I sometimes need TWO terminals 📞📞

When I start the chatbot, that terminal becomes **busy**: it keeps running the chatbot and **can't take new commands**. (That's also why it "never finishes".)

To do something else **at the same time** (run the experiment, `git status`...), I open a **second terminal**:

1. At the top of the terminal area there's a tab called **Local**.
2. Click the **+** next to it.
3. A new tab opens (**Local (2)**), also standing in my `chatbot` folder.

```
Terminal   [ Local ]  [ Local (2) ]  +
              │            │
              │            └── 2nd terminal: free for other commands
              └── 1st terminal: busy running the chatbot
```

**To stop the chatbot:** click in its terminal → **Ctrl + C** → type `Y` → **Enter**.

## 7. If someone asks me in an interview 🎤

**"Why did you use IntelliJ's terminal instead of PowerShell?"**

> **"Actually, it *is* PowerShell. IntelliJ's terminal runs PowerShell inside the IDE. I used it because it opens directly in my project folder, so commands like `mvnw spring-boot:run` work right away, and my code and terminal stay in one window. Once I ran `mvnw` from a normal PowerShell window that was in `system32` and got 'not recognized', which is how I learned the difference."**

Tips: start with *"it **is** PowerShell"*; don't say a separate window is wrong, say IntelliJ's is more convenient.

## Summary in 5 lines

1. **Terminal** = a place where I **type** commands instead of clicking.
2. **PowerShell** = the **language** the Windows terminal speaks (lines start with `PS`).
3. The terminal is always **standing in a folder**, and commands work **in that folder**.
4. **IntelliJ's terminal** (Alt + F12) **starts in my chatbot folder**, so my commands work right away.
5. A running chatbot keeps its terminal **busy**, so I click **+** for a **second** terminal.

---

# 2. winget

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

# 3. Java 17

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

# 4. IntelliJ IDEA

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

# 5. OpenAI account + API key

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

---

# ✅ Stage 1 checklist

| # | Check | Command / action | Expected |
|---|---|---|---|
| 1 | Terminal is in the project folder | **Alt + F12** in IntelliJ | `PS C:\...\chatbot>` |
| 2 | Java is installed | `java -version` | `openjdk version "17...."` |
| 3 | Git is installed | `git --version` | `git version 2....` |
| 4 | IntelliJ opens the project | Open IntelliJ | `src`, `pom.xml` on the left |
| 5 | OpenAI key is saved | `if ($env:OPENAI_API_KEY.Length -gt 20) { "KEY OK" } else { "KEY BROKEN" }` | `KEY OK` |
| 6 | OpenAI has credit | `platform.openai.com` → Settings → Billing | A balance above $0 |

**All 6 ✅ → Stage 1 is done → next: Stage 2 (Build).**
