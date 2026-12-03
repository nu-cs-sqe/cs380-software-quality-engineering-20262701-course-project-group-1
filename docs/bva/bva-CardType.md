# BVA Analysis for `CardType`

`CardType` is an enum, but it now has behavior: `toString()` is the name shown to players. The four special cats have display names; every other card shows its constant name. To rename a special cat, change only its string in `CardType` and the matching row below.

---

## Method 1: `public String toString()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `CardType.Special_Cat_1.toString()` | `"Fire Cat"` | yes |
| TC2 | `CardType.Special_Cat_2.toString()` | `"Water Cat"` | yes |
| TC3 | `CardType.Special_Cat_3.toString()` | `"Earth Cat"` | yes |
| TC4 | `CardType.Special_Cat_4.toString()` | `"Air Cat"` | yes |
| TC5 | `CardType.See_The_Future.toString()` (a card with no display name) | `"See_The_Future"` (the constant name, unchanged) | yes |
| TC6 | `CardType.Skip.toString()` | `"Skip"` (the constant name) | yes |
| TC7 | `CardType.Bomb_Squad_Cat.toString()` | `"Bomb_Squad_Cat"` (the constant name) | yes |