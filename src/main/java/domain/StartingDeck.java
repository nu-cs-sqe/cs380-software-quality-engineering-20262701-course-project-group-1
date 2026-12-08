package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Builds the cards for a new game: deals each player a starting hand and returns the draw pile.
 *
 * <p>Only {@link GameManager} uses it, so it is package-private.
 */
final class StartingDeck {

    private static final int STARTING_NON_DEFUSE_CARDS = 5;
    private static final int TOTAL_DEFUSES = 6;
    private static final int SEE_THE_FUTURE_SUPPLY = 10;
    private static final int ATTACK_SUPPLY = 5;
    private static final int SKIP_SUPPLY = 4;
    private static final int REVERSE_SUPPLY = 4;
    private static final int SHUFFLE_SUPPLY = 5;
    private static final int GAMBLE_CAT_SUPPLY = 4;
    private static final int NOPE_SUPPLY = 4;
    private static final int KITTY_LITTER_SUPPLY = 4;
    private static final int BOMB_SQUAD_CAT_SUPPLY = 2;
    private static final int REGULAR_CAT_SUPPLY = 4;

    private final Random random;

    /**
     * Creates a starting-deck builder.
     *
     * @param random the source used to shuffle the cards
     */
    StartingDeck(Random random) {
        this.random = random;
    }

    /**
     * Deals every player 5 non-Defuse cards and 1 Defuse, then builds the draw pile from the
     * remaining cards, the leftover Defuses, one fewer Exploding Kitten than there are players
     * and one of each special cat, shuffled.
     *
     * @param players the players to deal to, each with an empty hand
     * @return the draw pile, ready to play
     */
    Deck deal(List<Player> players) {
        Deck deck = new Deck(supply(), random);
        List<Card> defuses = deck.removeAllOfType(CardType.DEFUSE);
        deck.shuffle();
        dealHands(deck, players, defuses);
        addAll(deck, defuses);
        addCopies(deck, CardType.EXPLODING_KITTEN, players.size() - 1);
        for (CardType cat : GameRules.SPECIAL_CATS) {
            deck.addCard(new Card(cat));
        }
        deck.shuffle();
        return deck;
    }

    private static void dealHands(Deck deck, List<Player> players, List<Card> defuses) {
        for (Player player : players) {
            for (int i = 0; i < STARTING_NON_DEFUSE_CARDS; i++) {
                player.addCard(deck.drawCard());
            }
            player.addCard(defuses.remove(0));
        }
    }

    private static List<Card> supply() {
        List<Card> cards = new ArrayList<>();
        addCopies(cards, CardType.SEE_THE_FUTURE, SEE_THE_FUTURE_SUPPLY);
        addCopies(cards, CardType.ATTACK, ATTACK_SUPPLY);
        addCopies(cards, CardType.SKIP, SKIP_SUPPLY);
        addCopies(cards, CardType.REVERSE, REVERSE_SUPPLY);
        addCopies(cards, CardType.SHUFFLE, SHUFFLE_SUPPLY);
        addCopies(cards, CardType.GAMBLE_CAT, GAMBLE_CAT_SUPPLY);
        addCopies(cards, CardType.NOPE, NOPE_SUPPLY);
        addCopies(cards, CardType.KITTY_LITTER, KITTY_LITTER_SUPPLY);
        addCopies(cards, CardType.BOMB_SQUAD_CAT, BOMB_SQUAD_CAT_SUPPLY);
        for (CardType cat : GameRules.REGULAR_CATS) {
            addCopies(cards, cat, REGULAR_CAT_SUPPLY);
        }
        addCopies(cards, CardType.DEFUSE, TOTAL_DEFUSES);
        return cards;
    }

    private static void addCopies(List<Card> cards, CardType type, int count) {
        for (int i = 0; i < count; i++) {
            cards.add(new Card(type));
        }
    }

    private static void addCopies(Deck deck, CardType type, int count) {
        for (int i = 0; i < count; i++) {
            deck.addCard(new Card(type));
        }
    }

    private static void addAll(Deck deck, List<Card> cards) {
        for (Card card : cards) {
            deck.addCard(card);
        }
    }
}