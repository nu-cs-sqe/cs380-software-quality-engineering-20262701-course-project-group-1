# BVA Analysis for `GameManager`

This file holds the BVA analysis for every public method of the `GameManager` class. Each public method has its own `## Method N:` section; new methods append a new section as the class grows.



Made with assistance from GenAI.

---

## Method 1: `public GameManager()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `new GameManager()` | `getPlayers()` is empty | yes |

---

## Method 2: `public void startNewGame(List<String> playerNames)`

Starting cards: 10 See_The_Future, 5 Attack, 4 Skip, 4 Reverse, 5 Shuffle, 4 Gamble_Cat, 4 Nope, 4 Kitty_Litter, 2 Bomb_Squad_Cat, 4 each of Tacocat, Cattermelon, Beard_Cat and Hairy_Potato_Cat, 6 Defuse, then (n-1) Exploding Kittens and one of each of the four special cats (Special_Cat_1 to Special_Cat_4) inserted after dealing, so the special cats are never in a starting hand. Each player still receives 1 Defuse + 5 non-EK cards.

Dealing is done by `StartingDeck` (see `bva-StartingDeck.md`). The rows below stay as end-to-end checks that `startNewGame` uses it.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output                                                                                                                                                                                                                                                                                                                                                          | Implemented? |
|-------------|-------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------|
| TC2 | `startNewGame(List.of("A", "B"))` | 2 alive players named `"A"`, `"B"`; each hand is 6 cards (1 Defuse + 5 non-EK from {See_The_Future, Attack, Skip, Reverse, Shuffle, Gamble_Cat, Nope, Kitty_Litter, Bomb_Squad_Cat, Tacocat, Cattermelon, Beard_Cat, Hairy_Potato_Cat}, no EK); pile has 1 EK and 4 Defuse; across hands+pile: 10 STF, 5 Attack, 4 Skip, 4 Reverse, 5 Shuffle, 4 Gamble_Cat, 4 Nope, 4 Kitty_Litter, 2 Bomb_Squad_Cat, 4 of each regular cat, 6 Defuse, 1 EK | yes |
| TC3 | `startNewGame(List.of("A", "B", "C", "D"))` | 4 alive players; each hand same shape as TC2; pile has 3 EK and 2 Defuse; across hands+pile: 10 STF, 5 Attack, 4 Skip, 4 Reverse, 5 Shuffle, 4 Gamble_Cat, 4 Nope, 4 Kitty_Litter, 2 Bomb_Squad_Cat, 4 of each regular cat, 6 Defuse, 3 EK | yes |
| TC4 | `startNewGame(List.of("A"))` | throws `IllegalArgumentException` with message `"gameManager.playerCount.outOfRange"`                                                                                                                                                                                                                                                                                    | yes          |
| TC5 | `startNewGame(List.of("A", "B", "C", "D", "E"))` | throws `IllegalArgumentException` with message `"gameManager.playerCount.outOfRange"`                                                                                                                                                                                                                                                                                    | yes          |
| TC6 | `startNewGame(List.of())` | throws `IllegalArgumentException` with message `"gameManager.playerCount.outOfRange"`                                                                                                                                                                                                                                                                                    | yes          |
| TC7 | `startNewGame(List.of("", "B"))` | throws `IllegalArgumentException` with message `"gameManager.playerName.blank"`                                                                                                                                                                                                                                                                                          | yes          |
| TC34 | `startNewGame(List.of("A", "B"))` again after `"A"` played Attack | `getDiscardPile()` is empty; `getTurnsRemaining()` is `1`                                                                                                                                                                                                                                                                                                                | yes          |
| TC107 | startNewGame(List.of("A", "B")) | draw pile has exactly one each of Special_Cat_1, Special_Cat_2, Special_Cat_3, Special_Cat_4; no hand has any special cat                                                                                                                                                                                                                                                | yes          |
| TC108 | startNewGame(List.of("A", "B", "C", "D")) | draw pile has 4 special cats; no hand has any special cat                                                                                                                                                                                                                                                                                                                | yes          |
| TC152 | `Random` always `0` (a shuffle moves the top card to the bottom), `startNewGame(List.of("A", "B"))` | `"B"`'s hand has exactly 1 Attack (the deck was shuffled before dealing)                                                                                                                                                                                                                                                                                                 | yes          |
| TC153 | `Random` always `0`, `startNewGame(List.of("A", "B"))` | the bottom card of the draw pile is Attack, not a special cat (the deck was shuffled after the Exploding Kittens and special cats were added)                                                                                                                                                                                                                            | yes          |
| TC154 | `startNewGame(List.of("A", "B"))`, then `startNewGame(List.of("C", "D", "E"))` | `getPlayers()` names are `["C", "D", "E"]` (the old players are cleared)                                                                                                                                                                                                                                                                                                 | yes          |

---

## Method 3: `public List<Player> getPlayers()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC8 | `new GameManager().getPlayers()` | empty list | yes (implemented in TC1) |
| TC9 | `getPlayers()` after `startNewGame(List.of("A", "B"))` | `["A", "B"]` | yes |
| TC10 | `getPlayers()` after `startNewGame(List.of("A", "B", "C", "D"))` | `["A", "B", "C", "D"]` | yes |
| TC11 | `getPlayers().clear()` after start | later `getPlayers()` size unchanged | yes |
| TC12 | `getPlayers()` after `startNewGame(List.of("A"))` | empty list | yes (implemented in TC4) |

---

## Method 4: `public Player getCurrentPlayer()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC13 | `getCurrentPlayer()` after start with 2 players, `Random` always `0` | `"A"` | yes          |
| TC14 | `getCurrentPlayer()` after start with 2 players, `Random` always `bound - 1` | `"B"` | yes          |
| TC15 | `getCurrentPlayer()` after start with 4 players, `Random` always `0` | `"A"` | yes          |
| TC16 | `getCurrentPlayer()` after start with 4 players, `Random` always `bound - 1` | `"D"` | yes          |

---

## Method 5: `public List<Card> getDrawPile()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC17 | `getDrawPile()` after `startNewGame(List.of("A", "B"))` | 1 EK and 4 Defuse | yes (implemented in TC2) |
| TC18 | `getDrawPile()` after `startNewGame(List.of("A", "B", "C", "D"))` | 3 EK and 2 Defuse | yes (implemented in TC3) |
| TC19 | `getDrawPile().clear()` after start | later `getDrawPile()` unchanged | yes |

---

