package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * An ordered pile of cards. Index 0 is the top of the deck.
 */
public class Deck {
    private static final String EMPTY = "deck.empty";
    private static final String PEEK_NEGATIVE = "deck.peek.negative";
    private static final String PEEK_EMPTY = "deck.peek.empty";
    private static final String PEEK_NOT_ENOUGH = "deck.peek.notEnough";
    private static final String INDEX_OUT_OF_RANGE = "deck.insert.indexOutOfRange";

    private final List<Card> cards;

    private final Random random;

    // DeckTest Constructors
    Deck(List<Card> cards) {
        this(cards, new Random());
    }

    Deck(List<Card> cards, Random random) {
        this.cards = new ArrayList<>(cards);
        this.random = random;
    }

    /**
     * Returns how many cards are in the deck.
     *
     * @return the number of cards
     */
    public int size() {
        return cards.size();
    }

    // Used in DeckTests to ensure proper Deck State
    Card getCardAt(int index) {
        return cards.get(index);
    }

    /**
     * Removes and returns the top card of the deck.
     *
     * @return the top card
     * @throws IllegalStateException if the deck is empty
     */
    public Card drawCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException(EMPTY);
        }
        return cards.remove(0);
    }

    /**
     * Shuffles the deck using this deck's {@link Random}.
     */
    public void shuffle() {
        Collections.shuffle(cards, random);
    }

    /**
     * Returns the top cards of the deck without removing them.
     *
     * @param numberOfCards how many cards to look at
     * @return a copy of the top {@code numberOfCards} cards, top card first
     * @throws IllegalArgumentException if {@code numberOfCards} is negative
     * @throws IllegalStateException if the deck is empty or has fewer than {@code numberOfCards}
     *     cards
     */
    public List<Card> peekTop(int numberOfCards) {
        if (numberOfCards < 0) {
            throw new IllegalArgumentException(PEEK_NEGATIVE);
        }
        if (cards.isEmpty()) {
            throw new IllegalStateException(PEEK_EMPTY);
        }

        if (numberOfCards > cards.size()) {
            throw new IllegalStateException(PEEK_NOT_ENOUGH);
        }

        return new ArrayList<>(cards.subList(0, numberOfCards));
    }

    /**
     * Inserts a card at the given position, where 0 is the top and the deck size is the bottom.
     *
     * @param card the card to insert
     * @param index the position to insert at, from 0 to the deck size
     * @throws IllegalArgumentException if {@code index} is out of range
     */
    public void insertCardAt(Card card, int index) {
        if (index < 0 || index > cards.size()) {
            throw new IllegalArgumentException(INDEX_OUT_OF_RANGE);
        }
        cards.add(index, card);
    }

    /**
     * Removes every card of the given type from the deck.
     *
     * @param type the type of card to remove
     * @return the removed cards, in the order they were in the deck
     */
    public List<Card> removeAllOfType(CardType type) {
        List<Card> removed = new ArrayList<>();
        Iterator<Card> iterator = cards.iterator();
        while (iterator.hasNext()) {
            Card card = iterator.next();
            if (card.getType() == type) {
                removed.add(card);
                iterator.remove();
            }
        }
        return removed;
    }

    /**
     * Adds a card to the bottom of the deck.
     *
     * @param card the card to add
     */
    public void addCard(Card card) {
        insertCardAt(card, cards.size());
    }

    /**
     * Returns a copy of the cards in the deck, top card first.
     *
     * @return the cards in the deck
     */
    public List<Card> getCards() {
        return new ArrayList<>(cards);
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }
}
