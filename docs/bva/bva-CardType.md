# BVA Analysis for `CardType`

`CardType` is an enum with two pieces of behavior: `isRegularCat()` and `isNopeable()` answer two game rules, so the UI doesn't keep its own copies of them. The names shown to players come from the `card.*` entries in `messages.properties`, not from `CardType`.

---

## Method 1: `public String toString()` (removed)

Removed in the Section 6 clean-up: the display names were a second copy of the `card.*` entries in `messages.properties`, which is what players actually see. `CardType` now uses the default enum `toString()`, so these rows no longer apply.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| ~~TC1~~ | ~~`CardType.SPECIAL_CAT_1.toString()`~~ | ~~`"Fire Cat"`~~ | Removed |
| ~~TC2~~ | ~~`CardType.SPECIAL_CAT_2.toString()`~~ | ~~`"Water Cat"`~~ | Removed |
| ~~TC3~~ | ~~`CardType.SPECIAL_CAT_3.toString()`~~ | ~~`"Earth Cat"`~~ | Removed |
| ~~TC4~~ | ~~`CardType.SPECIAL_CAT_4.toString()`~~ | ~~`"Air Cat"`~~ | Removed |
| ~~TC5~~ | ~~`CardType.SEE_THE_FUTURE.toString()` (a card with no display name)~~ | ~~`"SEE_THE_FUTURE"` (the constant name, unchanged)~~ | Removed |
| ~~TC6~~ | ~~`CardType.SKIP.toString()`~~ | ~~`"SKIP"` (the constant name)~~ | Removed |
| ~~TC7~~ | ~~`CardType.BOMB_SQUAD_CAT.toString()`~~ | ~~`"BOMB_SQUAD_CAT"` (the constant name)~~ | Removed |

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
| TC11 | `isNopeable()` on each of `ATTACK`, `SKIP`, `REVERSE`, `SHUFFLE`, `SEE_THE_FUTURE`, `GAMBLE_CAT`, `KITTY_LITTER` | `true` | yes |
| TC12 | `isNopeable()` on each of `DEFUSE`, `EXPLODING_KITTEN`, `NOPE`, `BOMB_SQUAD_CAT` and the four Elemental cats | `false` (Defuse and Exploding Kitten are never "played" this way; Nope answers a play; Bomb Squad Cat and the Elemental set cannot be Noped) | yes |
| TC13 | `isNopeable()` on each of the four regular cats | `true` (a pair or triple can be Noped) | yes |