## Method 6: `public void playAttack()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC20 | `playAttack()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes          |
| TC21 | 3 players, current player `"A"` has no Attack, `playAttack()` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; hand and current player unchanged | yes          |
| TC22 | 2 players, `"A"` holds 1 Attack, `playAttack()` | Attack removed from `"A"`'s hand and on top of discard pile; current player is `"B"`; turns remaining is `2` | yes          |
| TC23 | 4 players, `Random` always `0` (`"A"` starts), `"A"` holds 1 Attack, `playAttack()` | current player is `"B"` (next seat, not `"C"` or `"D"`); turns remaining is `2` | yes          |
| TC24 | 4 players, `Random` always `bound - 1` (`"D"` starts), `"D"` holds 1 Attack, `playAttack()` | current player is `"A"` (wraps from last seat); turns remaining is `2` | yes          |
| TC25 | 3 players, `"A"` holds 2 Attacks, `playAttack()` | exactly one Attack removed; one still in `"A"`'s hand | yes          |
| TC26 | 3 players, `"A"` attacks `"B"`, then `"B"` plays Attack | current player is `"C"` (not back to `"A"`); turns remaining is `4` | yes          |
| TC73 | 3 players, `"B"` eliminated earlier by drawing an Exploding Kitten with no Defuse, back to `"A"`, `"A"` holds Attack, `playAttack()` | current player is `"C"` (skips dead `"B"`); turns remaining is `2` | yes          |
| TC125 | 2 players, `"A"` holds Attack, `"B"` plays a Nope, then `playAttack()` | Attack is on the discard pile and not in `"A"`'s hand; current player is still `"A"`; turns remaining is `1`; `isNoped()` is `false` | yes          |
| TC126 | 2 players, `"A"` holds Attack, `"B"` plays a Nope, `"A"` plays a Nope back, then `playAttack()` | the Attack happens: current player is `"B"`; turns remaining is `2`; `isNoped()` is `false` | yes          |
---

## Method 7: `public List<Card> getDiscardPile()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC27 | `new GameManager().getDiscardPile()` | empty list | yes |
| TC28 | `getDiscardPile()` after `startNewGame(List.of("A", "B", "C"))` | empty list | yes |
| TC29 | `getDiscardPile()` after `"A"` plays Attack | last element is that Attack card | yes (implemented in TC22) |
| TC30 | `getDiscardPile().clear()` after `"A"` plays Attack | later `getDiscardPile()` still has 1 card | yes |

---

## Method 8: `public int getTurnsRemaining()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC31 | `new GameManager().getTurnsRemaining()` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes |
| TC32 | `getTurnsRemaining()` after `startNewGame(List.of("A", "B", "C", "D"))` | `1` | yes |
| TC33 | `getTurnsRemaining()` after `"A"` plays Attack | `2` | yes (implemented in TC22) |

---

## Method 9: `public void playShuffle()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC35 | `playShuffle()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes          |
| TC36 | 3 players, current player `"A"` has no Shuffle, `playShuffle()` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; hand, draw pile and discard pile unchanged | yes          |
| TC37 | 2 players, `Random` always `0`, `"A"` holds 1 Shuffle, `playShuffle()` | Shuffle removed from `"A"`'s hand and is the last card of the discard pile; draw pile has the same 5 cards, rotated by one (old top card is now at the bottom) | yes          |
| TC38 | 4 players, `Random` always `bound - 1` (`"D"` starts), `"D"` holds 1 Shuffle, `playShuffle()` | current player is still `"D"`; turns remaining is still `1` | yes          |
| TC39 | 3 players, `"A"` holds 2 Shuffles, `playShuffle()` | exactly one Shuffle removed; one still in `"A"`'s hand | yes          |
| TC40 | 2 players, `"A"` attacks `"B"`, `"B"` holds 1 Shuffle, `playShuffle()` | current player is still `"B"`; turns remaining is still `2` | yes          |
| TC127 | 2 players, `"A"` holds Shuffle, `"B"` plays a Nope, then `playShuffle()` | draw pile order unchanged; Shuffle is on the discard pile; `isNoped()` is `false` | yes          |
---

## Method 10: `public List<Card> playSeeTheFuture()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output                                                                                                                                                                         | Implemented? |
|-------------|-------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------|
| TC41 | `playSeeTheFuture()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"`                                                                                                                  | yes          |
| TC42 | 3 players, current player `"A"` has no See the Future (all 5 removed), `playSeeTheFuture()` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; hand, draw pile and discard pile unchanged                                                                  | yes          |
| TC43 | 2 players, `"A"` holds 5 See the Future, `playSeeTheFuture()` | returns the top 3 cards of the draw pile, top first; draw pile unchanged (same size and order); See the Future is the last card of the discard pile; `"A"` holds 4 See the Future | yes |
| TC44 | 4 players, `Random` always `bound - 1` (`"D"` starts), draw pile has 47 cards (43 plus the 4 special cats), `playSeeTheFuture()` | returns the top 3 of the 47 cards; current player is still `"D"`; turns remaining is still `1`                                                                                          | yes |
| TC45 | 2 players, `"A"` attacks `"B"`, `"B"` plays See the Future | current player is still `"B"`; turns remaining is still `2`                                                                                                                             | yes          |
| TC46 | 2 players, `"A"` plays See the Future, then `.clear()` on the returned list | later `getDrawPile()` unchanged                                                                                                                                                         | yes          |
| TC47 | draw pile has fewer than 3 cards, `playSeeTheFuture()` | CAN'T SET: no way to draw from the pile through `GameManager` yet; add once a draw method exists (expected: returns all remaining cards)                                                | no           |
| TC128 | 2 players, `"A"` holds See the Future, `"B"` plays a Nope, then `playSeeTheFuture()` | returns an empty list; See the Future is on the discard pile; `isNoped()` is `false`                                                                                                    | yes          |
| TC155 | 2 players, `"B"` Nopes `"A"`'s See the Future, then add a card to the returned list | no exception; the list now has 1 card (a Noped See the Future still returns a list the caller can change, like TC46)                                                                    | yes |

---

## Method 11: `public Card drawCard()`

Ends the current player's turn by drawing the top card of the draw pile. A normal card goes into the hand and the turn ends. An Exploding Kitten stays in the hand if the player has a Defuse (the turn waits for the Defuse to be played). Without a Defuse, the player is eliminated, the Exploding Kitten goes to the discard pile, turns remaining reset to `1`, and the next **living** player becomes current (dead seats are skipped). After any turn advance, if the seated player is dead, skip to the next living seat.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC48 | `drawCard()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes          |
| TC49 | 2 players, `"A"` starts, top card is See the Future, `drawCard()` | returns that card; it is in `"A"`'s hand; draw pile has one fewer card; current player is `"B"` | yes          |
| TC50 | 2 players, `"A"` attacks `"B"`, top card is See the Future, `"B"` draws | current player is still `"B"`; turns remaining is `1` | yes          |
| TC51 | 4 players, `"D"` starts, top card is See the Future, `drawCard()` | current player is `"A"` | yes          |
| TC52 | 2 players, `"A"` has 1 Defuse, top card is Exploding Kitten, `drawCard()` | Exploding Kitten is in `"A"`'s hand; `"A"` is alive; current player is still `"A"` | yes          |
| TC53 | 2 players, `"A"` has no Defuse, top card is Exploding Kitten, `drawCard()` | `"A"` is eliminated; Exploding Kitten is the last card of the discard pile and not in `"A"`'s hand; current player is `"B"`; turns remaining is `1` | yes |
| TC63 | 3 players, `"A"` starts, `"B"` eliminated earlier by drawing an Exploding Kitten with no Defuse, back to `"A"`, `"A"` draws non-EK | current player is `"C"` (skips dead `"B"`) | yes |
| TC64 | 3 players, `"B"` eliminated earlier by drawing an Exploding Kitten with no Defuse, back to `"A"`; `"A"` has no Defuse, top is EK | `"A"` eliminated; current player is `"C"`; turns remaining is `1` | yes |

---

## Method 12: `public void playDefuse(int reinsertIndex)`

