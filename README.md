# Jackaroo

Jackaroo is a Java implementation of the single-player board and card game specified for the German University in Cairo's CSEN 401 Computer Programming Lab, Spring 2025. One human competes against three CPU players. Each player starts with four marbles at home and a hand of four cards. An Ace or King can put a marble on its base. From there, the player must negotiate a 100-cell track and move all four marbles into their own safe zone to win.

## Project status

| Area | Current implementation |
| --- | --- |
| Game setup | `new Game(playerName)` assigns four colours, creates the board, loads the CSV deck and deals the opening hands. |
| Board and cards | The engine models track, base, entry and safe cells, eight relocating traps, fielding, movement, swapping, destruction and saving. The deck contains 102 cards by frequency, including Burner and Saver. |
| Players and turns | The model includes human card and marble selection, randomized CPU actions, a fire pit, redealing and a win check. The human turn has the two known issues below. |
| Player interface | Milestone 3 specifies a JavaFX application. The repository currently exposes the engine through Java and the tests. There is no playable application launcher. |

**Known gameplay limitation.** The human player's validation compares card display names against a hard-coded list. All 15 names in the shipped deck fall outside that list. For example, a dealt Nine raises an invalid-card-type error before its marble selection is checked. There is a second issue after a successful human action: playing an Ace constructed with an accepted name fields the marble, but clears the selection too early. Ending the turn leaves the Ace in hand and adds `null` to the fire pit. Both behaviors were reproduced independently of the milestone suites. [Player](Jackaroo/src/model/player/Player.java) · [Game](Jackaroo/src/engine/Game.java) · [MS2 §§2.5 and 2.7](docs/reference-cache/MS2/Milestone%202%20Description.md)

## Build and test

Use a JDK 17 or later with `java` and `javac` on the path. The test runner compiles for Java 17. From the **repository root** on Windows, use the built-in Windows PowerShell 5.1. The first command runs all four supplied JUnit 4 suites and the second selects one.

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ./Jackaroo/test.ps1
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ./Jackaroo/test.ps1 -Suite Milestone2PrivateTests
```

On macOS or Linux with PowerShell installed, use `pwsh -NoProfile -File ./Jackaroo/test.ps1`.

On the first run, the script downloads JUnit 4.13.2 and Hamcrest Core 1.3 from Maven Central, verifies their SHA-256 checksums and caches them under `Jackaroo/build/milestones/`. Subsequent runs reuse those jars. Each suite gets its own JVM and working copy of `Cards.csv`. Some tests overwrite that file, so the choice of working directory matters. [Test runner](Jackaroo/test.ps1)

| Supplied suite | Passed |
| --- | ---: |
| Milestone 1 public | 252 |
| Milestone 1 private | 122 |
| Milestone 2 public | 222 |
| Milestone 2 private | 106 |
| **Total** | **702** |

Verified locally on Windows with JDK 25.0.5.1 targeting Java 17. The installed VS Code Java language server also imported the project and reported zero errors across all four test files. The compiler emitted warnings about reflection and unchecked operations in the supplied test sources.

**VS Code.** Open the repository root with Java language support and Test Runner for Java installed. Use **Run Test** in the Testing view for a suite or run the **Run all milestone tests** task for the same check as the terminal command. The Java test pre-launch task copies `Cards.csv` to an isolated working directory. On Windows both tasks launch the built-in Windows PowerShell by its absolute system path. If VS Code is still waiting on a fixture task that failed to start, select **Abort**, run **Developer: Reload Window** and retry. For stale `org.junit` import errors, use **Java: Clean Java Language Server Workspace** and let the project reimport. [Project classpath](Jackaroo/.classpath) · [Workspace tasks](.vscode/tasks.json)

If you hear a repeating sound while VS Code waits for a test launch, use **Help: List Signal Sounds** in the Command Palette to preview **Progress**. You can turn off the sound for that signal in your user settings if it matches. [VS Code accessibility signals](https://code.visualstudio.com/docs/configure/accessibility/accessibility#_accessibility-signals)

### Inspect the engine

To try the public API, put the JDK's `jshell` on the path and run the following in PowerShell from the repository root. The game opens `Cards.csv` relative to the process working directory.

```powershell
Set-Location Jackaroo
New-Item -ItemType Directory -Force build/engine | Out-Null
$sources = Get-ChildItem src/engine, src/model, src/exception -Recurse -Filter *.java
javac --release 17 -encoding UTF-8 -d build/engine $sources.FullName
jshell --class-path build/engine
```

```java
var game = new engine.Game("Nour");
game.getPlayers().size()          // 4
game.getBoard().getTrack().size() // 100
```

Enter `/exit` to leave JShell and `Set-Location ..` to return to the repository root.

## Repository layout

```text
.
├── AGENTS.md                 Codex entry point
├── .agents.md                Workspace instructions
├── .vscode/                  Root workspace test configuration
├── docs/
│   ├── reference-guide.md    Requirements mapped to code and tests
│   └── reference-cache/      Searchable PDFs, figures and source fingerprints
└── Jackaroo/
    ├── .project, .classpath  Java project and dependencies for Eclipse/JDT
    ├── Cards.csv             Runtime deck
    ├── test.ps1              Command-line build and milestone test runner
    ├── src/
    │   ├── engine/           Game, turns and game manager interface
    │   │   └── board/        Board operations, cells and safe zones
    │   ├── model/            Colours, players, marbles, deck and card classes
    │   ├── exception/        Selection and action exceptions
    │   └── test/             Four active JUnit 4 suites
    └── ref/
        ├── Game Description.pdf
        ├── CPU.java          Supplied CPU implementation
        ├── MS1/              Model specification, CSV, tests and submission guide
        ├── MS2/              Engine specification and tests
        ├── MS3/              GUI checklist, submission and bonus guides
        └── Other/            AI policy, prompting guide and local team roster
