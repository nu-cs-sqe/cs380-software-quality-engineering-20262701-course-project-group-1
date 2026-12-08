# BVA Analysis for `TurnManager`

This file holds the BVA analysis for every public method of the `TurnManager` class. Each public method has its own `## Method N:` section; new methods append a new section as the class grows.



Made with assistance from GenAI.

---

## Method 1: `public void pickStart(int playerCount, Random random)`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `pickStart(2, random)`, `Random` always `0` | `getCurrentIndex()` is `0` | yes |
| TC2 | `pickStart(2, random)`, `Random` always `bound - 1` | `getCurrentIndex()` is `1` | yes |
| TC3 | `pickStart(4, random)`, `Random` always `0` | `getCurrentIndex()` is `0` | yes |
| TC4 | `pickStart(4, random)`, `Random` always `bound - 1` | `getCurrentIndex()` is `3` | yes |
| TC5 | `pickStart(1, random)` | throws `IllegalArgumentException` with message `"turnManager.playerCount.outOfRange"` | yes |
| TC6 | `pickStart(5, random)` | throws `IllegalArgumentException` with message `"turnManager.playerCount.outOfRange"` | yes |
| TC7 | `pickStart(0, random)` | throws `IllegalArgumentException` with message `"turnManager.playerCount.outOfRange"` | yes |
| ~~TC8~~ | ~~`pickStart(2, null)`~~ | ~~throws `IllegalArgumentException` with message `"turnManager.random.null"`~~ | Removed (Week 6 instructor feedback: no null checks; null is not passed around) |
| TC9 | `pickStart(4, random)` with `Random` always `bound - 1`, then `pickStart(2, random)` with `Random` always `0` | `getCurrentIndex()` is `0` | yes |
| TC14 | `pickStart(2, random)` after `attackNextPlayer()` left 2 turns owed | `getTurnsRemaining()` is `1` | yes |
| TC47 | 3 players, index `0`, `eliminateCurrentPlayer()`, then `pickStart(3, random)` with `Random` always `bound - 1` (index `2`), then `endTurn()` | `getCurrentIndex()` is `0` (a new game clears eliminations) | yes |

---

## Method 2: `public int getCurrentIndex()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC10 | `new TurnManager().getCurrentIndex()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |
| TC11 | `getCurrentIndex()` after `pickStart(2, random)`, `Random` always `0` | `0` | yes (implemented in TC1) |
| TC12 | `getCurrentIndex()` after `pickStart(4, random)`, `Random` always `bound - 1` | `3` | yes (implemented in TC4) |
| TC13 | `getCurrentIndex()` after `pickStart(1, random)` was rejected | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |


---

## Method 3: `public int getTurnsRemaining()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC15 | `new TurnManager().getTurnsRemaining()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |
| TC16 | `getTurnsRemaining()` after `pickStart(2, random)` | `1` | yes |

---

## Method 4: `public void endTurn()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC17 | `new TurnManager().endTurn()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |
| TC18 | 2 players, index `0`, owes 1, `endTurn()` | `getCurrentIndex()` is `1`, `getTurnsRemaining()` is `1` | yes |
| TC19 | 4 players, index `3`, owes 1, `endTurn()` | `getCurrentIndex()` is `0` (wraps), `getTurnsRemaining()` is `1` | yes |
| TC20 | 2 players, index `1`, owes 2, `endTurn()` | `getCurrentIndex()` is `1` (same player), `getTurnsRemaining()` is `1` | yes |
| TC44 | 3 players, seat `0` eliminated, index `2`, `endTurn()` | `getCurrentIndex()` is `1` (wraps and skips seat `0`) | yes |
| TC45 | 3 players, seat `1` eliminated, index `0`, `endTurn()` | `getCurrentIndex()` is `2` (skips seat `1`) | yes |

---