Plays a Defuse after the current player has drawn an Exploding Kitten. The Defuse goes to the discard pile, the Exploding Kitten is put back into the draw pile at the chosen index (`0` = top, draw-pile size = bottom), and the turn ends the same way a normal draw does.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC54 | `playDefuse(0)` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes |
| TC55 | 2 players, current player `"A"` has Defuse but no Exploding Kitten, `playDefuse(0)` | throws `IllegalStateException` with message `"gameManager.defuse.noKitten"`; hand, draw pile and discard pile unchanged | yes |
| TC56 | 2 players, `"A"` draws Exploding Kitten with Defuse in hand, `playDefuse(0)` | Defuse is the last card of the discard pile; Exploding Kitten is not in `"A"`'s hand and is the top card of the draw pile; current player is `"B"` | yes |
| TC57 | 2 players, `"A"` draws Exploding Kitten with Defuse in hand, `playDefuse` at bottom (index = draw-pile size) | Exploding Kitten is the bottom card of the draw pile; Defuse is on the discard pile; current player is `"B"` | yes |
| TC58 | 2 players, `"A"` attacks `"B"`, `"B"` draws Exploding Kitten with Defuse and `playDefuse(0)` | current player is still `"B"`; turns remaining is `1` | yes |
| TC59 | 4 players, `"D"` starts, `"D"` draws Exploding Kitten with Defuse and `playDefuse(0)` | current player is `"A"` | yes |
| TC60 | 2 players, `"A"` holds 2 Defuses and draws Exploding Kitten, `playDefuse(0)` | exactly one Defuse removed from `"A"`'s hand and on the discard pile; one Defuse still in hand | yes |
| TC61 | 2 players, `"A"` draws Exploding Kitten with Defuse, `playDefuse(-1)` | throws `IllegalArgumentException` with message `"gameManager.defuse.invalidIndex"`; Exploding Kitten and Defuse still in `"A"`'s hand; discard pile unchanged | yes |
| TC210 | 2 players, `"A"` draws Exploding Kitten with Defuse, `playDefuse(<draw-pile size  1>)` (one past the bottom) | throws `IllegalArgumentException` with message `"gameManager.defuse.invalidIndex"`; Exploding Kitten still in `"A"`'s hand; discard pile unchanged | yes |
| TC62 | 2 players, `"A"` draws Exploding Kitten with Defuse, then Defuse is removed from hand, `playDefuse(0)` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; Exploding Kitten still in `"A"`'s hand | yes |

---

## Method 13: `public boolean playGambleCat()`

Custom card. Plays a Gamble Cat from the current player's hand, then picks an outcome at random (50/50, `random.nextInt(2)`): `0` = lucky, the turn ends immediately without drawing (like Skip); `1` = unlucky, the current turn only ends after two draws in a row, and no cards can be played between them. A defused Exploding Kitten counts as one of the two draws. Returns `true` if the turn ended.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC78 | `playGambleCat()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes          |
| TC79 | 3 players, current player `"A"` has no Gamble Cat, `playGambleCat()` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; hand, draw pile, discard pile and current player unchanged | yes          |
| TC80 | 2 players, `Random` always `0` (`"A"` starts, lucky), `playGambleCat()` | returns `true`; Gamble Cat is the last card of the discard pile; current player is `"B"`; draw pile unchanged | yes          |
| TC81 | 4 players, `Random` always `0` (`"A"` starts, lucky), `playGambleCat()` | returns `true`; current player is `"B"` (next seat, not `"C"` or `"D"`) | yes          |
| TC82 | 4 players, `Random` always `bound - 1` (`"D"` starts, unlucky), `playGambleCat()` | returns `false`; current player is still `"D"`; turns remaining `1`; draw pile unchanged | yes          |
| TC83 | 4 players, `"D"` unlucky, then `drawCard()` twice (top two See the Future) | after first draw: still `"D"`; after second draw: current player is `"A"` (wraps) | yes          |
| TC84 | 2 players, `"B"` unlucky and holds an Attack, `drawCard()` once, then `playAttack()` | throws `IllegalStateException` with message `"gameManager.play.mustFinishDrawing"`; still `"B"`; Attack still in hand | yes          |
| TC85 | 2 players, `"B"` unlucky, first draw Exploding Kitten with Defuse, `playDefuse(<bottom index>)`, then `drawCard()` (See the Future) | after Defuse: still `"B"`; after the second draw: current player is `"A"` | yes          |
| TC86 | 2 players, `Random` always `0`, `"A"` attacks `"B"`, `"B"` plays Gamble Cat (lucky) | returns `true`; still `"B"`; turns remaining `1` (cancels one owed turn) | yes          |
| TC87 | 2 players, `Random` always `bound - 1`, `"B"` attacks `"A"`, `"A"` plays Gamble Cat (unlucky), then `drawCard()` twice | still `"A"`; turns remaining `1` | yes          |
| TC88 | 2 players, `"B"` unlucky, then `playAttack()` before drawing | allowed; current player is `"A"`; turns remaining `2`; one `drawCard()` by `"A"` leaves `"A"` owing 1 (extra draw not passed on) | yes          |
| TC89 | 3 players, `"A"` holds 2 Gamble Cats, `playGambleCat()` | exactly one Gamble Cat removed; one still in `"A"`'s hand | yes          |
| TC90 | 2 players, `Random` is an EasyMock mock: setup returns `0` (`"A"` starts), then exactly one `nextInt(2)` returning `1`, `playGambleCat()` | returns `false`; current player is still `"A"`; mock verifies exactly one `nextInt(2)` call | yes          |
| TC91 | 2 players, `Random` is an EasyMock mock: setup returns `0` (`"A"` starts), then exactly one `nextInt(2)` returning `0`, `playGambleCat()` | returns `true`; current player is `"B"`; mock verifies exactly one `nextInt(2)` call | yes          |
| TC92 | 2 players, `"B"` unlucky, first draw See the Future, second draw Exploding Kitten with Defuse, `playDefuse(bottom)` | Defuse allowed mid-draw; Exploding Kitten is the bottom card of the draw pile; current player is `"A"` | yes          |
| TC129 | 2 players, `"A"` holds Gamble Cat, `Random` would give lucky, `"B"` plays a Nope, then `playGambleCat()` | returns `false`; current player is still `"A"`; then one `drawCard()` makes `"B"` current (no extra draw); `isNoped()` is `false` | yes          |
---

## Method 14: `public boolean isGameOver()`

True when at most one player is still alive. Extensible later for an alternate win condition without changing the UI loop.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC93 | `isGameOver()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes |
| TC94 | after `startNewGame` with 2 players, both alive | `false` | yes |
| TC95 | 2 players, `"A"` eliminated by EK without Defuse | `true` | yes |
| TC96 | 3 players, only `"A"` eliminated, `"B"` and `"C"` alive | `false` | yes |

---

## Method 15: `public Player getWinner()`

Returns the sole remaining living player. Throws if the game is not over (keeps alt-win flexibility: UI only calls this when `isGameOver()` is true).

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC97 | `getWinner()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes |
| TC98 | after start, both alive | throws `IllegalStateException` with message `"gameManager.notOver"` | yes |
| TC99 | 2 players, `"A"` eliminated | returns `"B"` | yes |
| TC100 | 3 players, `"A"` and `"B"` eliminated | returns `"C"` | yes |

