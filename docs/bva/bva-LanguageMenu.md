# BVA Analysis for `LanguageMenu`

`LanguageMenu` asks the player to choose a language at the start of the game and returns the matching `Messages`. The list of languages comes from `src/main/resources/languages.properties`, so adding a language needs no code change.

Tests for `choose()` use the languages English and Simplified Chinese (`[en, zh-CN]`).

---

## Method 1: `public static List<Locale> supportedLocales()`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `languages=en,zh-CN` | `[Locale.ENGLISH, Locale.SIMPLIFIED_CHINESE]` in that order | yes          |

---

## Method 2: `public LanguageMenu(PrintStream out, Scanner in)`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC2 | `new LanguageMenu(out, in)` | constructs without exception | yes          |

---

## Method 3: `public Messages choose()`

##### All-combination or each-choice: each-choice

Valid input is an interval `[1, number of languages]` = `[1, 2]`.

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC3 | input `"1"` | prints `"1 = English"`, `"2 = 简体中文"`, `"Choose a language / 选择语言:"` | yes          |
| TC4 | input `"1"` (lower bound) | returns English messages | yes          |
| TC5 | input `"2"` (upper bound) | returns Simplified Chinese messages | yes          |
| TC6 | input `"0"` then `"1"` (just below lower bound) | prints `"Invalid input / 输入无效"`, asks again, returns English | yes          |
| TC7 | input `"3"` then `"2"` (just above upper bound) | prints `"Invalid input / 输入无效"`, asks again, returns Chinese | yes          |
| TC8 | input `"abc"` then `"1"` (not a number) | prints `"Invalid input / 输入无效"`, asks again, returns English | yes          |
| TC9 | input `" 2 "` (spaces around) | returns Simplified Chinese messages | no           |
| TC10 | no input at all | returns English messages (default) | no           |