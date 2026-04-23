# Slant Puzzle

An Android app for playing [Gokigen Naname](https://en.wikipedia.org/wiki/Gokigen_Naname) (Slant), a logic puzzle where you fill a grid with diagonal lines based on number clues at intersections.

<p align="center">
  <img src="screenshots/menu.jpg" width="240" />
  <img src="screenshots/game_easy.jpg" width="240" />
  <img src="screenshots/game_medium.jpg" width="240" />
</p>

## Rules

1. Place a diagonal (╲ or ╱) in every cell.
2. Numbers at grid intersections indicate how many diagonals touch that point.
3. The diagonals must not form any closed loops.

## Features

- **Puzzle generation** — Puzzles are generated on-device with a guaranteed unique solution. A constraint-propagation solver with backtracking verifies uniqueness during generation.
- **Four difficulty levels** — Easy (5×5), Medium (7×7), Hard (10×10), Expert (12×12). Higher difficulties use larger grids and fewer clues.
- **Real-time validation** — Clue numbers change color as you play (green = satisfied, red = violated). Loop detection runs after every move using Union-Find.
- **Undo / Redo** — Full action history, preserved across save and restore.
- **Hints** — Reveals the correct diagonal for one empty cell, powered by the solver.
- **Save & resume** — Games auto-save when you leave. Pick up where you left off from the main menu.
- **Timer & stats** — Tracks time, move count, and hints per game. Per-difficulty statistics with best and average times.
- **Pause mode** — Hides the board and stops the timer.
- **Fully offline** — No network calls, no accounts, no telemetry.

## Architecture

The project follows **Clean Architecture** with **MVVM** in the presentation layer.

```
┌──────────────────────────────────────┐
│             Presentation             │
│    Jetpack Compose · ViewModels      │
│       StateFlow · Navigation         │
├──────────────────────────────────────┤
│               Domain                 │
│   Use Cases · Models · Solver        │
│       Repository Interfaces          │
├──────────────────────────────────────┤
│                Data                  │
│  Room (save/stats) · Puzzle Generator│
│     Repository Implementations       │
└──────────────────────────────────────┘
```

- **Domain** is pure Kotlin — no Android dependencies.
- **Data** implements persistence and puzzle generation.
- **Presentation** uses Compose with `StateFlow`-backed ViewModels.
- **Hilt** handles dependency injection across all layers.

### Key implementation details

| Area | Approach |
|---|---|
| Board rendering | Single Compose `Canvas` — grid, diagonals, and clue labels drawn in one pass |
| Loop detection | Union-Find on intersection points, runs per move |
| Puzzle generation | Random valid solution via Union-Find, then clue stripping with unique-solution verification |
| Solver | Constraint propagation + backtracking; also used for hints |
| Undo/Redo | Action stack pattern, serialized to JSON for persistence |
| Persistence | Room database — single save slot for game state, append-only table for stats |

## Tech Stack

| Category | Library |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose |
| DI | Hilt |
| Database | Room |
| Async | Kotlin Coroutines |
| Logging | Timber |


## License

MIT