## Method 16: `public int getDrawPileSize()`

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC104 | `getDrawPileSize()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes |
| TC105 | after `startNewGame` with 4 players | equals `getDrawPile().size()` | yes |
| TC106 | 2 players, See the Future on top, `drawCard()` | one less than before the draw | yes |

---

## Method 17: `public Player playSpecialCatSet()`

Alternate win. The current player plays all four special cats at once; the only other living player is eliminated and the current player wins. Only allowed when exactly two players are alive. The four cats go to the discard pile. Like other card plays, it is rejected between the two draws of an unlucky Gamble Cat.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC109 | 2 players, `"A"` current, holds all four special cats, `playSpecialCatSet()` | returns `"B"`; `"B"` eliminated; `isGameOver()` is `true`; winner is `"A"`; the 4 cats are in the discard pile and not in `"A"`'s hand | yes |
| TC110 | playSpecialCatSet() before startNewGame | throws IllegalStateException with message "gameManager.notStarted" | yes |
| TC111 | 3 players all alive, `"A"` holds all four, `playSpecialCatSet()` | throws `IllegalStateException` with message `"gameManager.catSet.needTwoPlayers"`; hand and discard pile unchanged; game not over | yes |
| TC112 | 2 players, `"A"` holds only 3 of the 4 special cats, `playSpecialCatSet()` | throws `IllegalStateException` with message `"gameManager.catSet.incomplete"`; hand and discard pile unchanged; `"B"` alive | yes |
| TC113 | 3 players, `"B"` eliminated earlier by an Exploding Kitten, back to `"A"`, `"A"` holds all four, `playSpecialCatSet()` | returns `"C"`; game over; winner is `"A"` (counts living players, not seats) | yes |
| TC114 | 4 players all alive, `"A"` holds all four, `playSpecialCatSet()` | throws `IllegalStateException` with message `"gameManager.catSet.needTwoPlayers"` | yes |
| TC115 | 2 players, `"B"` unlucky Gamble Cat, has drawn once, holds all four, `playSpecialCatSet()` | throws `IllegalStateException` with message `"gameManager.play.mustFinishDrawing"`; hand unchanged; `"A"` alive | yes |
| TC211 | 2 players, `"A"` holds a drawn Exploding Kitten with a Defuse and all four special cats, `playSpecialCatSet()` | throws `IllegalStateException` with message `"gameManager.kittenPending"`; hand and discard pile unchanged; `"B"` alive | yes |

---

## Method 18: `public void playNope(Player player)`

Any living player (not only the current player) plays a Nope from their hand. The Nope goes to the discard pile and the "noped" flag flips: one Nope stops the action that is about to happen, a second Nope stops the first Nope, and so on. A Nope cannot be played between the two draws of an unlucky Gamble Cat, since there is no action to stop.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC116 | `playNope(player)` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes          |
| TC117 | 2 players, `"A"` current, `"B"` has no Nope, `playNope(B)` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; discard pile unchanged; `isNoped()` is `false` | yes          |
| TC118 | 2 players, `"A"` current, `"B"` holds 1 Nope, `playNope(B)` | Nope is the last card of the discard pile and not in `"B"`'s hand; `isNoped()` is `true`; current player is still `"A"`; turns remaining is `1` | yes          |
| TC119 | 2 players, `"B"` holds 2 Nopes, `playNope(B)` | exactly one Nope on the discard pile; one Nope still in `"B"`'s hand | yes          |
| TC120 | 2 players, `"B"` and `"A"` each hold 1 Nope, `playNope(B)` then `playNope(A)` | `isNoped()` is `false` (a Nope on a Nope); both Nopes on the discard pile | yes          |
| TC121 | 3 players, `"B"` eliminated earlier, `"B"` holds a Nope, `playNope(B)` | throws `IllegalStateException` with message `"gameManager.nope.eliminated"`; Nope still in `"B"`'s hand; `isNoped()` is `false` | yes          |
| TC122 | 2 players, `"B"` unlucky Gamble Cat and has drawn once, `"A"` holds a Nope, `playNope(A)` | throws `IllegalStateException` with message `"gameManager.play.mustFinishDrawing"`; Nope still in `"A"`'s hand | yes          |
| TC212 | 2 players, `"A"` holds a drawn Exploding Kitten with a Defuse, `"B"` holds a Nope, `playNope(B)` | throws `IllegalStateException` with message `"gameManager.kittenPending"`; Nope remains in `"B"`'s hand; discard pile unchanged; `isNoped()` is `false` | yes |

---

## Method 19: `public boolean isNoped()`

Returns whether the action about to happen has been stopped by a Nope.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC123 | 2 players, right after `startNewGame` | `false` | yes          |
| TC124 | 2 players, `"B"` plays a Nope, then `startNewGame` again | `false` (a new game clears the flag) | yes          |
| — | after one Nope / after a Nope on a Nope | see TC118 / TC120 | —            |

The Nope state itself lives in `NopeState` (see bva-NopeState.md). These rows stay because they check it through `GameManager`.

---

## Method 19a: `public boolean wasLastPlayNoped()`

Returns whether the most recent play of a Nopeable card (`CardType.isNopeable()`) was cancelled. `GameLoop` asks this *after* a play, so it no longer has to read `isNoped()` before calling a play method.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC216 | 2 players, right after `startNewGame` | `false` | yes |
| TC217 | 2 players, `"B"` plays a Nope, then `"A"` `playAttack()` | `true` | yes |
| TC218 | 2 players, `"B"` plays a Nope, `"A"` plays a Nope back, then `playAttack()` | `false` | yes |
| TC219 | 2 players, `"B"` Nopes `"A"`'s Shuffle, then `"A"` plays a second Shuffle with no Nope | `false` (each play gets its own answer) | yes |
| TC220 | 2 players, `"B"` plays a Nope, then `"A"` `playCatPair(Tacocat, B)` | `true` (the cat path reports it too) | yes |


---

## Method 20: `public Optional<Card> playCatPair(CardType cat, Player target)`

The current player plays two matching regular cat cards (`Tacocat`, `Cattermelon`, `Beard_Cat` or `Hairy_Potato_Cat`) to steal a random card from another living player. Both cats go to the discard pile. The stolen card is picked with `random.nextInt(target hand size)` and moves into the current player's hand. Returns the stolen card, or empty if the target has no cards or the pair was Noped. The special cats are only for the alternate win and cannot be played as a pair.
The cat rules themselves (which cards count, how many are needed, the target checks, the steal) live in CatCombo (see bva-CatCombo.md). These rows stay because they check the whole play through GameManager, including the turn checks, the discard pile and Nope.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC130 | `playCatPair(Tacocat, player)` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes          |
| TC131 | 2 players, `"A"` holds 2 Attack, `playCatPair(Attack, B)` | throws `IllegalArgumentException` with message `"gameManager.cat.notACat"`; hands unchanged | yes          |
| TC132 | 2 players, `"A"` holds 2 `Special_Cat_1`, `playCatPair(Special_Cat_1, B)` | throws `IllegalArgumentException` with message `"gameManager.cat.notACat"` (special cats are only for the alternate win); hands unchanged | yes          |
| TC133 | 2 players, `"A"` holds 1 Tacocat, `playCatPair(Tacocat, B)` | throws `IllegalStateException` with message `"gameManager.catPair.needTwo"`; hands and discard pile unchanged | yes          |
| TC134 | 2 players, `"A"` holds 2 Tacocat, `playCatPair(Tacocat, A)` | throws `IllegalArgumentException` with message `"gameManager.cat.targetSelf"`; hands unchanged | yes          |
| TC135 | 3 players, `"B"` eliminated earlier, `"A"` holds 2 Tacocat, `playCatPair(Tacocat, B)` | throws `IllegalStateException` with message `"gameManager.cat.targetEliminated"`; hands unchanged | yes          |
| TC136 | 2 players, `"B"` unlucky Gamble Cat and has drawn once, `"B"` holds 2 Tacocat, `playCatPair(Tacocat, A)` | throws `IllegalStateException` with message `"gameManager.play.mustFinishDrawing"`; hands unchanged | yes          |
| TC213 | 2 players, `"A"` holds a drawn Exploding Kitten with a Defuse and 2 Tacocat, `playCatPair(Tacocat, B)` | throws `IllegalStateException` with message `"gameManager.kittenPending"`; hands and discard pile unchanged | yes |
| TC137 | 2 players, `Random` always `0`, `"A"` holds 2 Tacocat, `playCatPair(Tacocat, B)` | returns `"B"`'s first card; that card moved to `"A"`'s hand; `"B"` has one fewer card; both Tacocats on the discard pile; current player is still `"A"`; turns remaining `1` | yes          |
| TC138 | 2 players, `Random` always `bound - 1`, `"A"` holds 2 Tacocat, `playCatPair(Tacocat, B)` | returns `"B"`'s last card; that card moved to `"A"`'s hand | yes          |
| TC139 | 2 players, `"A"` holds 3 Tacocat, `playCatPair(Tacocat, B)` | exactly 2 Tacocats on the discard pile; 1 still in `"A"`'s hand | yes          |
| TC140 | 2 players, `"B"`'s hand is empty, `"A"` holds 2 Tacocat, `playCatPair(Tacocat, B)` | returns empty; both Tacocats on the discard pile; `"A"` gets no card | yes          |
| TC141 | 2 players, `"A"` holds 2 Tacocat, `"B"` plays a Nope, then `playCatPair(Tacocat, B)` | returns empty; both Tacocats on the discard pile; `"B"`'s hand unchanged; `isNoped()` is `false` | yes          |
| TC142 | 2 players, `"A"` holds 2 Tacocat, `"B"` plays a Nope, `"A"` plays a Nope back, then `playCatPair(Tacocat, B)` | the steal happens: `"B"` has one fewer card; `isNoped()` is `false` | yes          |

---

## Method 21: `public Optional<Card> playCatTriple(CardType cat, Player target, CardType wanted)`

The current player plays three matching regular cat cards and names a card type they want from another living player. If the target holds that type, one card of it moves to the current player's hand. If not, nothing is taken. All three cats go to the discard pile. Returns the card taken, or empty if the target had none or the triple was Noped. Uses the same checks as `playCatPair` for the game state, the cat type and the target (see TC130–TC136).

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC143 | `playCatTriple(Tacocat, player, Defuse)` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes          |
| TC144 | 2 players, `"A"` holds 3 Attack, `playCatTriple(Attack, B, Defuse)` | throws `IllegalArgumentException` with message `"gameManager.cat.notACat"`; hands unchanged | yes          |
| TC145 | 2 players, `"A"` holds 2 Tacocat, `playCatTriple(Tacocat, B, Defuse)` | throws `IllegalStateException` with message `"gameManager.catTriple.needThree"`; hands and discard pile unchanged | yes          |
| TC146 | 2 players, `"A"` holds 3 Tacocat, `playCatTriple(Tacocat, A, Defuse)` | throws `IllegalArgumentException` with message `"gameManager.cat.targetSelf"`; hands unchanged | yes          |
| TC147 | 2 players, `"A"` holds 3 Tacocat, `"B"` holds a Defuse, `playCatTriple(Tacocat, B, Defuse)` | returns a Defuse; it moved from `"B"`'s hand to `"A"`'s; all three Tacocats on the discard pile; current player is still `"A"` | yes          |
| TC148 | 2 players, `"A"` holds 3 Tacocat, `"B"` holds 2 Defuse, `playCatTriple(Tacocat, B, Defuse)` | exactly one Defuse taken; `"B"` still holds one | yes          |
| TC149 | 2 players, `"A"` holds 3 Tacocat, `"B"` holds no Attack, `playCatTriple(Tacocat, B, Attack)` | returns empty; all three Tacocats on the discard pile; `"B"`'s hand unchanged | yes          |
| TC150 | 2 players, `"A"` holds 4 Tacocat, `playCatTriple(Tacocat, B, Defuse)` | exactly 3 Tacocats on the discard pile; 1 still in `"A"`'s hand | yes          |
| TC151 | 2 players, `"A"` holds 3 Tacocat, `"B"` holds a Defuse and plays a Nope, then `playCatTriple(Tacocat, B, Defuse)` | returns empty; all three Tacocats on the discard pile; `"B"` still holds the Defuse; `isNoped()` is `false` | yes          |
| TC214 | 2 players, `"A"` holds a drawn Exploding Kitten with a Defuse and 3 Tacocat, `playCatTriple(Tacocat, B, Defuse)` | throws `IllegalStateException` with message `"gameManager.kittenPending"`; hands and discard pile unchanged | yes |

---

## Method 22: `public void playSkip()`

Plays a Skip from the current player's hand. The Skip goes to the discard pile and **one owed turn ends without drawing** (same turn-end path as a lucky Gamble Cat: `turnManager.endTurn()`). If the player still owes turns (e.g. under Attack), they stay current with one fewer turn; otherwise the next **living** player becomes current. A Noped Skip is discarded but has no turn effect. Rejected between the two draws of an unlucky Gamble Cat (`mustFinishDrawing`).

Deck supply (to match base Exploding Kittens / the example repo): **4 Skip** cards in `startingCards()`, dealt like Attack/Shuffle (hands may include Skip; across handspile: 4 Skip).

##### Steps 1–3 (intermediate)

| Step | Input / partition | Output / effect |
|------|-------------------|-----------------|
| Step 1 | current player holds Skip; game started | Skip discarded; one owed turn ended; no draw |
| Step 2 | game state | void / `IllegalStateException` |
| Step 3 | not started; no Skip; normal turn (owe 1); under Attack (owe 2); wrap last seat; next seat dead; 2 Skips in hand; Noped / Nope-on-Nope; mid unlucky draw; unlucky extra-draw set but not yet mid-draw | see Step 4 |

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC156 | `playSkip()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes |
| TC157 | 3 players, current player `"A"` has no Skip, `playSkip()` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; hand, discard pile and current player unchanged | yes |
| TC158 | 2 players, `"A"` holds 1 Skip, `playSkip()` | Skip removed from `"A"`'s hand and is the last card of the discard pile; current player is `"B"`; turns remaining is `1`; draw pile unchanged | yes |
| TC159 | 4 players, `Random` always `0` (`"A"` starts), `"A"` holds 1 Skip, `playSkip()` | current player is `"B"` (next seat, not `"C"` or `"D"`); turns remaining is `1`; draw pile unchanged | yes |
| TC160 | 4 players, `Random` always `bound - 1` (`"D"` starts), `"D"` holds 1 Skip, `playSkip()` | current player is `"A"` (wraps from last seat); turns remaining is `1` | yes |
| TC161 | 3 players, `"A"` holds 2 Skips, `playSkip()` | exactly one Skip removed; one still in `"A"`'s hand; one Skip on the discard pile | yes |
| TC162 | 2 players, `"A"` attacks `"B"`, `"B"` holds Skip, `playSkip()` | current player is still `"B"`; turns remaining is `1` (cancels one owed turn; no draw) | yes |
| TC163 | 2 players, `"A"` attacks `"B"`, `"B"` plays Skip then Skip again | after first Skip: still `"B"`, turns remaining `1`; after second Skip: current player is `"A"`; turns remaining `1` | yes |
| TC164 | 3 players, `"B"` eliminated earlier by drawing an Exploding Kitten with no Defuse, back to `"A"`, `"A"` holds Skip, `playSkip()` | current player is `"C"` (skips dead `"B"`); draw pile unchanged | yes |
| TC165 | 2 players, `"B"` unlucky Gamble Cat and has drawn once, `"B"` holds Skip, `playSkip()` | throws `IllegalStateException` with message `"gameManager.play.mustFinishDrawing"`; Skip still in hand; still `"B"` | yes |
| TC166 | 2 players, `"B"` unlucky Gamble Cat (extra draw set, no draw yet), `"B"` holds Skip, `playSkip()` | Skip on discard pile; extra-draw / mid-draw cleared; turn ends like a normal Skip (current player is `"A"`; turns remaining `1`); draw pile unchanged | yes |
| TC167 | 2 players, `"A"` holds Skip, `"B"` plays a Nope, then `playSkip()` | Skip is on the discard pile and not in `"A"`'s hand; current player is still `"A"`; turns remaining is `1`; `isNoped()` is `false` | yes |
| TC168 | 2 players, `"A"` holds Skip, `"B"` plays a Nope, `"A"` plays a Nope back, then `playSkip()` | the Skip happens: current player is `"B"`; turns remaining is `1`; `isNoped()` is `false` | yes |


