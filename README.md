# Sanguine

A two-player strategic card game built with Java Swing, following the Model-View-Controller (MVC) architecture. Players compete head-to-head on a grid, placing cards with unique influence patterns to control territory and outscore their opponent row by row.

![Start of Game](images/StartOfGame.png)

## How to Play

### Overview

Two players — **Red** and **Blue** — take turns placing cards from their hand onto a shared grid. Each card has a **cost**, a **value**, and a 5×5 **influence pattern** that determines how it affects surrounding cells. The goal is to control more valuable cards in each row than your opponent.

### Setup

- The board has a configurable number of rows and columns (columns must be odd, minimum 3).
- Red starts with 1 pawn in every cell of the **leftmost column**.
- Blue starts with 1 pawn in every cell of the **rightmost column**.
- Each player draws a starting hand of 5 cards from their deck.
- Red goes first.

### On Your Turn

You can either **play a card** or **pass**:

- **Play a card:** Select a card from your hand and place it on a cell you own that contains enough pawns to cover the card's cost. The card replaces the pawns, and its influence pattern spreads to nearby cells — adding your pawns to empty cells, stacking pawns on cells you already own (up to 3), or converting ownership of opponent pawns.
- **Pass:** Skip your turn. If both players pass consecutively, the game ends.

After each move, the current player draws a new card from their deck (if available).

### Influence

Each card has a 5×5 influence grid centered on itself. Cells marked `I` in the grid are affected when the card is played. Influence is mirrored horizontally for the Blue player. When influence reaches a cell:

- **Empty cell →** A pawn of the current player is placed.
- **Cell with your pawns →** An additional pawn is added (max 3).
- **Cell with opponent's pawns →** Ownership is converted to you.
- **Cell with a card →** No effect.

### Scoring

- Each row is scored independently. A player's row score is the sum of the values of all cards they own in that row.
- A player only earns points for a row if their row score is **strictly higher** than the opponent's.
- The player with the higher total score across all rows wins. If scores are tied, the game is a draw.

### Controls (GUI)

| Key / Action | Effect |
|---|---|
| **Click a card** in your hand | Select it (highlighted in cyan) |
| **Click a cell** on the board | Select it as the target (highlighted in cyan) |
| **Enter** | Confirm and play the selected card at the selected cell |
| **P** | Pass your turn |

![Highlighted Card and Cell](images/HighlightedCellAndCard.png)

## Prerequisites

- **Java JDK 11** or higher
- **Gradle 8.14** (included via wrapper — no separate install needed)

## Build & Run

### Build the project

```bash
./gradlew build
```

On Windows:

```bash
gradlew.bat build
```

### Run the GUI game

```bash
./gradlew run --args="<rows> <cols> <redDeckPath> <blueDeckPath> <redPlayerType> <bluePlayerType>"
```

**Player types:**
- `human` — Controlled via the GUI
- `strategy1` — AI using the FillFirst strategy
- `strategy2` — AI using the MaximizeRowScore strategy

**Example — Human vs. AI on a 5×11 board:**

```bash
./gradlew run --args="5 11 docs/deck.config docs/deck.config human strategy1"
```

**Example — Human vs. Human on a 3×5 board:**

```bash
./gradlew run --args="3 5 docs/deck.config docs/deck.config human human"
```

Two windows will open side by side — one for each player.

![7 by 11 Board](images/7by11.png)

### Run with a JAR

```bash
./gradlew copyJar
java -jar sanguine-dev.jar 5 11 docs/deck.config docs/deck.config human strategy1
```

## Deck Configuration

Decks are defined in plain text files (see `docs/deck.config` for an example). Each card is defined by 6 lines:

```
CardName Cost Value
XXXXX
XXIXX
XICIX
XXIXX
XXXXX
```

- **Line 1:** Card name, cost (0–3), and value (positive integer), space-separated.
- **Lines 2–6:** The 5×5 influence grid. `C` marks the card's center, `I` marks influenced cells, `X` marks no effect.

Cards in the deck file are dealt to players in order. Each player needs their own deck file (or can share the same one).

## AI Strategies

| Strategy | Description |
|---|---|
| **FillFirst** (`strategy1`) | Iterates through the hand and board, playing the first legal move found. |
| **MaximizeRowScore** (`strategy2`) | Prioritizes rows where the opponent is winning, and plays a card that would take the lead in that row. |

## Project Structure

```
src/main/java/sanguine/
├── Card.java                  # Card with name, cost, value, and influence grid
├── Cell.java                  # Individual cell on the board (pawns or card)
├── Player.java                # Player state: color, hand, and deck
├── ReadsDeck.java             # Parses deck configuration files
├── SanguineGame.java          # Core game logic (implements SanguineModel)
├── SanguineModel.java         # Mutable game interface (play, pass, start)
├── ReadOnlySanguineModel.java # Read-only game interface (observations only)
├── SanguineController.java    # Connects player input to model and view
├── HumanPlayer.java           # Human player driven by GUI input
├── MachinePlayer.java         # AI player driven by a strategy
├── SanguinePlayer.java        # Common player interface
├── ModelStatusListener.java   # Listener for turn changes and game over
├── Sanguine.java              # Textual auto-play entry point
├── strategy/
│   ├── Strategy.java          # Strategy interface
│   ├── FillFirstStrategy.java
│   ├── MaximizeRowScoreStrategy.java
│   └── Move.java              # Record representing a move (card, row, col)
└── view/
    ├── SanguineView.java      # GUI view interface
    ├── Features.java          # Player interaction callbacks
    ├── SanguineGraphicsView.java  # Java Swing GUI implementation
    └── SanguineTextualView.java   # Simple text-based view

src/test/java/sanguine/        # Unit tests
docs/                          # Deck configuration files
images/                        # Screenshots
```

## Architecture

The project follows the **Model-View-Controller** pattern:

- **Model** (`SanguineGame`) — Manages all game state, enforces rules, tracks scoring, and applies card influence. Exposes a read-only interface (`ReadOnlySanguineModel`) to prevent unauthorized mutation.
- **View** (`SanguineGraphicsView`) — Renders the board, player hands, scores, and highlights using Java Swing. Receives updates from the model and forwards user input to the controller.
- **Controller** (`SanguineController`) — Mediates between the player (human or AI) and the model. Validates turns, confirms moves, and manages the game loop.

Each player gets their own view and controller instance, enabling a true two-player experience with separate windows.
