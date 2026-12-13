# Level Solutions

Spoilers! Answers for all 9 levels of Logic Gate Puzzle.

Box numbers follow the order the level builds them. Use the "Inputs" column (which wires go into the box) and the screenshot to find each box on the board.
"Other answers" are the other gate choices from the toolbox that also pass the whole truth table.
Every answer here was checked by trying every way to fill the boxes with the level's toolbox gates.

Remember: a 2-input gate in a box with one wire gets that wire twice, so NAND(A, A) = NOT A.

[Back to README](README.md)

---

## Level 1: Inverter

Goal: make Q the opposite of A.

| Box | Inputs | Gate |
|---|---|---|
| 1 | A | NOT |

Other answers: none.

![Level 1 solved](images/solutions/level1.png)

---

## Level 2: Build a NAND

Goal: Q is 0 only when A and B are both 1.

| Box | Inputs | Gate |
|---|---|---|
| 1 | A, B | AND |
| 2 | box 1 | NOT |

Other answers: none. NOT(A AND B) is exactly NAND.

![Level 2 solved](images/solutions/level2.png)

---

## Level 3: OR from NANDs

Goal: Q = A OR B.

| Box | Inputs | Gate |
|---|---|---|
| 1 | A, A | NAND (= NOT A) |
| 2 | B, B | NAND (= NOT B) |
| 3 | box 1, box 2 | NAND |

Other answers: none. NAND(NOT A, NOT B) = A OR B (De Morgan).

![Level 3 solved](images/solutions/level3.png)

---

## Level 4: Exclusive OR

Goal: Q is 1 when exactly one of A and B is 1.

| Box | Inputs | Gate |
|---|---|---|
| 1 (top) | A, B | OR |
| 2 (bottom) | A, B | NAND |
| 3 | box 1, box 2 | AND |

Other answers: swap boxes 1 and 2 (NAND on top, OR at the bottom).
"At least one is 1" AND "not both are 1" = exactly one.

![Level 4 solved](images/solutions/level4.png)

---

## Level 5: Half Adder

Goal: S is the sum bit and C is the carry bit of A + B.

| Box | Inputs | Gate |
|---|---|---|
| 1 (top) | A, B | OR |
| 2 (bottom, drives C) | A, B | AND |
| 3 | box 2 | NOT |
| 4 (drives S) | box 1, box 3 | AND |

Other answers: NAND in box 3 instead of NOT.
The carry is A AND B. The sum is XOR, built the same way as level 4: (A OR B) AND NOT (A AND B).

![Level 5 solved](images/solutions/level5.png)

---

## Level 6: Same or Not (XNOR)

Goal: Q is 1 when A and B are the same.

| Box | Inputs | Gate |
|---|---|---|
| 1 (top) | A, B | OR |
| 2 (bottom) | A, B | NAND |
| 3 | box 1, box 2 | NAND |

Other answers: swap boxes 1 and 2 (NAND on top, OR at the bottom).
This is level 4's XOR with the last gate flipped: NAND instead of AND.

![Level 6 solved](images/solutions/level6.png)

---

## Level 7: Alarm (3 inputs)

Goal: B and C are sensors, either one sets off Q. A = 1 mutes the alarm.

| Box | Inputs | Gate |
|---|---|---|
| 1 | A | NOT |
| 2 | B, C | OR |
| 3 | box 1, box 2 | AND |

Other answers: NAND in box 1 instead of NOT.
Q = (B OR C) AND NOT A.

![Level 7 solved](images/solutions/level7.png)

---

## Level 8: Selector (2-to-1 mux)

Goal: Q = A when S is 0, Q = B when S is 1.

| Box | Inputs | Gate |
|---|---|---|
| 1 (top left) | S | NOT |
| 2 (middle) | box 1, A | AND |
| 3 (bottom left) | B, S | AND |
| 4 (right) | box 2, box 3 | OR |

Other answers: NAND in box 1 instead of NOT.
Box 2 lets A through only when S = 0, box 3 lets B through only when S = 1, and the OR joins them.

![Level 8 solved](images/solutions/level8.png)

---

## Level 9: Majority Vote

Goal: Q is 1 when at least two of A, B and C are 1.

| Box | Inputs | Gate |
|---|---|---|
| 1 (top) | A, B | NAND |
| 2 (middle) | B, C | NAND |
| 3 (bottom) | A, C | AND |
| 4 (middle column) | box 1, box 2 | NAND |
| 5 (right) | box 4, box 3 | OR |

Other answers: none.
Box 4 is NAND(NAND(A, B), NAND(B, C)) = (A AND B) OR (B AND C). Box 5 adds (A AND C), so Q = AB + BC + AC.

![Level 9 solved](images/solutions/level9.png)
