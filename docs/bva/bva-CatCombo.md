## Method 1: `void requirePlayable(Player current, CardType cat, Size size, Player target)`

Throws if the combo can't be played; otherwise does nothing. Checks run in this order: the card is a regular cat, the
player has enough of it, the target is another player, the target is still alive.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `ATTACK`, `PAIR`, player holds 2 Attack | `IllegalArgumentException` "gameManager.cat.notACat" | yes |
| TC2 | `SPECIAL_CAT_1` (an elemental cat), `PAIR`, player holds 2 | `IllegalArgumentException` "gameManager.cat.notACat" | yes |
| TC3 | `TACOCAT`, `PAIR`, player holds 1 (one below the boundary) | `IllegalStateException` "gameManager.catPair.needTwo" | yes |
| TC4 | `TACOCAT`, `TRIPLE`, player holds 2 (one below the boundary) | `IllegalStateException` "gameManager.catTriple.needThree" | yes |
| TC5 | `TACOCAT`, `PAIR`, player holds 2, target is the player | `IllegalArgumentException` "gameManager.cat.targetSelf" | yes |
| TC6 | `TACOCAT`, `PAIR`, player holds 2, target is eliminated | `IllegalStateException` "gameManager.cat.targetEliminated" | yes |
| TC7 | `TACOCAT`, `PAIR`, player holds exactly 2, live target | no exception | yes |
| TC8 | `BEARD_CAT`, `TRIPLE`, player holds exactly 3, live target | no exception | yes |

## Method 2: `List<Card> removeCats(Player current, CardType cat, Size size)`

Takes `size` cards of `cat` out of the player's hand and returns them. `requirePlayable` has already checked there are
enough.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC9 | `PAIR` of `TACOCAT` from a hand of 3 Tacocat and 1 Defuse | returns 2 Tacocat; hand keeps 1 Tacocat and the Defuse | yes |
| TC10 | `TRIPLE` of `CATTERMELON` from a hand of exactly 3 | returns 3 cards; hand is empty | yes |

## Method 3: `Optional<Card> stealRandom(Player current, Player target)`

Moves one random card from the target to the current player.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC11 | target hand empty | `Optional.empty()`; current player's hand unchanged | yes |
| TC12 | `Random` always `0`, target holds Defuse, Attack | returns Defuse; current player gains Defuse; target keeps only Attack | yes |
| TC13 | `Random` always `bound - 1`, target holds Defuse, Attack | returns Attack; current player gains Attack; target keeps only Defuse | yes |

The boundaries are the empty hand and the first and last index the random pick can land on.

## Method 4: `Optional<Card> takeNamed(Player current, Player target, CardType wanted)`

Moves one card of the named type from the target to the current player.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC14 | target holds 2 Defuse and 1 Nope, wanted Defuse | returns Defuse; current player gains 1; target keeps 1 Defuse and the Nope | yes |
| TC15 | target holds only Nope, wanted Defuse | `Optional.empty()`; both hands unchanged | yes |