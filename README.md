# Jackaroo Rally

Jackaroo Rally is a single-player JavaFX adaptation of Jackaroo. You compete against three computer-controlled opponents to move all four marbles of your colour into your safe zone. The cards in your hand determine how far you can move and when you can disrupt an opponent. The project follows the German University in Cairo's CSEN 401 Computer Programming Lab specification for Spring 2025. [Game specification](docs/reference-cache/Game%20Description.md)

## Run the game

Install a **JDK 17 or newer** and make sure `java` and `javac` are available in your terminal. From the repository root on Windows, run:

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File ./Jackaroo/play.ps1
```

The first run downloads JavaFX 21 from Maven Central, checks the published checksums, and builds the application. The launcher sets the working directory to the one containing `Cards.csv`. Append `-BuildOnly` to compile without opening a window. On macOS or Linux with PowerShell 7, use `pwsh -NoProfile -File ./Jackaroo/play.ps1`. The launcher supports x64 Windows and x64 or ARM64 macOS and Linux. Linux requires a graphical session with GTK 3.

In VS Code, open the repository root and run **Tasks: Run Task → Run Jackaroo Rally** to build and launch the desktop game.

Enter a name using only letters and numbers, with at least two letters and up to 32 characters. Select **Start match**, then choose a card from the hand at the bottom of the table. Click the marbles you need directly on the board, then use the action button to confirm the play. The match log reports plays, discards, and trap hits, and names whose marbles moved or who lost a card and must skip a turn. Scroll the log to review recent turns.

Press **F11** or **Alt+Enter** to toggle fullscreen. **Settings** is available from both the main menu and the match. Choose **1×**, **2×**, or **4×** game speed. Before playing a card, each CPU waits 3.2, 1.6, or 0.8 seconds, respectively. The same multiplier controls card and marble motion. The **How to play** button opens the same sectioned guide from either screen.

Under **Settings → Deck theme**, choose **Brass Court** for engraved portraits on warm ivory or **Night Observatory** for silver figures and midnight star charts. Preview the Jack, Queen, King, and card back in Settings. The selected theme applies to cards in hand, CPU backs, card flights, and the fire pit, and carries over to new matches in the same session.

![Omar's turn in Jackaroo Rally with the Brass Court deck, compact hand, and red Board Key icons](docs/screenshots/match-table.png)

[View the main menu](docs/screenshots/main-menu.png) · [Preview both themes in Settings](docs/screenshots/deck-settings.png) · [See a Night Observatory card in flight](docs/screenshots/card-flight.png)

## How to play

1. **Set up the board.** Each player starts with four marbles in their home zone and draws four cards from a shared 102-card deck. Each colour has its own base, which is the point where its marbles enter the circular 100-cell track. Eight randomly placed traps occupy ordinary track cells.
2. **Put a marble on the track.** Play an Ace or King without selecting a marble to move one from your home zone to your base. If one of your own marbles already occupies that base, move it first.
3. **Take turns clockwise.** Play one card and select any marbles its action requires. An ordinary card moves one of your marbles forward by its rank. You generally cannot pass one of your own marbles or an opponent protected on their own base. Landing on an eligible opponent sends their marble home. Landing on a trap sends your marble home and relocates the trap.
4. **End the turn.** A successful play or a confirmed discard sends the card to the fire pit. If an action is incomplete or illegal, the table explains what to change and keeps your turn open. Some cards remove a card from an opponent's hand and cause that opponent to skip a turn. At the start of each round, players receive four cards. The fire pit replenishes the deck when needed.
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

### Table controls

| Control | Action |
| --- | --- |
| Click a card or marble again | Deselect that item. Numbered rings show the order of selected marbles. |
| Board | Click a marble on the track or in a safe lane to select it. Click it again to deselect it. |
| Board Key and position tags | The legend uses your seat colour. Match its shapes to bases, safe entries, home trays, safe cells, and trap hits. Hover a cell for its location. Occupied track cells show numbers from 1 to 100. The **Selected marbles** panel lists each choice in order. |
| **Seven split** | Select two of your marbles. Hover over or press **Seven split**, then choose 1–6 steps for the first marble from the horizontal row. The second receives the remainder. |
| **Discard** | Confirm that you want to send the selected card to the fire pit and pass the turn. |
| **Clear** or **Esc** | Clear the selection. Esc also closes a popup. |
| **F** | Use an Ace or King from your hand to field a marble. |
| **Ctrl/⌘ + 1–4** | During the human turn, field a marble for the numbered seat. This course demonstration shortcut bypasses card consumption and keeps the current turn. |

The board shows all home and safe zones, the top card in the fire pit, and a pulse where a trap was triggered. Played cards travel from each seat to the fire pit before the next turn begins. The **Current turn** panel shows the active player's name in their seat colour. The seat list shows each player's hand size and safe-zone progress. CPU cards appear face down until played, when the moving card flips to reveal its face. Marbles animate across the board, and hand cards lift on hover or selection. The full selected card description stays visible above the controls. The winner screen offers a rematch or a return to the main menu. **Sound settings** is reserved in Settings for a future audio feature.

## Architecture

- **Model.** `engine.Game`, `Board`, players, and cards own the rules and match state. The engine builds and tests without JavaFX. The Seven split rolls back if either part is invalid, and the board reports trap hits to the controller.
- **View.** The JavaFX menu and table render the board, hand, and status. Original JavaFX drawing code creates the illustrated decks, track, inlays, and marbles. The shorter hand area gives the square board more room as the layout scales to the desktop window.
- **Controller.** `MatchController` translates mouse and keyboard input into model actions, paces CPU turns, and presents errors and match results. It cancels queued turns when leaving the current match.

Mini Metro and Azul informed route legibility and piece contrast. Balatro informed the speed control and the small motion cues on cards. Its Friends of Jimbo deck customization inspired the option to switch between Rally's original illustrated decks. Rally’s table uses a teal felt texture with brass lines set outside the play area. The turn heading, marbles, bases, safe lanes, home trays, and CPU card backs share the same red, blue, green, and yellow seat colours. Numbered rings track selection order, and coral pulses mark trap hits. [Mini Metro](https://dinopoloclub.com/games/mini-metro/) · [Azul](https://en.boardgamearena.com/gamepanel?game=azul) · [Balatro](https://www.playbalatro.com/) · [Friends of Jimbo trailer](https://www.youtube.com/watch?v=qChMssQkk3M) · [Colour and attention study](https://pubmed.ncbi.nlm.nih.gov/17324089/) · [W3C use of colour](https://www.w3.org/WAI/WCAG22/Understanding/use-of-color.html)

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
var game = new engine.Game("Omar");
game.getPlayers().stream().map(model.player.Player::getName).toList()
game.getPlayers().get(0).getHand().stream().map(model.card.Card::getName).toList()
game.getBoard().getTrack().size() // 100
game.getBoard().getTrack().stream().filter(engine.board.Cell::isTrap).count() // 8
```

