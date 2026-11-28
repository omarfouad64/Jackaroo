# Reading the Jackaroo specifications

The German University in Cairo CSEN 401 Computer Programming Lab material describes the Spring 2025 single-player variant. Use the game description for the rules, MS1 for the Java model, MS2 for how actions change that model and MS3 for what a player must see and control. The [cache manifest](reference-cache/README.md) maps each original PDF to its searchable copy and source fingerprint.

## From a rule to its implementation

| Question | Start here | Follow into the implementation |
| --- | --- | --- |
| Where can this marble move? | Game Description §§2, 5.1–5.5, then MS2 §2.2 | `Board` validates the path across track and safe cells. `BoardManager` exposes moves to cards. |
| What does this card do with zero, one or two marbles? | Game Description §5.7, Figure 4, then MS2 §2.3 | `Card` and its standard or wild subclasses validate the selection and perform the action. |
| How does a turn affect the hand, board and fire pit? | Game Description §§4, 5.6, 6 and MS2 §§2.4–2.7 | Trace `Game` → `Player.play()` or `CPU.play()` → card action → `Game.endPlayerTurn()`. |
| What must keep its exact Java name or access level? | MS1 §§1–5, MS2 §1 and the relevant class section | Check the active package, method signature, field type, access modifier, constructor and corresponding reflection assertions. |
| What belongs on screen? | MS3 §§1–2 and both embedded checklist images | Trace a control from the JavaFX view to `MatchController` and the model. The controller refreshes the board, seats, hand and match log from the engine after each action. |

## Rules to carry across milestones

- Each of four players owns four marbles. Bases lie 25 cells apart on a circular 100-cell track. Each player's safe-zone entry is two track cells before their base. Home, base and safe zone are distinct locations. Only normal track cells can be traps. Eight traps are placed at setup and a triggered trap relocates.
- Ace and King can field a home marble onto its base. Ordinary movement must respect own-marble blocking, occupied entries, protected bases, path blockage and exact distance into the safe zone. Four moves backward. Five can move an opponent on the track. King has explicit path-destruction exceptions. Preserve the base protections when handling those exceptions.
- Jack can swap with an eligible opponent. Seven can split seven forward steps between two of the player's marbles, with a first distance from one to six. Ten targets the next opponent for a random discard, Queen a random opponent. Their alternate movement actions still apply. Burner sends an eligible opponent home. Saver moves an eligible friendly marble to a random empty safe cell.
- Four cards per hand, clockwise turns and the fire pit tie together card removal, skipped turns, redeals and deck refill. Filling all four safe cells of one colour ends the game. Test a real hand-to-fire-pit transition when changing any of these operations. [Game description](reference-cache/Game%20Description.md) · [MS2 engine contract](reference-cache/MS2/Milestone%202%20Description.md)

## Java and data contracts

- MS1 defines the package hierarchy, private fields, specified accessors, enums, managers, inheritance, exceptions and setup. MS2 adds behavior, preserving signatures and visibility. Validate actions before committing a mutation and use the supplied exception hierarchy. The two manager interfaces are the natural boundaries for new card behavior. [MS1 model](reference-cache/MS1/Milestone%201%20Description.md) · [MS2 engine](reference-cache/MS2/Milestone%202%20Description.md)
- The active `Cards.csv` matches the supplied MS1 CSV byte for byte. Its 54 headerless records represent 102 cards by frequency. The columns are code, frequency, name, description, rank and suit. Wild cards have empty rank and suit fields, and their quoted descriptions contain commas. Treat display names as data. [Runtime deck](../Jackaroo/Cards.csv) · [Supplied deck](../Jackaroo/ref/MS1/Cards.csv)
- The supplied CPU provides a randomized search over cards and zero-, one- and two-marble selections. The active CPU tries both orders for a two-marble selection and discards a card when no action is legal. Compare the two when changing CPU behavior. [Reference CPU](../Jackaroo/ref/CPU.java) · [Active CPU](../Jackaroo/src/model/player/CPU.java)
- The supplied Java copies in `ref/MS1` and `ref/MS2` are comparison material. At this review, three matched their active suites byte for byte. The active MS2 public file already had seven longer timeouts. Replacing it from the archive would change the assigned tests. [Active suites](../Jackaroo/src/test)

## Interface and course material

The MS3 checklist covers player names and colours, board setup, hands, the fire pit, current and next player, card and marble selection, the Seven split, paced CPU turns, trap feedback, round-end updates, error popups, a keyboard fielding shortcut and the winner announcement. The JavaFX application implements these through MVC, with a scalable table and a controller that pauses turn advancement while a popup is open. [MS3 description and checklists](reference-cache/MS3/Milestone%203%20Description.md) · [GUI controls and build](../README.md#run-the-game)

The MS1 and MS3 submission guides cover team ZIP naming, submitting via one team member and separate AI logs when applicable. MS3 separates media from the exported project. Its bonus guide requests a video. The AI policy calls for a declaration each milestone and evidence of how the team checked and refined AI-assisted work. The prompting handout illustrates decomposing an OOP task, giving a concrete example and testing generated code. The roster serves an administrative purpose and stays local. These Spring 2025 instructions apply when preparing course deliverables. They supply historical context for repository development. [MS1 submission](reference-cache/MS1/Milestone%201%20Submission%20Guidelines.md) · [MS3 submission](reference-cache/MS3/Milestone%203%20Submission%20Guidelines.md) · [Bonus submission](reference-cache/MS3/Milestone%203%20Bonus%20Submission%20Guidelines.md) · [AI policy](reference-cache/Other/AI%20Tools%20Regulation.md) · [Prompting guidelines](reference-cache/Other/Prompting%20Guidelines.md)
