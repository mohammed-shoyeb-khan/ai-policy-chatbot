# Knowledge — Tools Explained Simply

Extra explanations of the tools I used, in simple words.

---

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

# 2. IntelliJ IDEA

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