Enter `/exit` to leave JShell and `Set-Location ..` in PowerShell to return to the repository root.

## Build and test

The test runner compiles the engine for Java 17. From the **repository root** on Windows, run the supplied JUnit 4 suites and the gameplay regressions, or select one suite.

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
| Live gameplay regressions | 4 |
| **Total** | **706** |

Verified locally on Windows with JDK 25.0.5.1 targeting Java 17. The compiler emits reflection and unchecked-operation warnings from the supplied suites. The desktop verification covers startup, paced CPU turns, ordered marble selection, split movement, trap feedback, invalid-action recovery, victory, and rematch.

**VS Code.** Open the repository root with Java language support and Test Runner for Java installed. Use **Run Test** in the Testing view for a suite or run the **Run all milestone tests** task for the same check as the terminal command. The Java test pre-launch task copies `Cards.csv` to an isolated working directory. On Windows both tasks launch the built-in Windows PowerShell by its absolute system path. If VS Code is still waiting on a fixture task that failed to start, select **Abort**, run **Developer: Reload Window** and retry. For stale `org.junit` import errors, use **Java: Clean Java Language Server Workspace** and let the project reimport. [Project classpath](Jackaroo/.classpath) · [Workspace tasks](.vscode/tasks.json)

If you hear a repeating sound while VS Code waits for a test launch, use **Help: List Signal Sounds** in the Command Palette to preview **Progress**. You can turn off the sound for that signal in your user settings if it matches. [VS Code accessibility signals](https://code.visualstudio.com/docs/configure/accessibility/accessibility#_accessibility-signals)

## Repository layout

```text
.
├── AGENTS.md                 Codex entry point
├── .agents.md                Workspace instructions
├── .vscode/                  Root workspace test configuration
├── docs/
│   ├── documentation-workflow.md  Reusable documentation guide for other projects
│   ├── reference-guide.md    Requirements mapped to code and tests
│   └── reference-cache/      Searchable PDFs, figures and source fingerprints
├── ref/                     Original course references
│   ├── Game Description.pdf
│   ├── CPU.java              Supplied CPU implementation
│   ├── MS1/                  Model specification, CSV, tests and submission guide
│   ├── MS2/                  Engine specification and tests
│   ├── MS3/                  GUI checklist, submission and bonus guides
│   └── Other/                AI policy, prompting guide and local team roster
└── Jackaroo/
    ├── .project, .classpath  Java project and dependencies for Eclipse/JDT
    ├── Cards.csv             Runtime deck
    ├── play.ps1              JavaFX build and launch command
    ├── test.ps1              Command-line build and milestone test runner
    ├── gui/
    │   ├── src/              JavaFX entry point, views, and controller
    │   └── resources/        Table and menu styles
    └── src/
        ├── engine/           Game, turns and game manager interface
        │   └── board/        Board operations, cells and safe zones
        ├── model/            Colours, players, marbles, deck and card classes
        ├── exception/        Selection and action exceptions
        └── test/             Four supplied JUnit suites and live gameplay regressions
```

## Development workflow

1. **Analyze.** Trace the behavior from an engine entry point and locate the matching rule in the cached course material. Compare the live implementation, reference and assigned test before editing.
2. **Plan.** Sequence small changes by dependency. Give each step a concrete result that a contributor can observe or reproduce.
3. **Implement.** Preserve the course package hierarchy, signatures, visibility and exception contracts. Keep rules in the engine and model so a future JavaFX view can use the same operations.
4. **Test and review.** Run the affected suite and the four-suite regression check when behavior or configuration changes. A failure returns the work to planning, followed by the targeted correction and another run. Exercise real CSV-backed play for changes to turns. Inspect the diff and report observed results.
5. **Document.** Update the current features, limitations, commands and reference trail. Changes to the supplied tests require the user's explicit approval. [Workspace instructions](.agents.md)

### Branches and commits

Use `<type>/<short-kebab-case-topic>` for all work branches. Start the branch name directly with its change type. For ordinary commits, use a scoped Conventional Commits subject, `<type>(<scope>): <imperative summary>`. Choose the type by the primary change, use a lowercase scope for the affected area and write the summary without a trailing period. [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

The first commit is named exactly `Initial commit`. Preserve the original root commit when it already has that subject.

Use `Merge <source> into <target>` for a merge commit. For a pull request, include the number as `(#<number>)`. Use the actual branch names and retain the change summary in the commit body. Verify the subject before confirming the merge in GitHub.

| Change | Branch | Commit subject |
| --- | --- | --- |
| Start a repository | `main` | `Initial commit` |
| Bring `main` into a work branch | `docs/gameplay-guide` | `Merge main into docs/gameplay-guide` |
| Merge a pull request into `main` | `docs/reference-workflow` | `Merge docs/reference-workflow into main (#15)` |
| Workspace tooling and guidance | `chore/workspace-overhaul` | `chore(workspace): overhaul the Jackaroo development environment` |
| Gameplay and contributor documentation | `docs/gameplay-guide` | `docs(project): explain gameplay and standardize branch names` |
| Test tooling fix | `fix/windows-test-runner` | `fix(test): run milestone suites with Windows PowerShell` |
| Gameplay feature | `feat/javafx-board` | `feat(ui): add the JavaFX board view` |

Use `feat` for features, `fix` for corrections, `docs` for documentation, `test` for test coverage, `refactor` for structural edits and `chore` for repository maintenance. Add a commit body when the reason or verification needs more detail.

## References

The original course materials live in `ref/`. The reference guide links them to the game and explains the submission and AI-use constraints. The cache includes searchable summaries of the card-action table and both pages of the GUI checklist. The source roster and its conversion stay local. [Original references](ref/) · [Reference guide](docs/reference-guide.md) · [PDF cache and refresh instructions](docs/reference-cache/README.md)

The repository workflow also draws on OpenAI's prompting and instruction-discovery guides. [Codex best practices](https://learn.chatgpt.com/guides/best-practices) · [Custom instructions with AGENTS.md](https://learn.chatgpt.com/docs/agent-configuration/agents-md)

Use the documentation workflow as a standalone handoff for an agent documenting another repository with a root-level `ref/` folder. [Reusable documentation workflow](docs/documentation-workflow.md)

## Credits

- [omarfouad64 (Fo2sh)](https://github.com/omarfouad64)
- [Yehianwer](https://github.com/Yehianwer)
- [youssefrafik1612](https://github.com/youssefrafik1612)
