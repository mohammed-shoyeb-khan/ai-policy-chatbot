# Knowledge — Tools Explained Simply

Extra explanations of the tools I used, in simple words.

---

# 1. winget

## What is winget?

**winget** is Windows' **"app store" that you use by typing**, instead of clicking.

- Its full name is **Windows Package Manager**.
- It's made by **Microsoft** and comes **built into Windows 10 and 11**, so I don't install it.
- I use it in **PowerShell** (or IntelliJ's terminal).

## Why use it?

**Normal way** to install a program:
1. Open a browser
2. Search for the program
3. Find the right download page (and avoid fake ones)
4. Download the installer
5. Double-click it
6. Click Next → Next → I agree → Next → Finish

**With winget:** type **one command**, and it does all of that:
```powershell
winget install Microsoft.OpenJDK.17
```

- ✅ Faster
- ✅ Downloads from the **official** source
- ✅ The same command works on any Windows computer

## How it works

```
I type a command
      ↓
winget looks up the program in Microsoft's list
      ↓
It downloads the official installer
      ↓
It installs it (sometimes Windows asks "Allow?" → click Yes)
```

## What I used it for in this project

| Command | What it installed |
|---|---|
| `winget install Microsoft.OpenJDK.17` | **Java 17** (runs my chatbot) |
| `winget install Git.Git` | **Git** (uploads code to GitHub) |
| `winget install JetBrains.IntelliJIDEA.Community` | **IntelliJ** (where I write and run the code) |

The part after `install` (like `Microsoft.OpenJDK.17`) is the program's **ID**, its exact name in winget's list.

## Useful winget commands

| Command | What it does | Example |
|---|---|---|
| `winget search NAME` | **Find** a program and its ID | `winget search java` |
| `winget install ID` | **Install** a program | `winget install Git.Git` |
| `winget list` | **Show** programs on my computer | `winget list` |
| `winget upgrade` | Show programs that have **updates** | `winget upgrade` |
| `winget upgrade ID` | **Update** one program | `winget upgrade Git.Git` |
| `winget uninstall ID` | **Remove** a program | `winget uninstall Git.Git` |

## Good to know

- **After installing, close and reopen the terminal.** Otherwise it doesn't "see" the new program yet.
- **The first time**, winget may ask me to **agree to terms**. Type `Y` and press **Enter**.
- **"winget is not recognized"?** Update **App Installer** from the **Microsoft Store**.
- **Search first** if I'm not sure of the ID: `winget search intellij`.

## Say it simply (interview)

> "winget is Windows' command-line package manager. Instead of downloading installers from websites, I installed Java 17, Git and IntelliJ with one command each, from official sources."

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
