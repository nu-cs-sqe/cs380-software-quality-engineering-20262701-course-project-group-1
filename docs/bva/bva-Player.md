# BVA Analysis for `Player`

This file holds the BVA analysis for every public method of the `Player` class. Each public method has its own `## Method N:` section; new methods append a new section as the class grows.

Made with assistance from GenAI.

---

## Method 1: `public Player(String name)`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `new Player("A")` | `getName()` is `"A"`; `isAlive()` is `true`; `getHand()` is empty | yes |

---

## Method 2: `public String getName()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC2 | `new Player("A").getName()` | `"A"` | yes (implemented in TC1) |
| TC3 | `new Player("B").getName()` | `"B"` | yes |

---

## Method 3: `public boolean isAlive()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC4 | `new Player("A").isAlive()` | `true` | yes (implemented in TC1) |

---

## Method 4: `public void addCard(Card card)`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC5 | `addCard(new Card(CardType.See_The_Future))` on empty hand | `getHand()` size is `1` | yes |

---

## Method 5: `public List<Card> getHand()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC6 | `new Player("A").getHand()` | empty list | yes (implemented in TC1) |
| TC7 | `getHand()` after one `addCard` | size `1` | yes (implemented in TC5) |
| TC8 | `getHand().clear()` after one `addCard` | later `getHand()` size unchanged | yes |

---

## Method 6: `public Card removeCardOfType()`

##### All-combination or each-choice: each-choice
| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC9 | `hand [Defuse], removeCardOfType(Defuse)` | returns that card; hand is empty | yes  |
| TC10 | `hand [STF, Defuse, Defuse], removeCardOfType(Defuse)` | returns the first Defuse; hand is` [STF, Defuse]` | yes |
| TC11 | `hand [STF], removeCardOfType(Defuse)` | throws IllegalStateException "player.card.notInHand"; hand unchanged | yes |

---

## Method 7: `public void eliminate()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC12 | alive player, `eliminate()` once | `isAlive()` is `false` | yes          |
| TC13 | player already eliminated, `eliminate()` again | `isAlive()` is still `false`; no exception | yes          |

---

## Method 8: `public boolean hasCard(CardType type)`

hasCard now returns countOf(type) > 0

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC14 | empty hand, `hasCard(Defuse)` | `false` | yes |
| TC15 | hand `[Defuse]`, `hasCard(Defuse)` | `true` | yes |
| TC16 | hand `[STF, Attack, Defuse]`, `hasCard(Defuse)` (match is last) | `true` | yes |
| TC17 | hand `[STF, Attack]`, `hasCard(Defuse)` | `false` | yes |

## Method 9: `public int countOf(CardType type)`

Counts the cards of one type in the hand. It replaces the private copies that `CatCombo` and `GameLoop` each had (Clean Code Ch. 3 DRY).

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC18 | empty hand, `countOf(Tacocat)` | `0` | yes |
| TC19 | hand `[Tacocat, Defuse, Tacocat]`, `countOf(Tacocat)` | `2` (only matching cards count) | yes |
| TC20 | hand `[Defuse, Attack]`, `countOf(Tacocat)` | `0` | yes |