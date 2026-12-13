# Hangman (Java) — Categories & Difficulty Levels

Console version of the classic **Hangman** game written in Java, **in a single file (`src/Main.java`)**.
Extra feature (my own addition): **word categories** and **three difficulty levels** that change both the word length and the number of lives.

- 📊 Presentation: _TODO: add link_
- 🎥 Video walkthrough (20 min): _TODO: add link_

---

## 1. Overview

### Game rules
The computer picks a secret word. The player guesses one letter at a time.
A correct letter is revealed everywhere it appears; a wrong letter costs one life and adds a part to the ASCII gallows.
Win = all letters found. Lose = no lives left.

### My own feature: categories + difficulty
| Difficulty | Word length | Lives |
|------------|-------------|-------|
| Easy       | 3–5 letters | 8     |
| Medium     | 6–8 letters | 6     |
| Hard       | 9+ letters  | 4     |

Categories: **Animals, Countries, Food, Technology, Sports** and **Mixed** (all categories together).
The gallows drawing is scaled to the number of lives, so the full picture appears exactly on the last life for every difficulty.

### Design
All code is in one class, `Main`, split into small static methods grouped in sections:

| Section | Functions |
|---------|-----------|
| Data | `CATEGORIES`, `WORDS`, gallows parts |
| Difficulty & words | `getLives`, `fitsDifficulty`, `getWords`, `chooseWord` |
| Game logic | `validateGuess`, `applyGuess`, `createMask`, `isWon`, `isLost` |
| Display | `drawHangman`, `formatLetters`, `capitalize`, `printStatus` |
| Interactive mode | `playInteractive`, `readLine`, `askNumber`, `askCategory`, `askDifficulty`, `playRound` |
| File (test) mode | `runFromFile`, `simulate`, `processGuess`, `buildResult` |
| Test runner | `runTests` |
| Entry point | `main` |

The game logic does not depend on the keyboard, so the same functions are used by the interactive mode and by the file mode (tests).
The words are stored inside the code, so the program runs from any working directory.

### Challenges
_TODO: rewrite in your own words after you finish. Ideas:_
- Using the same logic functions for the keyboard game and for test files.
- Deciding which inputs are invalid (empty, several letters, digits, repeated letters, upper case).
- Scaling the gallows drawing to different numbers of lives.
- Keeping everything in one file readable by splitting it into small functions.

### Possible improvements
- Hint system (reveal a letter for one life).
- High-score table saved to a file.
- Solver bot that guesses the word using letter frequencies.
- Words loaded from an external file; GUI version.

---

## 2. Algorithms and Data Structures

| Structure | Where | Why |
|-----------|-------|-----|
| `String[]` and `String[][]` | `CATEGORIES`, `WORDS` | Categories and their words (`WORDS[i]` belongs to `CATEGORIES[i]`) |
| `List<String>` (`ArrayList`) | `getWords`, `chooseWord` | Collecting and filtering candidate words; test transcripts |
| `Set<Character>` (`LinkedHashSet`) | `correct`, `wrong` | O(1) check for repeated letters, keeps the order of guesses |
| `StringBuilder` | `createMask`, `formatLetters` | Building strings efficiently |

Key algorithms:
- **Word selection:** collect the words of the category, keep those whose length fits the difficulty, take a random one.
- **Guess validation:** chain of checks — empty → more than one character → not `a–z` → already used → OK. Input is converted to lower case.
- **Masking:** one pass through the word; print the letter if it is in `correct`, otherwise `_`. The win check uses the same pass.
- **Gallows scaling:** `stage = 1 + (wrong - 1) * 5 / (maxLives - 1)`, so the first mistake always draws something and the last life completes the picture.

---

## 3. How to run (IntelliJ IDEA)

1. **File → Open…** and select the folder that contains `src`, `tests` and `README.md`.
2. Mark `src` as *Sources Root* if needed; select a JDK 11 or newer.
3. **Play:** open `Main.java` and click the green ▶ next to `main`.
4. **Run all tests:** *Run → Edit Configurations → Main → Program arguments:* `--test`
   (Working directory must be the project root, where the `tests` folder is.)
5. **Run one test:** program arguments `--file tests/input_01.txt tests/actual_01.txt`

Command line alternative:
```
javac -d out src/Main.java
java -cp out Main
java -cp out Main --test
```

---

## 4. Tests

13 test cases in `tests/` (`input_NN.txt` → expected `output_NN.txt`).

**Input format:** line 1 category, line 2 difficulty, line 3 secret word, every next line is one guess.

| # | Case | Type |
|---|------|------|
| 01 | Win without mistakes | normal |
| 02 | Win with several mistakes | normal |
| 03 | Loss after 6 mistakes; extra input ignored after game over | normal / edge |
| 04 | Repeated letters (also `r` vs `R`) | edge |
| 05 | Non-letter input (`!`, `7`) | edge |
| 06 | Several letters at once (`ri`, `rice`) | edge |
| 07 | Upper-case guesses | edge |
| 08 | Word with repeated letters (`banana`) | normal |
| 09 | Hard level, win on the very last life (1/4) | boundary |
| 10 | Empty line as input | edge |
| 11 | Unknown difficulty (`extreme`) | error handling |
| 12 | Input ends before the game is finished | edge |
| 13 | Hard level, loss in 4 mistakes | normal |

Result: **13/13 tests pass** (`--test`).

---

## 5. Screenshots

_TODO: add screenshots to the `screenshots/` folder and link them here._

```
![Menu](screenshots/menu.png)
![Gameplay](screenshots/gameplay.png)
![Win / Lose](screenshots/result.png)
![Tests](screenshots/tests.png)
```

## Project structure

```
HangmanGame/
├── src/Main.java
├── tests/          input_01..13.txt, output_01..13.txt
├── presentation/
├── screenshots/
└── README.md
```
