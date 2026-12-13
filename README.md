# Logic Gate Puzzle

2110215 Programming Methodology I, final project (2026/1)

Group: **fcJarnToeNo1MuengThai**

| Name | Student ID |
|---|---|
| Phurinat Chaisen | 6830270021 |
| Puwadon Thammavimutti | 6830275121 |

A puzzle game made with Java and JavaFX. Each level is a circuit with empty boxes. You pick a gate (AND, OR, NOT, NAND) for each box so the circuit gives the wanted truth table.

![Home screen](images/home.png)

| Item | Where |
|---|---|
| Jar | [`GAME/logic_gate_puzzle.jar`](GAME/logic_gate_puzzle.jar) |
| Report | [`Report.pdf`](Report.pdf) |
| UML diagrams | [`UML/`](UML) |
| Code documentation (JavaDoc) | https://poompuwadon.github.io/logic-puzzle/ |
| Source code | [`src/`](src) |
| Level solutions (spoilers) | [`SOLUTIONS.md`](SOLUTIONS.md) |
| Presentation video | https://youtu.be/gcmCBeG3Ry4 |

---

## 1. How to run

You need **Java 25** and the **JavaFX 25 SDK** (https://gluonhq.com/products/javafx/). JavaFX is not inside the jar.

1. Make a new folder and put `logic_gate_puzzle.jar` in it.
2. Open a terminal in that folder.
3. Run (change the path to where your JavaFX `lib` folder is):

```
java --module-path "C:\path\to\javafx-sdk-25\lib" --add-modules javafx.controls,javafx.media --enable-native-access=javafx.graphics,javafx.media -jar logic_gate_puzzle.jar
```

From the source code instead: open this folder in IntelliJ, or run `gradlew run` (Windows: `gradlew.bat run`).
Run the tests with `gradlew test`.

---

## 2. How to use the program

### Home screen

| Button | What it does |
|---|---|
| Play | Opens the first level that has no stars yet |
| Select Level | Opens the level select screen |
| Music: On/Off | Turns the background music on or off |
| Exit | Closes the game |

The home screen also shows your total stars.

### Level select screen

![Level select](images/levels.png)

- There are 9 levels. Click a level to play it.
- Level 1 is open at the start. A level opens when the level before it has stars.
- Each level shows its best stars (up to 3).
- Back returns to the home screen.

### Game screen

![Game screen](images/game.png)

The screen has three parts.

**Left: Toolbox.** The gates you can use in this level. Some are decoys you don't need.

**Middle: the circuit.**
- Square switches on the left (A, B, C) are the inputs. Click a switch to turn it on (1) or off (0).
- Dashed boxes with "?" are empty boxes.
- The round lights on the right (Q, S, C, ...) are the outputs. A light is red when it is 1.
- Wires are green when they carry 1 and blue when they carry 0.

**Right: controls.**
- Level name and goal.
- The clock (time left for this level) and your hearts (lives).
- The truth table: inputs, the wanted output ("want") and your circuit's output ("your").
- Buttons:

| Button | What it does |
|---|---|
| Check | Tests your circuit against the whole truth table (all boxes must be filled) |
| Reset | Empties the boxes and turns the switches off |
| Hint (-1 heart) | Puts one correct gate in a box. Costs 1 heart. Not allowed when you have only 1 heart |
| < Prev / Next > | Moves to the previous / next level. Each level keeps its own clock |
| Levels | Goes back to the level select screen (the clock pauses) |
| Music | Turns the music on or off |

### How to place gates

1. Click a gate in the toolbox. It turns yellow (selected). Click it again to deselect it.
2. Click an empty "?" box. The gate goes into the box.
3. To take a gate out, click the box. The gate goes back to the toolbox.
4. Flip the switches to see how your circuit behaves.
5. When every box is filled, press **Check**.

### Checking

![Checking](images/checking.png)

The clock stops and the game tests one truth-table row every 0.7 seconds. O means the row is right, X means it is wrong.

- **All rows right:** the level is solved and you get stars. Press Next.
- **Any row wrong:** you lose 10 seconds and keep playing.

![Solved](images/solved.png)

### Rules

- **Clock:** each level has its own time limit (30 to 120 seconds).
- **Lives:** you have 3 hearts. When the clock reaches 0 you lose a heart, the board is cleared and the clock starts again.
- **Game over:** losing the last heart ends the game. All stars are lost and levels 2 to 9 lock again.
- **Stars:** 3 stars for a solved level, minus 1 if you used a hint, minus 1 if less than half the time was left. The best result is kept.
- **Win:** solve level 9 to win. A window shows your lives, stars and time used.
- Boxes filled by a hint have a gold frame and can't be removed.
- Any gate fits any box. A 2-input gate in a 1-wire box gets the same wire twice. An empty box gives 0.

### Levels

| # | Name | Time |
|---|---|---|
| 1 | Inverter | 30 s |
| 2 | Build a NAND | 45 s |
| 3 | OR from NANDs | 60 s |
| 4 | Exclusive OR | 60 s |
| 5 | Half Adder | 90 s |
| 6 | Same or Not (XNOR) | 60 s |
| 7 | Alarm (3 inputs) | 75 s |
| 8 | Selector (2-to-1 mux) | 90 s |
| 9 | Majority Vote | 120 s |

---

## 3. Code documentation (JavaDoc)

https://poompuwadon.github.io/logic-puzzle/

The HTML files are in [`docs/`](docs).

---

## 4. UML class diagrams

Main diagrams (they cover every class):

- [Core: entity and logic packages](UML/core.png)
- [Screens: gui and main packages](UML/screens.png)

Extra diagrams, one per package:

### entity
![entity](UML/extra/entity.png)

### logic
![logic](UML/extra/logic.png)

### gui
![gui](UML/extra/gui.png)

The PlantUML source files are in [`UML/source/`](UML/source).

---

## 5. Program design

| Package | Classes | Job |
|---|---|---|
| `entity.base` | `BaseGate` (abstract), `Evaluable`, `Inverting` (interfaces) | Base types of the circuit |
| `entity.gate` | `AndGate`, `OrGate`, `NotGate`, `NandGate` | The gates |
| `entity.circuit` | `InputPin`, `GateSlot` | Switches and boxes of a circuit |
| `logic` | `GameLogic`, `GameState`, `Level`, `LevelMakeHere`, `HintUtil`, `Timer` | Game rules, levels, threads |
| `gui` | `HomePane`, `LevelSelectPane`, `GamePane`, `ToolboxPane`, `CircuitPane`, `ControlPane`, `SlotCell`, `InputSwitch`, `GateSymbol`, `BackgroundMusic`, `Theme` | JavaFX screens |
| `main` | `Main` | Starts the app and switches screens |

- **Inheritance:** `AndGate`, `OrGate` and `NotGate` extend the abstract `BaseGate`. `NandGate` extends `AndGate` and reuses its `compute`.
- **Interface:** `Evaluable` is anything with a 0/1 value. `InputPin` and `GateSlot` both implement it, so a box's input can be a switch or another box. `Inverting` marks gates that flip their result (NOT, NAND); the GUI draws the output circle for them.
- **Polymorphism:** `GateSlot` calls `gate.compute(...)` and `input.evaluate()` without knowing the real class. Each gate overrides `compute` and `getImagePath`.
- **Access modifiers:** fields are `private` with getters/setters; the `BaseGate` constructor is `protected` so only subclasses can call it; game constants (`MAX_LIVES`, `WRONG_PENALTY`) are `private static final`, while shared styles in `Theme` are `public static final`; `GameLogic.finishTest()` is package-private so the test in the same package can call it.
- **Threads:** a timer thread counts down the clock, and a check thread shows one truth-table row at a time. Both update the screen with `Platform.runLater`.
- **Singleton:** `GameLogic.getInstance()`.

### Tests

119 JUnit 5 tests in `src/test/java`, one test class per logic class: `GateTest`, `BaseGateTest`, `InputPinTest`, `GateSlotTest`, `LevelTest`, `TimerTest`, `GameLogicTest`.

---

## 6. Credits

Sounds and music are from opengameart.org (CC0). See [`src/main/resources/audio/CREDITS.txt`](src/main/resources/audio/CREDITS.txt).