```

## Development workflow

1. **Analyze.** Trace the behavior from an engine entry point and locate the matching rule in the cached course material. Compare the live implementation, reference and assigned test before editing.
2. **Plan.** Sequence small changes by dependency. Give each step a concrete result that a contributor can observe or reproduce.
3. **Implement.** Preserve the course package hierarchy, signatures, visibility and exception contracts. Keep rules in the engine and model so a future JavaFX view can use the same operations.
4. **Test and review.** Run the affected suite and the four-suite regression check when behavior or configuration changes. A failure returns the work to planning, followed by the targeted correction and another run. Exercise real CSV-backed play for changes to turns. Inspect the diff and report observed results.
5. **Document.** Update the current features, limitations, commands and reference trail. Changes to the supplied tests require the user's explicit approval. [Workspace instructions](.agents.md)

### Branches and commits

Use `<type>/<short-kebab-case-topic>` for work branches and prefix Codex-created branches with `codex/`. Use a scoped Conventional Commits subject, `<type>(<scope>): <imperative summary>`. Choose the type by the primary change, use a lowercase scope for the affected area and write the summary without a trailing period. Apply the same format to every new commit. [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

| Change | Codex branch | Commit subject |
| --- | --- | --- |
| Workspace tooling and guidance | `codex/chore/workspace-overhaul` | `chore(workspace): overhaul the Jackaroo development environment` |
| Test tooling fix | `codex/fix/windows-test-runner` | `fix(test): run milestone suites with Windows PowerShell` |
| Gameplay feature | `codex/feat/javafx-board` | `feat(ui): add the JavaFX board view` |

Use `feat` for features, `fix` for corrections, `docs` for documentation, `test` for test coverage, `refactor` for structural edits and `chore` for repository maintenance. Add a commit body when the reason or verification needs more detail.

## References

The reference guide links each part of the game to the course materials and explains the submission and AI-use constraints. The cache includes searchable summaries of the card-action table and both pages of the GUI checklist. The source roster and its conversion stay local. [Reference guide](docs/reference-guide.md) · [PDF cache and refresh instructions](docs/reference-cache/README.md)

The repository workflow also draws on OpenAI's prompting and instruction-discovery guides. [Codex best practices](https://learn.chatgpt.com/guides/best-practices) · [Custom instructions with AGENTS.md](https://learn.chatgpt.com/docs/agent-configuration/agents-md)
