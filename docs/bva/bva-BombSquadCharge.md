# BVA Analysis for `BombSquadCharge`

This file holds the BVA analysis for `BombSquadCharge`, the charge a Bomb Squad Cat arms. It was extracted from `GameManager` (Clean Code Ch. 10, cohesion): the two flags `bombSquadArmed` and `bombSquadDefusePending` always changed together, so their rules now live in one class. The class is package-private because only `GameManager` uses it, but it is part of the game logic, so every method it offers is analyzed here.

The charge is in one of three states: none, armed (the next draw is protected) or defuse pending (it absorbed an Exploding Kitten that the player still has to put back). `GameManager` still decides when each method is called; GameManager's BVA (TC178–TC209, TC215) covers that.

Made with assistance from GenAI.

---

## Method 1: `boolean isArmed()` and `void arm()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | new charge, `isArmed()` | `false` | yes |
| TC2 | new charge, `arm()`, then `isArmed()` | `true` | yes |

## Method 2: `void requireNotArmed()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC3 | new charge, `requireNotArmed()` | no exception | yes |
| TC4 | armed charge, `requireNotArmed()` | `IllegalStateException` "gameManager.bombSquad.alreadyArmed" | yes |

## Method 3: `void expire()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC5 | armed charge, `expire()` | `isArmed()` is `false` | yes |
| TC11 | defuse pending, `expire()` | `isDefusePending()` is still `true` (expiring only drops an armed charge) | yes |

## Method 4: `boolean isDefusePending()` and `void absorbKitten()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC6 | new charge, `isDefusePending()` | `false` | yes |
| TC7 | armed charge, `absorbKitten()` | `isDefusePending()` is `true` | yes |
| TC8 | armed charge, `absorbKitten()` | `isArmed()` is `false` (the charge is no longer waiting for a draw) | yes |
| TC9 | new charge (not armed), `absorbKitten()` | `isDefusePending()` is `false` (a player with a real Defuse drew the Kitten) | yes |

## Method 5: `void usePendingDefuse()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC10 | defuse pending, `usePendingDefuse()` | `isDefusePending()` is `false` | yes |

The boundaries are the three states and the moves between them: none → armed (`arm`), armed → none (`expire`), armed → defuse pending (`absorbKitten`), defuse pending → none (`usePendingDefuse`), plus the two calls that must not move the state (`absorbKitten` when not armed, `expire` when defuse pending).