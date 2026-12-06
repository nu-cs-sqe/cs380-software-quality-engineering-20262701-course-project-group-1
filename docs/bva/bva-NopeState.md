## Method 1: `boolean isActive()` and `void toggle()`

Each Nope played flips the waiting state, so a Nope on a Nope cancels the first.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | new state, `isActive()` | `false` | yes |
| TC2 | `toggle()` once | `isActive()` is `true` | yes |
| TC3 | `toggle()` twice (a Nope on a Nope) | `isActive()` is `false` | yes |

## Method 2: `boolean wasLastPlayNoped()` and `void resolvePlay()`

`resolvePlay()` runs once per play: it records whether that play was cancelled and clears the waiting Nopes.

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC4 | new state, `wasLastPlayNoped()` | `false` | yes |
| TC5 | `toggle()`, then `resolvePlay()` | `wasLastPlayNoped()` is `true` | yes |
| TC6 | `resolvePlay()` with no Nope | `wasLastPlayNoped()` is `false` | yes |
| TC7 | `toggle()`, then `resolvePlay()` | `isActive()` is `false` (the Nope is used up) | yes |
| TC8 | `toggle()`, `resolvePlay()`, then `resolvePlay()` again | `wasLastPlayNoped()` is `false` (each play gets its own answer) | yes |