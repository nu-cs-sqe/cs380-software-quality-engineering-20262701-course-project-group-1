# Game Rules

Our game is based on the base game of **Exploding Kittens**. The official rules are here:

- [Official Exploding Kittens rules (officialgamerules.org)](https://officialgamerules.org/game-rules/exploding-kittens/)
- [Official rulebook PDF (Exploding Kittens Inc.)](https://cdn.shopify.com/s/files/1/0345/9180/1483/files/EK-CB_Instruct_08NOV2022_Web.pdf)

The rest of this document is the complete set of rules **as our team implemented them**, including the places where we changed the original game. If this document and the official rules disagree, this document wins.

## Changes from the official game

| Rule | Official game | Our game |
| --- | --- | --- |
| Number of players | 2–5 | **2–4** |
| Starting hand | 7 cards + 1 Defuse (8) | **5 cards + 1 Defuse (6)** |
| Ways to win | Last player alive | Last player alive, **or** play the four Elemental cats when two players remain (see [Alternate win](#alternate-win-the-elemental-catastrophe)) |
| Custom cards | none | **Gamble Cat**, **Kitty Litter**, **Bomb Squad Cat**, and the four **Elemental cats** |
| Not included | | Favor, and the "five different cats" combo |
| Turn order | Clockwise | Seat order starting clockwise (player 1, 2, 3, …), wrapping and skipping eliminated players; **Reverse** flips the direction |
| Language | English | Choose **English** or **简体中文 (Simplified Chinese)** at the start |

## Goal

Avoid drawing an Exploding Kitten. A player who draws one and can't Defuse it is out. The last player still alive wins. A player can also win early with the Elemental Catastrophe when only two players are left.

## The deck

| Card | Copies | Notes |
| --- | --- | --- |
| Exploding Kitten | players − 1 | Added after hands are dealt |
| Defuse | 6 | Each player starts with 1; the rest go into the draw pile |
| See the Future | 10 | |
| Attack | 5 | |
| Shuffle | 5 | |
| Skip | 4 | |
| Reverse | 4 | Flips seating direction |
| Nope | 4 | |
| Gamble Cat | 4 | Custom card |
| Kitty Litter | 4 | Custom card |
| Bomb Squad Cat | 2 | Custom card |
| Tacocat, Cattermelon, Beard Cat, Hairy Potato Cat | 4 of each (16) | Regular cats, used in pairs and triples |
| Fire Cat, Water Cat, Earth Cat, Air Cat | 1 of each (4) | Elemental cats, custom; added after hands are dealt |

## Setup

1. Choose a language from the menu. The prompt is shown in every supported language until a valid choice is made. If input ends before a choice, the game uses English.
2. Choose 2 to 4 players. Every player needs a name; blank names are not allowed.
3. Take out the Defuses. Shuffle the remaining cards and deal **5** to each player.
4. Give each player **1 Defuse**. Every starting hand has 6 cards.
5. Put the leftover Defuses back into the draw pile.
6. Add **one fewer Exploding Kitten than there are players** (1 for 2 players, 3 for 4 players).
7. Add the four Elemental cats. Because they are added after dealing, they never start in anyone's hand.
8. Shuffle the draw pile. A random player goes first.

## Taking a turn

1. The game shows whose turn it is, how many turns they owe, the draw-pile size, the top of the discard pile, and their hand.
2. The player may play **as many cards as they like**, one at a time, by choosing a card's number in their hand.
3. To finish a turn, the player **draws the top card** of the draw pile (`d`). Drawing ends the turn unless they still owe turns from an Attack.
4. Because everyone shares one screen, the game asks the next player to take the device before showing their hand.

## Exploding Kittens and Defuse

- **Drawing an Exploding Kitten with a Defuse (or an armed Bomb Squad Cat):** the player must defuse it before doing anything else. They choose where the Exploding Kitten goes back into the draw pile, from `0` (the top) to the draw-pile size (the bottom). Only they know where it is. Their turn then ends, the same as a normal draw.
- **Drawing an Exploding Kitten with neither:** the player is eliminated. The Exploding Kitten goes to the discard pile, and play moves to the next living player. Any turns the eliminated player still owed from an Attack end with them.
- Defuse cannot be played at any other time.

## Action cards

| Card | Effect | Ends your turn? |
| --- | --- | --- |
| **Attack** | End your turn without drawing. The next player must take **2 turns**. If you were attacked and still owe turns, those are passed on too (attacks stack). | Yes, without drawing |
| **Skip** | End one owed turn without drawing. If you owe 2 turns from an Attack, a Skip ends only one of them. | Yes (one turn), without drawing |
| **Reverse** | Flip the seating direction, then end one owed turn without drawing (same turn-end as Skip). If you still owe turns, you stay current; later advances use the new direction. | Yes (one turn), without drawing |
| **Shuffle** | Shuffle the draw pile. | No |
| **See the Future** | Privately look at the top 3 cards of the draw pile without changing their order. | No |
| **Nope** | Cancel another player's action (see [Nope](#nope)). | No |
| **Gamble Cat** *(custom)* | Flip a coin. **Lucky:** your turn ends right away without drawing. **Unlucky:** you must draw **two cards in a row** to end your turn (see [Gamble Cat](#gamble-cat-custom)). | Lucky: yes. Unlucky: after two draws |
| **Kitty Litter** *(custom)* | Move the top card of the draw pile to the bottom. Nobody sees it. Useful after See the Future shows an Exploding Kitten on top. | No |
| **Bomb Squad Cat** *(custom)* | Arm a one-time charge for your **next draw** (see [Bomb Squad Cat](#bomb-squad-cat-custom)). | No |

### Gamble Cat (custom)

- The result is 50/50.
- After an unlucky flip, you **cannot play any cards between your two draws**.
- A defused Exploding Kitten counts as one of the two draws.
- Before your first draw you may still play Attack, Skip, or Reverse. Each ends your turn as usual and cancels the extra draw.
- Extra draws don't stack. Two unlucky Gamble Cats in one turn still mean two draws.

### Bomb Squad Cat (custom)

- Play it **before you draw**. If the next card you draw is an Exploding Kitten, the charge defuses it: you choose where the Kitten goes back, exactly like a Defuse, but **no Defuse card is spent**.
- If that draw is not an Exploding Kitten, or your turn ends before you draw (for example by Attack, Skip, or Reverse), the charge is used up with no effect.
- Only one charge can be armed at a time.
- It cannot be played while you are holding a drawn Exploding Kitten that still needs defusing, or between the two draws of an unlucky Gamble Cat.
- It **cannot be Noped**.

### Nope

- Before an Attack, Skip, Reverse, Shuffle, See the Future, Gamble Cat, Kitty Litter, or a cat pair or triple takes effect, any **living** player who holds a Nope can play it by entering their name.
- A Nope cancels the action. The card that was Noped still goes to the discard pile.
- A Nope can itself be Noped. Each additional Nope flips the result back and forth.
- Nope **cannot** stop a drawn Exploding Kitten, a Defuse, a draw, a Bomb Squad Cat, or the Elemental Catastrophe.
- Nope cannot be played between the two draws of an unlucky Gamble Cat.

## Cat cards

Regular cats (Tacocat, Cattermelon, Beard Cat, Hairy Potato Cat) do nothing on their own. Play them in matching sets on your turn and choose another **living** player as the target:

| Combo | Effect |
| --- | --- |
| **Two of a kind** | Steal a **random** card from the target's hand. If their hand is empty, nothing is stolen. |
| **Three of a kind** | **Name a card**. If the target has one, you take it. If not, you get nothing. |

- You cannot target yourself or an eliminated player.
- The cats are discarded even if the combo is Noped or finds nothing.

## Alternate win: the Elemental Catastrophe

The four **Elemental cats** (Fire Cat, Water Cat, Earth Cat, Air Cat) combine into one super attack, the **Elemental Catastrophe**.

- There is **exactly one** of each Elemental cat in the game. They start in the draw pile, so you can only get them by drawing.
- If you hold **all four**, choose any one of them on your turn to play the whole set.
- It can only be played when **exactly two players are alive**. The other living player is eliminated and **you win immediately**.
- With three or four players still alive, the play is rejected and you keep the cats until only two players remain.
- It cannot be played between the two draws of an unlucky Gamble Cat, and it cannot be Noped.
- The four cats go to the discard pile.

## Winning

The game ends as soon as only one player is alive, either because everyone else drew an Exploding Kitten without a way to defuse it or because of the Elemental Catastrophe. That player wins.

## Languages

All prompts, messages and card names are shown in the language chosen at the start: English or Simplified Chinese (简体中文). Player names are shown exactly as typed. New languages are added through `src/main/resources/languages.properties` and a matching `messages_<tag>.properties` file, without code changes.