## Method 5: `public void attackNextPlayer()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC21 | `new TurnManager().attackNextPlayer()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes          |
| TC22 | 2 players, index `0`, owes 1, `attackNextPlayer()` | `getCurrentIndex()` is `1`, `getTurnsRemaining()` is `2` | yes          |
| TC23 | 4 players, index `3`, owes 1, `attackNextPlayer()` | `getCurrentIndex()` is `0` (wraps), `getTurnsRemaining()` is `2` | yes          |
| TC24 | 2 players, index `1`, owes 2, `attackNextPlayer()` | `getCurrentIndex()` is `0`, `getTurnsRemaining()` is `4` (stacked) | yes          |
| TC25 | 2 players, index `1`, owes 1 left from an attack, `attackNextPlayer()` | `getCurrentIndex()` is `0`, `getTurnsRemaining()` is `3` (remaining 1 + 2) | yes          |
| TC26 | 2 players, attacked player serves both turns, then `attackNextPlayer()` | `getCurrentIndex()` is `1`, `getTurnsRemaining()` is `2` (no transfer once attack is over) | yes          |
| TC27 | `attackNextPlayer()`, then `pickStart(2, random)`, then `attackNextPlayer()` | `getCurrentIndex()` is `1`, `getTurnsRemaining()` is `2` (new game clears attack) | yes          |
| TC46 | 3 players, seat `1` eliminated, index `0`, `attackNextPlayer()` | `getCurrentIndex()` is `2` (skips seat `1`); `getTurnsRemaining()` is `2` | yes          |

---

## Method 6: `public void addExtraDraw()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC28 | `new TurnManager().addExtraDraw()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |
| TC29 | 2 players, index `0`, `addExtraDraw()`, then `endTurn()` | index still `0`; turns remaining `1`; `isMidDraw()` is `true` | yes |
| TC30 | 2 players, index `0`, `addExtraDraw()`, then `endTurn()` twice | index `1`; turns remaining `1`; `isMidDraw()` is `false` | yes |
| TC31 | 4 players, index `3`, `addExtraDraw()`, then `endTurn()` twice | index `0` (wraps); `isMidDraw()` is `false` | yes |
| TC32 | 2 players, index `1` owes 2 from an attack, `addExtraDraw()`, then `endTurn()` twice | index still `1`; turns remaining `1` (this turn used two draws) | yes |
| TC33 | 2 players, index `0`, `addExtraDraw()` twice, then `endTurn()` twice | index `1` (extra draws do not stack) | yes |
| TC34 | 2 players, index `0`, `addExtraDraw()`, then `attackNextPlayer()`, then `endTurn()` | index `1`; turns remaining `1` (extra draw cleared, not passed on) | yes |

---

