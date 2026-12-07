# Week 3 (10/12/2026-10/18/2026)
**Planning and Progress Tracking**:
1. [done] Team: Decided what game we are doing for our project (Exploding Kittens)
2. [in progress] Team: Look into the different exploding kitten cards and the rules of the game
3. [not started] Team: Determine what cards from the game we each want to implement, and ideate for our own unique cards

# Week 4 (10/19/2026-10/25/2026)

## Part 1. Team Planning of the Week :ledger:
**Planning Date**: 10/21/2026

**Items Planned**:
1. Decide setup rules: 2–4 players, 6 cards each (1 Defuse)
2. Write User Story #1 (Game setup) and split it into issues
3. Assign tasks: Card/Deck (Connor), GameManager/TurnManager (Ethan, Yutong), Player/TerminalPrinting (Ethan)
4. Set up CI

## Part 2. Team Progress of the Week :green_book:
**Evaluation Date**: 10/25/2026

**Item Progress**:
1. [done] Setup rules decided
2. [done] User Story #1 split into issues #5–#8
3. [in progress] Card ([#11](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/11)), GameManager player validation ([#9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/9)) and TurnManager ([#10](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/10)) merged; Deck, Player, TerminalPrinting and dealing not started
4. [done] CI runs on every PR ([#1](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/1)–[#3](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/3))

**Other**: Mentor meeting on 10/19 about the setup phase, user stories, the project board and draft PRs

## Part 3. Individual Progress of the Week :coffee:
- **Ethan**: GameManager BVA + player validation ([#9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/9))
- **Connor**: CI setup ([#1](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/1)–[#3](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/3)), Card BVA + Card/CardType ([#11](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/11))
- **Yutong**: TurnManager BVA + implementation, random first player in GameManager ([#10](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/10)); reviewed #9 and #11

# Week 5 (10/26/2026-11/01/2026)
1. [50% done] Ethan: Player + TerminalPrinting, fix merge conflict with Yutong GameManager PR ([#20](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/20), [#24](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/24))
2. [in progress] Connor: Implementation of Shuffle, Exploding Kitten, Draw
3. [done] Yutong: draw pile setup with BVA and TDD (`getDrawPile`, [#14](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/14)), README update ([#25](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/25)), reviewed [#20](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/20)

**Other**: Alternative win condition still being considered, base game cards all decided, custom cards are still tbd.

# Week 6 (11/02/2026-11/08/2026)
1. [75% done] Ethan: Player + TerminalPrinting, fix merge conflict with Yutong GameManager PR ([#20](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/20), [#24](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/24))
2. [60%] Connor: Implementation of Shuffle, See the Future, Attack [#28](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/28), Gamble Cat (Draw Card Feature), Playing a Turn
3. [in progress] Yutong: BVA for Exploding Kitten (draft [#32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/32)), merged instructor code review doc ([#31](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/31)), reviewed [#20](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/20)

**Other**: Alternative win condition is a Hyper Specific Set of Cat Cards that you can play, to cause a different player to explode only playable when there are two remaining players left in the game to ensure your victory. Connor has decided on the type of custom card he wants to use which is a gamble cat card that has a mechanic where a player can force himself or a seperate player to draw two cards depending on the outcome of a dice roll or coinflip. Yutong and Ethan are still deciding custom cards.

# Week 7 (11/09/2026-11/15/2026)

**Progress**:
1. [done] Connor: Gamble Cat ([#47](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/47)), Player Refactor ([#48](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/48)), UI Integration ([#55](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/55))
2. [90% done] Ethan: Defuse card rebuilt on top of `drawCard()` (`playDefuse`, [#35](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/35)); reviewed and merged [#32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/32)
3. [70% done] Yutong: Exploding Kitten: `Player.eliminate()` and `GameManager.drawCard()` with BVA and TDD ([#32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/32), merged); reviewed [#43](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/43)

**Other**: Instructor Week 7 code review is in `docs/instructor-codereview.md`. Alternative win condition (#30) still needs an owner.

# Week 8 (11/16/2026-11/22/2026)

**Progress**:
1. [done] Connor: Attack ([#28](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/28)), Shuffle ([#39](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/39)), See the Future ([#41](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/41)); Google Java Style with Checkstyle and SpotBugs; JaCoCo and PIT ([#43](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/43))
2. [done] Ethan: Defuse card rebuilt on top of `drawCard()` (`playDefuse`, [#35](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/35)); reviewed and merged [#32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/32), Terminal Printing/UI ([#24](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/24))
3. [done] Yutong: Exploding Kitten: `Player.eliminate()` and `GameManager.drawCard()` with BVA and TDD ([#32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/32), merged)
4. [50%] Yutong: Cat Cards, Nope
5. [50%] Ethan: Skip, Custom Card

**Other**: Working through implementing all playable cards, both win conditions have been added, refactoring of classes/methods will be done once everything has been merged to minimize merge conflict.

# Week 9 (11/22/2026-11/29/2026)

**Progress**:
1. [done] Connor: Alternative Exodia-style win condition([#56](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/56)), reviewed ([#58](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/58]))
2. [in review] Ethan: Skip ([#60](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/60))
3. [done] Yutong: Cat cards, merged ([#59](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/59)), Nope card, merged ([#58](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/58]))
4. [50%] Ethan: Reviewed ([#59](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/59)), Custom Card Bomb Squad Cat in progress

# Week 10 (11/30/2026-12/06/2026)

**Progress**:
1. [done] Ethan: Skip merged ([#60](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/60)); custom card Bomb Squad Cat with BVA and TDD, merged ([#67](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/67)); hooked Skip and Bomb Squad Cat into `GameLoop` with GameLoop tests ([#69](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/69)); reviewed and merged i18n ([#66](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/66))
2. [done] Yutong: custom card Kitty Litter with BVA and TDD, merged ([#64](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/64)); i18n with Simplified Chinese: `Messages`, `LanguageMenu`, Chinese output for `TerminalPrinting` and `GameLoop`, translated card names, fallback to English ([#66](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/66)); reviewed and merged [#62](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/62), [#69](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/69), [#70](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/70), [#71](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/71)
3. [done] Connor: killed the `cancelExtraDraw` mutant ([#62](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/62)); README and docs update: full rules, house rules, alternate win condition, coverage/mutation/SpotBugs exceptions ([#70](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/70)); big Clean Code refactor of `GameManager` and `GameLoop`, pulling logic out into `CatCombo`, `BombSquadCharge`, and `NopeState` with BVA and TDD, plus Checkstyle/SpotBugs fixes ([#71](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/pull/71))
4. [not started] Yutong: integration tests for at least 2 main features

**Other**: All planned cards (base cards and all three custom cards) and both win conditions are now on main, and the game can be played in English or Simplified Chinese. Tomorrow we will focus on integration testing, a last pass on Clean Code, and checking that Checkstyle, SpotBugs, JaCoCo, and PIT are all clean before the final submission.

# One section per week until the last week of class (the week before the Finals week)

# Week X (XX/XX/2026-XX/XX/2026) TEMPLATE (You can change the format to whatever the team likes better)
**Planning and Progress Tracking**:
1. [done] Person: Task (Links to PR)
2. [not started] Person: Task (Links to PR)
3. [80% done] Person: Task (Links to PR)
