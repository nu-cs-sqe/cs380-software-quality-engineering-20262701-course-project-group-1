# BVA Analysis for `CardType`

`CardType` is an enum, but it now has behavior: `toString()` is the name shown to players. The four special cats have display names; every other card shows its constant name. To rename a special cat, change only its string in `CardType` and the matching row below.

---

## Method 1: `public String toString()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `CardType.SPECIAL_CAT_1.toString()` | `"Fire Cat"` | yes |
| TC2 | `CardType.SPECIAL_CAT_2.toString()` | `"Water Cat"` | yes |
| TC3 | `CardType.SPECIAL_CAT_3.toString()` | `"Earth Cat"` | yes |
| TC4 | `CardType.SPECIAL_CAT_4.toString()` | `"Air Cat"` | yes |
| TC5 | `CardType.SEE_THE_FUTURE.toString()` (a card with no display name) | `"SEE_THE_FUTURE"` (the constant name, unchanged) | yes |
| TC6 | `CardType.SKIP.toString()` | `"SKIP"` (the constant name) | yes |
| TC7 | `CardType.BOMB_SQUAD_CAT.toString()` | `"BOMB_SQUAD_CAT"` (the constant name) | yes |

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC8 | `isRegularCat()` on each of `TACOCAT`, `CATTERMELON`, `BEARD_CAT`, `HAIRY_POTATO_CAT` | `true` | yes |
| TC9 | `CardType.ATTACK.isRegularCat()` (an action card) | `false` | yes |
| TC10 | `CardType.SPECIAL_CAT_1.isRegularCat()` (an Elemental cat: a cat, but not a regular one) | `false` | yes |

---

## Method 3: `public boolean isNopeable()`

Whether other players get a chance to Nope the card when it is played.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC11 | `isNopeable()` on each of `ATTACK`, `SKIP`, `SHUFFLE`, `SEE_THE_FUTURE`, `GAMBLE_CAT`, `KITTY_LITTER` | `true` | yes |
| TC12 | `isNopeable()` on each of `DEFUSE`, `EXPLODING_KITTEN`, `NOPE`, `BOMB_SQUAD_CAT` and the four Elemental cats | `false` (Defuse and Exploding Kitten are never "played" this way; Nope answers a play; Bomb Squad Cat and the Elemental set cannot be Noped) | yes |
| TC13 | `isNopeable()` on each of the four regular cats | `true` (a pair or triple can be Noped) | yes |