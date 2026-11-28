# Jackaroo

Jackaroo is a card-driven marble race in Java. You play against three computer-controlled opponents and race to move all four marbles of your colour into your safe zone. The cards in your hand determine how far you can move and when you can disrupt an opponent. This single-player variant follows the rules from the German University in Cairo's CSEN 401 Computer Programming Lab, Spring 2025. [Game specification](docs/reference-cache/Game%20Description.md)

## How to play

1. **Set up the board.** Each player starts with four marbles in their home zone and draws four cards from a shared 102-card deck. Each colour has its own base, which is the point where its marbles enter the circular 100-cell track. Eight randomly placed traps occupy ordinary track cells.
2. **Put a marble on the track.** Play an Ace or King without selecting a marble to move one from your home zone to your base. If one of your own marbles already occupies that base, move it first.
3. **Take turns clockwise.** Play one card and select any marbles its action requires. An ordinary card moves one of your marbles forward by its rank. You generally cannot pass one of your own marbles or an opponent protected on their own base. Landing on an eligible opponent sends their marble home. Landing on a trap sends your marble home and relocates the trap.
4. **End the turn.** Played and discarded cards go to the fire pit. If a chosen action is invalid, the card is discarded and play proceeds. Some cards remove a card from an opponent's hand and cause that opponent to skip a turn. At the start of each round, players receive four cards. The fire pit replenishes the deck when needed.
5. **Finish in your safe zone.** Its entry is two track cells before your base. You need an exact move to reach an available safe cell. Marbles in the safe zone are protected from opponents and cannot return to the track. The first player to fill all four of their safe cells wins. [Board and movement rules](docs/reference-cache/Game%20Description.md)

### Special cards

| Card | Effect |
| --- | --- |
| Ace or King | Field a marble from home, or move one already in play. Ace moves one space. King moves thirteen and can capture marbles along its path, subject to its special movement rules. |
| Four or Five | Four moves one of your own marbles backward four spaces. Five can move a friendly or opposing marble on the track forward five spaces. |
| Seven or Jack | Seven can split seven steps between two of your marbles. Jack can swap one of your marbles with an eligible opponent. Both also have an ordinary forward move. |
| Ten or Queen | Ten discards a random card from the next player. Queen does the same to a random opponent. The affected opponent skips a turn. Either card can also be used for its ordinary forward move. |
| Burner or Saver | Burner sends an eligible opposing marble home. Saver sends one of your track marbles to a random empty cell in your safe zone. |

The course specification includes the full card table and the exceptions for blocked paths, bases and safe-zone entries. [Card actions](docs/reference-cache/Game%20Description.md#figure-4-text)

## Project status

You can compile the Java engine, start a game in JShell and inspect its state. A playable launcher and fixes to the human turn lifecycle are pending.

| Area | Current implementation |
| --- | --- |
| Game setup | `new Game(playerName)` assigns four colours, creates the board, loads the CSV deck and deals the opening hands. |
| Board and cards | The engine models track, base, entry and safe cells, eight relocating traps, fielding, movement, swapping, destruction and saving. The deck contains 102 cards by frequency, including Burner and Saver. |
| Players and turns | The model includes human card and marble selection, randomized CPU actions, a fire pit, redealing and a win check. The human turn has the two known issues below. |
| Player interface | Milestone 3 specifies a JavaFX application. The repository currently exposes the engine through Java and the tests. There is no playable application launcher. |

**Known gameplay limitation.** The human player's validation compares card display names against a hard-coded list. All 15 names in the shipped deck fall outside that list. For example, a dealt Nine raises an invalid-card-type error before its marble selection is checked. There is a second issue after a successful human action: playing an Ace constructed with an accepted name fields the marble, but clears the selection too early. Ending the turn leaves the Ace in hand and adds `null` to the fire pit. Both behaviors were reproduced independently of the milestone suites. [Player](Jackaroo/src/model/player/Player.java) · [Game](Jackaroo/src/engine/Game.java) · [MS2 §§2.5 and 2.7](docs/reference-cache/MS2/Milestone%202%20Description.md)

## Inspect the engine

From the repository root, use PowerShell with JDK 17 or later on your path. Run JShell from the nested `Jackaroo` directory, where the engine can find `Cards.csv`. This command compiles the engine and model without the JUnit suites.

```powershell
Set-Location Jackaroo
New-Item -ItemType Directory -Force build/engine | Out-Null
$sources = Get-ChildItem src/engine, src/model, src/exception -Recurse -Filter *.java
javac --release 17 -encoding UTF-8 -d build/engine $sources.FullName
jshell --class-path build/engine
```

At the JShell prompt, create a match and inspect the players, your starting hand and the board. Colours, cards and trap locations are randomized at setup.

```java
var game = new engine.Game("Nour");
game.getPlayers().stream().map(model.player.Player::getName).toList()
game.getPlayers().get(0).getHand().stream().map(model.card.Card::getName).toList()
game.getBoard().getTrack().size() // 100
game.getBoard().getTrack().stream().filter(engine.board.Cell::isTrap).count() // 8
```

Enter `/exit` to leave JShell and `Set-Location ..` in PowerShell to return to the repository root.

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

Use `<type>/<short-kebab-case-topic>` for all work branches. Start the branch name directly with its change type. Use a scoped Conventional Commits subject, `<type>(<scope>): <imperative summary>`. Choose the type by the primary change, use a lowercase scope for the affected area and write the summary without a trailing period. Apply the same format to every new commit. [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

| Change | Branch | Commit subject |
| --- | --- | --- |
| Workspace tooling and guidance | `chore/workspace-overhaul` | `chore(workspace): overhaul the Jackaroo development environment` |
| Gameplay and contributor documentation | `docs/gameplay-guide` | `docs(project): explain gameplay and standardize branch names` |
| Test tooling fix | `fix/windows-test-runner` | `fix(test): run milestone suites with Windows PowerShell` |
| Gameplay feature | `feat/javafx-board` | `feat(ui): add the JavaFX board view` |

Use `feat` for features, `fix` for corrections, `docs` for documentation, `test` for test coverage, `refactor` for structural edits and `chore` for repository maintenance. Add a commit body when the reason or verification needs more detail.

## References

The reference guide links each part of the game to the course materials and explains the submission and AI-use constraints. The cache includes searchable summaries of the card-action table and both pages of the GUI checklist. The source roster and its conversion stay local. [Reference guide](docs/reference-guide.md) · [PDF cache and refresh instructions](docs/reference-cache/README.md)

The repository workflow also draws on OpenAI's prompting and instruction-discovery guides. [Codex best practices](https://learn.chatgpt.com/guides/best-practices) · [Custom instructions with AGENTS.md](https://learn.chatgpt.com/docs/agent-configuration/agents-md)
