# BVA Analysis for `Messages`

`Messages` looks up player-facing text by key in a `ResourceBundle` and fills in `{0}`, `{1}` placeholders with `MessageFormat`. Adding a language only needs a new `messages_xx.properties` file.

Tests use a separate test bundle (`src/test/resources/testmessages*.properties`) so they don't break when real translations change.

---

## Method 1: `public Messages(Locale locale)`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC1 | `new Messages(Locale.ENGLISH)` | constructs without exception | yes          |

---

## Method 2: `public String get(String key, Object... args)`

##### All-combination or each-choice: each-choice

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC2 | English; key exists; no args | English text | yes          |
| TC3 | Simplified Chinese; key exists; no args | Chinese text | yes          |
| TC4 | English; text has `{0}`; 1 arg `"A"` | `{0}` replaced with `A` | yes          |
| TC5 | English; text has `{0}` and `{1}`; 2 args | both replaced in order | yes          |
| TC6 | English; key does not exist | returns the key itself | yes          |
| TC7 | Unsupported locale (`Locale.FRENCH`) | English text | yes          |
| TC8 | English requested while JVM default locale is `zh_CN` | English text (does not fall back to the default locale) | yes          |
| TC9 | Simplified Chinese; key only exists in the English file | English text | yes          |
| TC10 | English; text contains `''` (escaped apostrophe) | single `'` in output | yes          |
| TC12 | Simplified Chinese; arg is `CardType.ATTACK`; `card.Attack` exists | card name replaced with the Chinese name | yes          |
| TC13 | Simplified Chinese; arg is a `CardType` with no `card.` key | falls back to the card's `toString()` | yes          |
| TC14 | English; arg is `CardType.SPECIAL_CAT_1`; no `card.` key | uses the constant name `"SPECIAL_CAT_1"` (display names now live only in `messages.properties`) | yes          |

---

## Method 3: `public String cardName(CardType type)`

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC15 | Simplified Chinese; `CardType.ATTACK` | `"攻击"` | yes          |
| TC16 | Simplified Chinese; `CardType.REVERSE` | `"逆转"` | yes |

---

## Real properties files

| Test Case # | System under test | Expected output | Implemented? |
|-------------|-------------------|-----------------|--------------|
| TC11 | every key in `messages.properties` | also exists in `messages_zh_CN.properties` | yes          |