---

## Method 23: `public void playKittyLitter()`

Plays a Kitty Litter (custom card) from the current player's hand. The Kitty Litter goes to the discard pile and the **top card of the draw pile moves to the bottom**. Nobody sees the card. The turn does **not** end, so turns remaining and current player stay the same. A Noped Kitty Litter is discarded but the draw pile is unchanged. Rejected between the two draws of an unlucky Gamble Cat (`mustFinishDrawing`).

##### Steps 1–3 (intermediate)

| Step | Input / partition | Output / effect |
|------|-------------------|-----------------|
| Step 1 | current player holds Kitty Litter; game started | Kitty Litter discarded; top card of draw pile moved to bottom; turn continues |
| Step 2 | game state | void / `IllegalStateException` |
| Step 3 | not started; no Kitty Litter; normal turn; under Attack (owe 2); 2 Kitty Litters in hand; Noped / Nope-on-Nope; mid unlucky draw | see Step 4 |

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC169 | `playKittyLitter()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes          |
| TC170 | 3 players, current player `"A"` has no Kitty Litter, `playKittyLitter()` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; hand, draw pile and discard pile unchanged | yes          |
| TC171 | 2 players, `"A"` holds 1 Kitty Litter, `playKittyLitter()` | Kitty Litter removed from `"A"`'s hand and is the last card of the discard pile; old top card is now the last card of the draw pile; every other card moves up by one; draw pile size unchanged | yes          |
| TC172 | 2 players, `"A"` holds 1 Kitty Litter, `playKittyLitter()` | current player is still `"A"`; turns remaining is still `1` | yes          |
| TC173 | 2 players, `"A"` attacks `"B"`, `"B"` holds Kitty Litter, `playKittyLitter()` | current player is still `"B"`; turns remaining is still `2` | yes          |
| TC174 | 3 players, `"A"` holds 2 Kitty Litters, `playKittyLitter()` | exactly one Kitty Litter removed; one still in `"A"`'s hand | yes          |
| TC175 | 2 players, `"B"` unlucky Gamble Cat and has drawn once, `"B"` holds Kitty Litter, `playKittyLitter()` | throws `IllegalStateException` with message `"gameManager.play.mustFinishDrawing"`; Kitty Litter still in hand; draw pile unchanged | yes          |
| TC176 | 2 players, `"A"` holds Kitty Litter, `"B"` plays a Nope, then `playKittyLitter()` | Kitty Litter is on the discard pile; draw pile order unchanged; `isNoped()` is `false` | yes          |
| TC177 | 2 players, `"A"` holds Kitty Litter, `"B"` plays a Nope, `"A"` plays a Nope back, then `playKittyLitter()` | the effect happens: old top card is now at the bottom of the draw pile; `isNoped()` is `false` | yes          |

---

## Method 24: `public void playBombSquadCat()`

Plays a Bomb Squad Cat (custom card) from the current player's hand. The card goes to the discard pile and arms a single charge that protects the current player on their **next draw only**; playing it has no other immediate effect and does not end the turn. If that draw is an Exploding Kitten, Bomb Squad Cat itself acts as the Defuse (see TC186–TC193): the kitten waits in the player's hand and is resolved by `playDefuse(int)`, which for a Bomb-Squad-triggered kitten requires and consumes **no** Defuse card — Bomb Squad Cat wins even if the player also holds a Defuse. The charge expires after any first draw, or when the turn (or first owed turn) ends without drawing. It cannot be Noped and cannot stack. Player-facing rule: `docs/design/README.md`.

Deck supply: **2 Bomb_Squad_Cat** cards in `startingCards()`, dealt like the other action cards (can be in starting hands; across handspile: 2 Bomb_Squad_Cat).

##### Steps 1–3 (intermediate)

| Step | Input / partition | Output / effect |
|------|-------------------|-----------------|
| Step 1 | current player holds Bomb Squad Cat; game started; no charge armed; no kitten waiting; not mid-draw | Bomb Squad Cat discarded; charge armed; turn continues |
| Step 2 | game state ( later `drawCard()` / `playDefuse(int)` / turn-ending plays) | void / `IllegalStateException` / `IllegalArgumentException` on bad reinsert index |
| Step 3 | not started; no Bomb Squad Cat; already armed; kitten waiting (normal or Bomb-Squad-triggered); mid unlucky draw; pending Nope; next draw normal / Exploding Kitten with 0 or ≥1 Defuse; reinsert at top / bottom / out of range; expiry by Skip / Reverse / Attack / lucky Gamble Cat; no expiry by Shuffle / See the Future; second Bomb Squad Cat after expiry; under Attack (2 draws); unlucky Gamble Cat before / between draws; 4 players; new game | see Step 4 |

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC178 | `playBombSquadCat()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes |
| TC179 | 3 players, current player `"A"` has no Bomb Squad Cat, `playBombSquadCat()` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; hand, discard pile and current player unchanged; `isBombSquadArmed()` is `false` | yes |
| TC180 | 2 players, `"A"` holds 1 Bomb Squad Cat, `playBombSquadCat()` | Bomb Squad Cat removed from `"A"`'s hand and is the last card of the discard pile; current player is still `"A"`; turns remaining is `1`; draw pile unchanged; `isBombSquadArmed()` is `true` | yes |
| TC181 | 3 players, `"A"` holds 2 Bomb Squad Cats, `playBombSquadCat()` | exactly one Bomb Squad Cat removed; one still in `"A"`'s hand; one on the discard pile; `isBombSquadArmed()` is `true` | yes |
| TC182 | 2 players, `"A"` holds 2 Bomb Squad Cats, `playBombSquadCat()` then `playBombSquadCat()` again | second play throws `IllegalStateException` with message `"gameManager.bombSquad.alreadyArmed"`; second Bomb Squad Cat still in `"A"`'s hand; only one on the discard pile; `isBombSquadArmed()` is still `true` | yes |
| TC183 | 2 players, `"A"` draws an Exploding Kitten with a Defuse in hand (kitten waiting), `"A"` holds Bomb Squad Cat, `playBombSquadCat()` | throws `IllegalStateException` with message `"gameManager.kittenPending"`; Bomb Squad Cat and Exploding Kitten still in `"A"`'s hand; discard pile unchanged | yes |
| TC184 | 2 players, `"B"` unlucky Gamble Cat and has drawn once, `"B"` holds Bomb Squad Cat, `playBombSquadCat()` | throws `IllegalStateException` with message `"gameManager.play.mustFinishDrawing"`; Bomb Squad Cat still in hand; still `"B"` | yes |
| TC185 | 2 players, `"A"` holds Bomb Squad Cat, `"B"` plays a Nope, then `playBombSquadCat()` | Bomb Squad Cat is on the discard pile; `isBombSquadArmed()` is `true` (a pending Nope does not cancel it); `isNoped()` is `false`; current player is still `"A"` | yes |
| TC186 | 2 players, `"A"` has no Defuse, arms Bomb Squad Cat, top card is Exploding Kitten, `drawCard()` | returns the Exploding Kitten; it is in `"A"`'s hand; `"A"` is alive; current player is still `"A"`; `isBombSquadArmed()` is `false` | yes |
| TC187 | 2 players, `"A"` holds a Defuse, arms Bomb Squad Cat, draws Exploding Kitten, then `playDefuse(0)` | Exploding Kitten is the top card of the draw pile; the Defuse is still in `"A"`'s hand and no Defuse is on the discard pile (Bomb Squad Cat wins); current player is `"B"` | yes |
| TC188 | 2 players, `"A"` has no Defuse, Bomb-Squad-triggered Exploding Kitten waiting, `playDefuse(0)` | Exploding Kitten is the top card of the draw pile and not in `"A"`'s hand; no Defuse on the discard pile; current player is `"B"`; turns remaining is `1` | yes |
| TC189 | 2 players, `"A"` has no Defuse, Bomb-Squad-triggered Exploding Kitten waiting, `playDefuse` at bottom (index = draw-pile size) | Exploding Kitten is the bottom card of the draw pile; current player is `"B"` | yes |
| TC190 | 2 players, `"A"` has no Defuse, Bomb-Squad-triggered Exploding Kitten waiting, `playDefuse(-1)` | throws `IllegalArgumentException` with message `"gameManager.defuse.invalidIndex"`; Exploding Kitten still in `"A"`'s hand; `"A"` still alive and current | yes |
| TC191 | 2 players, Bomb-Squad-triggered Exploding Kitten waiting, `"A"` holds a second Bomb Squad Cat, `playBombSquadCat()` | throws `IllegalStateException` with message `"gameManager.kittenPending"`; second Bomb Squad Cat and Exploding Kitten still in `"A"`'s hand | yes |
| TC192 | 2 players, Bomb-Squad-triggered Exploding Kitten waiting, `"A"` holds Shuffle, `playShuffle()` | throws `IllegalStateException` with message `"gameManager.kittenPending"`; Shuffle still in hand; draw pile unchanged; Exploding Kitten still in `"A"`'s hand | yes |
| TC193 | 2 players, Bomb-Squad-triggered Exploding Kitten waiting, `drawCard()` | throws `IllegalStateException` with message `"gameManager.kittenPending"`; draw pile unchanged; Exploding Kitten still in `"A"`'s hand | yes |
| TC194 | 2 players, `"A"` arms Bomb Squad Cat, top card is See the Future, `drawCard()` | drawn card is in `"A"`'s hand; current player is `"B"`; `isBombSquadArmed()` is `false` | yes |
| TC195 | 2 players, `"A"` arms Bomb Squad Cat and draws See the Future, then `"B"` (no Defuse) draws an Exploding Kitten | `"B"` is eliminated (the charge does not protect the next player); Exploding Kitten is on the discard pile; current player is `"A"` | yes |
| TC196 | 2 players, `"A"` arms Bomb Squad Cat and holds Skip, `playSkip()` | current player is `"B"`; `isBombSquadArmed()` is `false` (turn ended without drawing) | yes |
| TC197 | 2 players, `"A"` arms Bomb Squad Cat and holds Attack, `playAttack()` | current player is `"B"`; turns remaining is `2`; `isBombSquadArmed()` is `false` | yes |
| TC198 | 2 players, `Random` always `0` (`"A"` starts, lucky), `"A"` arms Bomb Squad Cat and holds Gamble Cat, `playGambleCat()` | returns `true`; current player is `"B"`; `isBombSquadArmed()` is `false` | yes |
| TC199 | 2 players, `"A"` arms Bomb Squad Cat and holds Shuffle, `playShuffle()` | current player is still `"A"`; turns remaining is `1`; `isBombSquadArmed()` is still `true` | yes |
| TC200 | 2 players, `"A"` arms Bomb Squad Cat and holds See the Future, `playSeeTheFuture()` | returns the top 3 cards; draw pile unchanged; `isBombSquadArmed()` is still `true` | yes |
| TC201 | 2 players, `"A"` holds 2 Bomb Squad Cats, arms one, plays Skip (charge expires), `"B"` draws See the Future, back to `"A"`, `playBombSquadCat()` | second Bomb Squad Cat is on the discard pile; `isBombSquadArmed()` is `true`; current player is still `"A"` | yes |
| TC202 | 2 players, `"A"` attacks `"B"`, `"B"` has no Defuse and arms Bomb Squad Cat, `"B"` draws Exploding Kitten, `playDefuse(0)` | after the draw the kitten waits in `"B"`'s hand; after `playDefuse(0)`: current player is still `"B"`; turns remaining is `1` (one owed turn used) | yes |
| TC203 | 2 players, `"A"` attacks `"B"`, `"B"` has no Defuse and arms Bomb Squad Cat, top two cards are See the Future then Exploding Kitten, `"B"` draws twice | after first draw: still `"B"`, `isBombSquadArmed()` is `false`; after second draw: `"B"` is eliminated; current player is `"A"`; turns remaining is `1` | yes |
| TC204 | 2 players, `"B"` has no Defuse, arms Bomb Squad Cat, plays Gamble Cat (unlucky), draws Exploding Kitten, `playDefuse` at bottom, then draws See the Future | after the Defuse: still `"B"` (defused kitten counts as the first of the two draws); after the second draw: current player is `"A"` | yes |
| TC205 | 2 players, `"B"` plays Gamble Cat (unlucky), then arms Bomb Squad Cat before drawing, top card is Exploding Kitten, `drawCard()` | Exploding Kitten is in `"B"`'s hand; `"B"` is alive; current player is still `"B"`; `isBombSquadArmed()` is `false` | yes |
| TC206 | 4 players, `Random` always `bound - 1` (`"D"` starts), `"D"` holds Bomb Squad Cat, `playBombSquadCat()` | current player is still `"D"`; turns remaining is `1`; `isBombSquadArmed()` is `true` | yes |
| TC207 | 2 players, `"A"` arms Bomb Squad Cat, then `startNewGame(List.of("A", "B"))` again | `isBombSquadArmed()` is `false`; `getDiscardPile()` is empty (a charge does not carry into a new game) | yes |
| TC215 | 2 players, `"A"` arms Bomb Squad Cat, draws an Exploding Kitten and `playDefuse(0)`; then `"B"` (holding the Defuse dealt to them) draws that Exploding Kitten and `playDefuse(0)` | `"B"` has no Defuse left and one Defuse is on the discard pile (the charge was used up by `"A"`'s defuse and does not stand in for `"B"`'s) | yes |

