# BVA Analysis for `StartingDeck`

This file holds the BVA analysis for `StartingDeck`, which builds the cards for a new game. It was extracted from `GameManager` (Clean Code Ch. 10, single responsibility). The class is package-private because only `GameManager` uses it, but it is part of the game logic, so every method it offers is analyzed here.

Supply: 10 See_The_Future, 5 Attack, 4 Skip, 4 Reverse, 5 Shuffle, 4 Gamble_Cat, 4 Nope, 4 Kitty_Litter, 2 Bomb_Squad_Cat, 4 each of Tacocat, Cattermelon, Beard_Cat and Hairy_Potato_Cat (58 non-Defuse cards), and 6 Defuse. After dealing, `(n-1)` Exploding Kittens and one of each special cat are added. Draw-pile size is `58 - 5n + (6 - n) + (n - 1) + 4`, so 57 for 2 players, 52 for 3 and 47 for 4.

Made with assistance from GenAI.

---

## Method 1: `Deck deal(List<Player> players)`

Deals every player 5 non-Defuse cards and 1 Defuse, then returns the shuffled draw pile. `GameManager.startNewGame` has already checked that there are 2 to 4 players.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `deal` with 2 players | each hand has 6 cards: exactly 1 Defuse and no Exploding Kitten | yes |
| TC2 | `deal` with 2 players | draw pile has 57 cards: 1 Exploding Kitten, 4 Defuse and exactly one of each special cat | yes |
| TC3 | `deal` with 4 players | draw pile has 47 cards: 3 Exploding Kittens and 2 Defuse | yes |
| TC4 | `deal` with 4 players | each hand has 6 cards, no Exploding Kitten and no special cat | yes |
| TC5 | `deal` with 3 players | hands and draw pile together hold 10 See_The_Future, 5 Attack, 4 Skip, 4 Reverse, 5 Shuffle, 4 Gamble_Cat, 4 Nope, 4 Kitty_Litter, 2 Bomb_Squad_Cat, 4 of each regular cat, 6 Defuse and 2 Exploding Kittens | yes |
| TC6 | `Random` always `0` (a shuffle moves the top card to the bottom), `deal` with 2 players | the second player's hand has exactly 1 Attack (the cards were shuffled before dealing) | yes |
| TC7 | `Random` always `0`, `deal` with 2 players | the bottom card of the draw pile is Attack, not a special cat (the pile was shuffled after the Exploding Kittens and special cats were added) | yes |

The boundaries are the player counts (2 is the minimum, 4 the maximum, 3 the middle) and the two shuffles. Invalid player counts aren't rows here, because GameManager.startNewGame rejects them before deal is called; GameManager TC4–TC6 already cover that.