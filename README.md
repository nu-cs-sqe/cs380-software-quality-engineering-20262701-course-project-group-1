![Gradle Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-1/actions/workflows/main.yml/badge.svg) 
# Exploding Kittens

## Contributors
- Ethan Pan
- Yutong Chen
- Connor Gonzalez

## Dependencies
- JDK 11
- JUnit 5.10.0
- EasyMock 5.4.0
- Cucumber 7.20.1
- Gradle 8.10

## Exceptions
### Code Coverage
Every class in the `domain` package (the game logic: `BombSquadCharge`, `Card`, `CardType`, `CatCombo`, `Deck`, `GameManager`, `GameRules`, `NopeState`, `Player`, `StartingDeck`, `TurnManager`) has 100% branch and line coverage.

The `ui` package is the View layer (terminal input and output), so it is excluded from the 100% requirement. It is still tested by `GameLoopTest`, `TerminalPrintingTest`, `LanguageMenuTest` and `MessagesTest`, and by the integration tests `PlayRoundIntegrationTest` and `ChineseFullGameIntegrationTest`:

| Class | Branch coverage | Not covered |
| --- | --- | --- |
| `ui.LanguageMenu` | 18/18 (100%) | — |
| `ui.Messages` | 8/8 (100%) | — |
| `ui.GameLoop` | 114/125 (91%) | A non-number or too-large player count; input ending early at the name, hot-seat, cat-combo, Nope and reinsert prompts; naming an eliminated player as a cat-combo target; an eliminated player holding a Nope; naming a card by its constant name instead of its display name |
| `ui.TerminalPrinting` | 15/16 (94%) | `printSetup` printing an eliminated player |
| `ui.Main` | no branches; 6/7 lines | `main(String[])` itself, which only calls `run(System.in, System.out)`; `run` is tested |

### Mutation Testing
PIT targets the `domain` package (`targetClasses = domain.*`). All 254 mutants are killed (100%), so no equivalent mutants are excluded.

The `ui` package (View layer) is not mutation tested, for the same reason it is excluded from the coverage requirement.

### Others
SpotBugs findings excluded on purpose (`config/spotbugs/excludeFilter.xml`):
- **`EI_EXPOSE_REP2` in the `ui` package:** `GameLoop` and `TerminalPrinting` keep the `GameManager`, `Scanner` and `PrintStream` they are given. This is dependency injection by design, so tests can pass in their own objects.
- **`RV_RETURN_VALUE_IGNORED_NO_SIDE_EFFECT` in test classes:** `assertThrows(..., () -> obj.method())` calls a method only to check that it throws, so its return value is ignored on purpose.