---

## Method 25: `public boolean isBombSquadArmed()`

Returns whether the current player has an armed Bomb Squad Cat charge (for the UI to remind the player). Other armed/expired states are asserted through this getter in TC180–TC207.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC208 | `isBombSquadArmed()` before `startNewGame` | `false` | yes |
| TC209 | `isBombSquadArmed()` after `startNewGame(List.of("A", "B"))`, no Bomb Squad Cat played | `false` | yes |

---

## Method 26: `public void playReverse()`

Plays a Reverse from the current player's hand. The Reverse goes to the discard pile, **seating direction flips immediately**, then **one owed turn ends without drawing** (same turn-end path as Skip: `cancelExtraDraw()` + `endTurnWithoutDrawing(turnManager::endTurn)`). If the player still owes turns (e.g. under Attack), they stay current with one fewer turn and the flipped direction applies to later advances; otherwise the next **living** player in the new direction becomes current. A Noped Reverse is discarded but neither flips direction nor ends a turn. Rejected between the two draws of an unlucky Gamble Cat (`mustFinishDrawing`).

Deck supply: **4 Reverse** cards in `startingCards()`, dealt like Skip.

##### Steps 1–3 (intermediate)

| Step | Input / partition | Output / effect |
|------|-------------------|-----------------|
| Step 1 | current player holds Reverse; game started | Reverse discarded; direction flipped; one owed turn ended; no draw |
| Step 2 | game state | void / `IllegalStateException` |
| Step 3 | not started; no Reverse; normal turn (owe 1); under Attack (owe 2); wrap in new direction; next seat dead in new direction; 2 Reverses in hand; double Reverse; Noped / Nope-on-Nope; mid unlucky draw; unlucky extra-draw set but not yet mid-draw; Bomb Squad armed | see Step 4 |

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC221 | `playReverse()` before `startNewGame` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes |
| TC222 | 3 players, current player `"A"` has no Reverse, `playReverse()` | throws `IllegalStateException` with message `"gameManager.play.notInHand"`; hand, discard pile, current player and direction unchanged | yes |
| TC223 | 2 players, `"A"` holds 1 Reverse, `playReverse()` | Reverse removed from `"A"`'s hand and is the last card of the discard pile; current player is `"B"`; turns remaining is `1`; draw pile unchanged; direction is `-1` | yes |
| TC224 | 4 players, `Random` always `0` (`"A"` starts), `"A"` holds 1 Reverse, `playReverse()` | current player is `"D"` (counter-clockwise next, not `"B"`); turns remaining is `1`; direction is `-1`; draw pile unchanged | yes |
| TC225 | 4 players, `Random` always `bound - 1` (`"D"` starts), `"D"` holds 1 Reverse, `playReverse()` | current player is `"C"`; turns remaining is `1`; direction is `-1` | yes |
| TC226 | 3 players, `"A"` holds 2 Reverses, `playReverse()` | exactly one Reverse removed; one still in `"A"`'s hand; one Reverse on the discard pile | yes |
| TC227 | 2 players, `"A"` attacks `"B"`, `"B"` holds Reverse, `playReverse()` | current player is still `"B"`; turns remaining is `1`; direction is `-1` (flip even while staying for the remaining owed turn) | yes |
| TC228 | 2 players, `"A"` attacks `"B"`, `"B"` plays Reverse then Reverse again | after first Reverse: still `"B"`, turns remaining `1`, direction `-1`; after second Reverse: current player is `"A"`; turns remaining `1`; direction is `+1` | yes |
| TC229 | 4 players, `"A"` plays Reverse (current becomes `"D"`, direction `-1`), then `"D"` plays Reverse | after second Reverse: current player is `"A"`; direction is `+1` | yes |
| TC230 | 3 players, `"B"` eliminated earlier by drawing an Exploding Kitten with no Defuse, back to `"A"`, `"A"` holds Reverse, `playReverse()` | current player is `"C"` (from `"A"`, counter-clockwise wraps to `"C"`, skipping dead `"B"` if needed); draw pile unchanged; direction is `-1` | yes |
| TC231 | 3 players, `"B"` eliminated, `"C"` is current and holds Reverse, `playReverse()` | current player is `"A"` (from `"C"`, step `-1` lands on dead `"B"`, then skips to `"A"`); direction is `-1` | yes |
| TC232 | 2 players, `"B"` unlucky Gamble Cat and has drawn once, `"B"` holds Reverse, `playReverse()` | throws `IllegalStateException` with message `"gameManager.play.mustFinishDrawing"`; Reverse still in hand; still `"B"`; direction unchanged | yes |
| TC233 | 2 players, `"B"` unlucky Gamble Cat (extra draw set, no draw yet), `"B"` holds Reverse, `playReverse()` | Reverse on discard pile; extra-draw / mid-draw cleared; turn ends like a normal Reverse (current player is `"A"`; turns remaining `1`); direction is `-1`; draw pile unchanged | yes |
| TC234 | 2 players, `"A"` holds Reverse, `"B"` plays a Nope, then `playReverse()` | Reverse is on the discard pile and not in `"A"`'s hand; current player is still `"A"`; turns remaining is `1`; direction is still `+1` (Noped Reverse never flips); `isNoped()` is `false` | yes |
| TC235 | 2 players, `"A"` holds Reverse, `"B"` plays a Nope, `"A"` plays a Nope back, then `playReverse()` | the Reverse happens: current player is `"B"`; turns remaining is `1`; direction is `-1`; `isNoped()` is `false` | yes |
| TC236 | 2 players, `"A"` arms Bomb Squad Cat and holds Reverse, `playReverse()` | current player is `"B"`; `isBombSquadArmed()` is `false` (turn ended without drawing); direction is `-1` | yes |

---

## Method 27: `public int getDirection()`

Returns the seating step: `+1` clockwise (default after `startNewGame`), `-1` after an odd number of successful Reverse plays since start.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC237 | `new GameManager().getDirection()` | throws `IllegalStateException` with message `"gameManager.notStarted"` | yes |
| TC238 | `getDirection()` after `startNewGame(List.of("A", "B"))` | `+1` | yes |
| TC239 | `getDirection()` after a successful `playReverse()` | `-1` | yes (implemented in TC223) |
