# BVA Analysis for `GameLoop`

This file holds the BVA analysis for every public method of the `GameLoop` class. Each public method has its own `## Method N:` section; new methods append a new section as the class grows.

Drives a terminal session: reads from a `Scanner`, prints via `TerminalPrinting`, mutates state through `GameManager`. 

Made with assistance from GenAI.

---

## Method 1: `public GameLoop(GameManager gameManager, TerminalPrinting printer, Scanner in)`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `new GameLoop(manager, printer, scanner)` | constructs without exception | yes |

---

## Method 2: `public void run()`

Full interactive session. Tests feed scripted `Scanner` input and assert on printer/`GameManager` outcomes (not a real keyboard).

##### All-combination or each-choice: each-choice

| Test Case # | System under test                                                                                                       | Expected output | Implemented? |
|-------------|-------------------------------------------------------------------------------------------------------------------------|-----------------|--------------|
| TC2 | input names `"A"`, `"B"` then players only draw until one eliminates (scripted top cards via test hooks / enough draws) | game ends; winner printed; `isGameOver()` true | yes          |
| TC3 | names `"A"` only (then quit / invalid count path)                                                                       | rejects player count outside 2–4; does not call a successful `startNewGame` with 1 player | yes          |
| TC4 | names `"A"`, `"B"`, `"C"`, `"D"`                                                                                        | `startNewGame` with 4 players; setup printed | yes          |
| TC5 | blank name among otherwise valid names                                                                                  | rejects blank name; game not started with that list | yes          |
| TC6 | current player chooses hand index of Attack                                                                             | `playAttack` effect; turn may move; next turn banner printed | yes          |
| TC7 | current player chooses hand index of Shuffle                                                                            | `playShuffle`; same player still current | yes          |
| TC8 | current player chooses hand index of See_The_Future                                                                     | `playSeeTheFuture`; peek printed via `printSeeTheFuture`; turn unchanged | yes          |
| TC9 | current player chooses Draw                                                                                             | `drawCard`; if non-EK, turn ends per domain rules | yes          |
| TC10 | draw Exploding Kitten with Defuse in hand, then valid reinsert index `0`                                                | `playDefuse(0)`; kitten on top of draw pile | yes          |
| TC11 | draw Exploding Kitten with Defuse, reinsert at bottom (index = draw pile size)                                          | kitten at bottom; turn ends per domain | yes          |
| TC54 | draw Exploding Kitten with Defuse, input `x` (not a number), then `0` | prints `"Invalid input"`; asks for the position again; Kitten on top; turn passes to `"B"` | yes |
| TC55 | draw Exploding Kitten with Defuse, input one past the bottom (draw pile size after the draw + 1), then `0` | prints `"That position is not in the draw pile."`; asks again; Kitten on top; turn passes to `"B"` | yes |
| TC12 | draw Exploding Kitten with no Defuse                                                                                    | player eliminated printed; turn advances to next living; if one left, winner printed | yes          |
| TC13 | play Defuse from hand menu while no kitten pending                                                                      | illegal; error message printed; hand unchanged | yes          |
| TC14 | play index out of range / non-integer                                                                                   | error message; hand and turn unchanged | yes          |
| TC15 | after a turn ends and next player differs                                                                               | hotseat pause prompt; previous hand not required to stay on screen (dev: at least a pass/Enter gate) | yes          |
| TC16 | 2 players, `"A"` starts, plays Gamble Cat by index, flip is lucky                                                       | prints the lucky line; current player is `"B"`; hand-off prompt for `"B"` shown | yes          |
| TC17 | 2 players, `"B"` starts, plays Gamble Cat by index, flip is unlucky, then draws twice (See the Future on top)           | prints the unlucky line; still `"B"` after the first draw; current player is `"A"` after the second; hand-off prompt shown exactly once | yes          |
| TC18 | 2 players, `"B"` unlucky, draws once, then tries to play Attack by index                                                | play rejected; still `"B"`; Attack still in hand | yes          |
| TC19 | 2 players, `"A"` holds all four special cats, chooses the hand index of one of them                                     | prints `"B eliminated"` and `"A won"`; game over; winner is `"A"` | yes          |
| TC20 | 3 players all alive, `"A"` holds all four special cats, chooses the hand index of one, then `q`                         | play rejected; game not over; still `"A"`; all four cats still in hand | yes          |
| TC21 | 2 players, `"A"` plays Attack by index, `"B"` holds a Nope, input `"B"`                                                 | prints the Nope prompt, `"B played Nope"` and `"Attack was Noped"`; still `"A"`; turns remaining `1` | yes          |
| TC22 | 2 players, `"A"` plays Attack by index, both hold a Nope, input `"B"`, then `"A"`                                       | the Attack happens: current player is `"B"`; turns remaining `2` | yes          |
| TC23 | 2 players, `"A"` plays Shuffle by index, nobody else holds a Nope                                                       | no Nope prompt printed; still `"A"` | yes          |
| TC24 | 2 players, `"A"` plays Attack by index, `"B"` holds a Nope, input `"Z"` (no such player) then Enter                     | prints `"No such player"`; the Attack happens: current player is `"B"` | yes          |
| TC25 | 2 players, `"A"` plays Gamble Cat by index (flip would be lucky), `"B"` holds a Nope, input `"B"`                       | prints `"Gamble_Cat was Noped"`; no lucky or unlucky line; still `"A"` | yes          |
| TC26 | 2 players, `"A"` plays Attack by index, `"B"` holds a Nope, `"A"` has none, input `"A"` then Enter                      | prints `"gameManager.play.notInHand"`; game does not crash; the Attack happens: current player is `"B"` | yes          |
| TC27 | 2 players, `"A"` holds a Nope and chooses its hand index                                                                | prints `"Cannot play that card now"`; Nope still in `"A"`'s hand; still `"A"` | yes          |
| TC28 | 2 players, `"A"` holds 2 Tacocat and chooses one, input `2`, then `"B"`                                                 | prints `"Stole: "` and the card; `"B"` has one fewer card; both Tacocats on the discard pile; still `"A"` | yes          |
| TC29 | 2 players, `"A"` holds 3 Tacocat and chooses one, input `3`, then `"B"`, then `Defuse`                                  | prints `"Stole: Defuse"`; `"A"` holds one more Defuse | yes          |
| TC30 | 2 players, `"A"` holds 3 Tacocat, `"B"` has no Attack, input `3`, `"B"`, `Attack`                                       | prints `"Nothing to steal"`; all three Tacocats on the discard pile | yes          |
| TC31 | 2 players, `"A"` holds 1 Tacocat and chooses it, input `2`                                                              | prints `"You need 2 Tacocat cards"`; hand unchanged | yes          |
| TC32 | 2 players, `"A"` holds 2 Tacocat, input `2`, then `"Z"` (no such player)                                                | prints `"Pick another living player"`; hand unchanged | yes          |
| TC33 | 2 players, `"A"` holds 2 Tacocat, input `2`, then `"A"` (self)                                                          | prints `"Pick another living player"`; hand unchanged | yes          |
| TC34 | 2 players, `"A"` holds 3 Tacocat, input `3`, `"B"`, then `Banana`                                                       | prints `"No such card"`; hand unchanged | yes          |
| TC35 | 2 players, `"A"` holds 2 Tacocat, `"B"` holds a Nope, input `2`, `"B"`, then `"B"` plays Nope                           | prints `"Tacocat was Noped"`; `"B"`'s other cards unchanged | yes          |
| TC36 | 2 players, `"A"` holds 2 Tacocat and chooses one, input `5`                                                             | prints `"Invalid input"`; hand unchanged | yes          |
| TC37 | 2 players, nobody holds a Nope, `"A"` plays Kitty Litter by index | prints `"Moved the top card to the bottom"`; old top card is now the bottom card of the draw pile; still `"A"`; turns remaining `1` | yes          |
| TC38 | 2 players, `"A"` plays Kitty Litter by index, `"B"` holds a Nope, input `"B"` | prints `"Kitty_Litter was Noped"` and not `"Moved the top card to the bottom"`; draw pile order unchanged; still `"A"` | yes          |
| TC39 | 2 players, nobody holds a Nope, `"A"` plays Skip by index | current player is `"B"`; turns remaining `1`; draw pile unchanged; Skip on the discard pile | yes          |
| TC40 | 2 players, `"A"` plays Skip by index, `"B"` holds a Nope, input `"B"` | prints `"Skip was Noped"`; still `"A"`; turns remaining `1` | yes          |
| TC41 | 2 players, nobody holds a Nope, `"A"` plays Bomb Squad Cat by index | prints `"Bomb Squad armed for your next draw"` twice (once after the play, once in the next turn header); `isBombSquadArmed()` is `true`; still `"A"`; no Nope prompt | yes          |
| TC42 | 2 players, `"A"` plays Bomb Squad Cat by index, `"B"` holds a Nope | no Nope prompt; charge still arms; `"B"` still holds the Nope; still `"A"` | yes          |
| TC43 | 2 players, `"A"` has no Defuse, plays Bomb Squad Cat by index, draws Exploding Kitten, reinserts at `0` | Kitten is the top of the draw pile; no Defuse on the discard pile; current player is `"B"`; `"A"` alive | yes          |
| TC44 | Simplified Chinese; input `1` for player count | prints `"请输入玩家人数（2-4）："` and `"人数不对哦"`; returns `false` | yes          |
| TC45 | Simplified Chinese; Attack on top; input `x`, then `d` | prints `"看不懂你的输入，再试一次"`, `"你抽到了：攻击"`, `"把设备交给 B"` | yes          |
| TC46 | Simplified Chinese; `"A"` plays Kitty Litter | prints `"猫砂一铲，牌堆顶的牌被埋到了最底下"` | yes          |
| TC47 | Simplified Chinese; `"A"` plays Bomb Squad Cat | prints `"拆弹猫已待命，下一次抽牌有保护"` | yes          |
| TC48 | Simplified Chinese; `"A"` plays Kitty Litter, `"B"` Nopes it | prints `"有人要 Nope 吗？"`, `"B 大喊一声：Nope！"`, `"猫砂 被 Nope 了，白打！"` | yes          |
| TC49 | Simplified Chinese; `"A"` plays 3 Tacocats, targets `"B"`, names `拆弹` | prints `"要对哪位玩家下手？"`, `"顺到了：拆弹"`; `"A"` gains a Defuse | yes          |
| TC50 | Simplified Chinese; Exploding Kitten on top, `"A"` has a Defuse, input `d` | prints `"爆炸猫！还好你有拆弹牌，把它偷偷塞回牌堆吧..."` | yes          |
| TC51 | 2 players, "B" plays Gamble Cat (unlucky) and draws once, then plays a Tacocat pair at "A" before the second draw | prints "You must finish drawing first."; the game does not crash; both Tacocats stay in "B"'s hand; still "B" | yes |
| TC52 | 2 players, `"A"` enters a hand index equal to their hand size (one past the last card) | prints `"Invalid card index"`; hand unchanged; still `"A"`; no crash | yes |
| TC53 | 2 players, `"A"` enters hand index `-1` (one below the first card) | prints `"Invalid card index"`; hand unchanged; still `"A"`; no crash | yes |
| TC56 | 2 players, `"A"` plays Attack, `"B"` Nopes it, then `"A"` chooses their Defuse (a card that cannot be played) | prints `"Cannot play that card now"`; `"was Noped"` printed only once (for the Attack, not again for the Defuse) | yes |
| TC57 | 2 players, nobody holds a Nope, `"A"` plays Reverse by index | current player is `"B"`; turns remaining `1`; draw pile unchanged; Reverse on the discard pile; no special success banner (silent like Skip) | yes |
| TC58 | 2 players, `"A"` plays Reverse by index, `"B"` holds a Nope, input `"B"` | prints `"Reverse was Noped"`; still `"A"`; turns remaining `1`; direction unchanged | yes |
| TC59 | 4 players, `"A"` starts, nobody holds a Nope, `"A"` plays Reverse by index | current player is `"D"` (counter-clockwise); turns remaining `1`; Reverse on the discard pile | yes |
| TC60 | Simplified Chinese; `"A"` plays Reverse, `"B"` Nopes it | prints `"有人要 Nope 吗？"`, `"B 大喊一声：Nope！"`, and a line that names `逆转` as Noped | yes |