## Method 7: `public boolean isMidDraw()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC35 | `new TurnManager().isMidDraw()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |
| TC36 | `isMidDraw()` after `pickStart(2, random)` | `false` | yes |
| TC37 | `isMidDraw()` after `addExtraDraw()` with no draw yet | `false` (penalty set, but drawing hasn't started) | yes |
| TC38 | `isMidDraw()` after `addExtraDraw()` and one `endTurn()` | `true` | yes (implemented in TC29) |
| TC39 | 2 players, `addExtraDraw()`, then `pickStart(2, random)` (index `0`), then `endTurn()` | index `1` (new game clears the extra draw) | yes |

---

## Method 8: `public void eliminateCurrentPlayer()`

Called by `GameManager` when the current player explodes. Their seat is skipped by every later turn change, their owed turns end with them, and the next living player owes one turn.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC40 | `new TurnManager().eliminateCurrentPlayer()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |
| TC41 | 3 players, index `0`, owes 1, `eliminateCurrentPlayer()` | `getCurrentIndex()` is `1`; `getTurnsRemaining()` is `1` | yes |
| TC42 | 3 players, index `1` owes 2 from an attack, `eliminateCurrentPlayer()` | `getCurrentIndex()` is `2`; `getTurnsRemaining()` is `1` (owed turns don't carry over) | yes |
| TC43 | 3 players, index `1` owes 2 from an attack, `eliminateCurrentPlayer()`, then `attackNextPlayer()` | `getCurrentIndex()` is `0`; `getTurnsRemaining()` is `2` (the attack ended with the eliminated player) | yes |
| TC48 | 2 players, index `0`, `eliminateCurrentPlayer()` twice (everyone eliminated) | `getCurrentIndex()` is `1` (the search for a living seat stops after one full round) | yes |

---

## Method 9: `public void cancelExtraDraw()`

Clears a pending extra draw from an unlucky Gamble Cat (and the mid-draw flag), so the next `endTurn()` ends the turn normally. Used by `GameManager.playSkip()` / `playReverse()` when either is played after an unlucky Gamble Cat.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC49 | `new TurnManager().cancelExtraDraw()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |
| TC50 | 2 players, index `0`, `addExtraDraw()`, `cancelExtraDraw()`, then `endTurn()` | `getCurrentIndex()` is `1` (one draw ends the turn again); `isMidDraw()` is `false` | yes |
| TC51 | 2 players, index `0`, `addExtraDraw()`, `endTurn()` (now mid-draw), then `cancelExtraDraw()` | `isMidDraw()` is `false`; `getCurrentIndex()` is still `0` | yes |

---

## Method 10: `public void reverseDirection()`

Flips seating direction between clockwise (`+1`) and counter-clockwise (`-1`). Does not change the current seat or turns remaining by itself; later `endTurn()` / `attackNextPlayer()` / elimination advances use the new signed step and still skip eliminated seats. `pickStart` resets direction to `+1`.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC52 | `new TurnManager().reverseDirection()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |
| TC53 | 4 players, index `0`, `reverseDirection()`, then `endTurn()` | `getCurrentIndex()` is `3` (wraps counter-clockwise); `getTurnsRemaining()` is `1`; `getDirection()` is `-1` | yes |
| TC54 | 4 players, index `3`, `reverseDirection()`, then `endTurn()` | `getCurrentIndex()` is `2`; `getDirection()` is `-1` | yes |
| TC55 | 4 players, index `0`, `reverseDirection()` twice, then `endTurn()` | `getCurrentIndex()` is `1` (back to clockwise); `getDirection()` is `+1` | yes |
| TC56 | 3 players, seat `1` eliminated, index `0`, `reverseDirection()`, then `endTurn()` | `getCurrentIndex()` is `2` (from `0`, step `-1` wraps to `2`); `getDirection()` is `-1` | yes |
| TC57 | 3 players, seat `1` eliminated, index `2`, `reverseDirection()`, then `endTurn()` | `getCurrentIndex()` is `0` (step `-1` from `2` lands on dead `1`, then skips to `0`) | yes |
| TC58 | 2 players, index `0`, owes 1, `reverseDirection()`, then `endTurn()` | `getCurrentIndex()` is `1` (same neighbor either way with 2 seats); `getDirection()` is `-1` | yes |
| TC59 | 2 players, index `0`, owes 1, `reverseDirection()`, then `attackNextPlayer()` | `getCurrentIndex()` is `1`; `getTurnsRemaining()` is `2`; `getDirection()` is `-1` | yes |
| TC60 | 4 players, index `1`, owes 1, `reverseDirection()`, then `attackNextPlayer()` | `getCurrentIndex()` is `0`; `getTurnsRemaining()` is `2`; `getDirection()` is `-1` | yes |
| TC61 | 4 players, index `0`, `reverseDirection()`, then `pickStart(4, random)` with `Random` always `0` | `getCurrentIndex()` is `0`; `getDirection()` is `+1` (new game clears reverse) | yes |
| TC62 | 3 players, index `0`, owes 2 (after attack onto them), `reverseDirection()`, then `endTurn()` | `getCurrentIndex()` is still `0`; `getTurnsRemaining()` is `1`; `getDirection()` is `-1` (flip happens even while staying for owed turns) | yes |

---

## Method 11: `public int getDirection()`

Returns the current seating step: `+1` clockwise (default after `pickStart`), `-1` after an odd number of `reverseDirection()` calls since start.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC63 | `new TurnManager().getDirection()` | throws `IllegalStateException` with message `"turnManager.notStarted"` | yes |
| TC64 | `getDirection()` after `pickStart(2, random)` | `+1` | yes |
| TC65 | after `pickStart`, `reverseDirection()`, `getDirection()` | `-1` | yes (implemented in TC53) |
