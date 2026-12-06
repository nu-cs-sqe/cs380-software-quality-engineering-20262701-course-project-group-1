package domain;

/**
 * A single card in the game, identified by its {@link CardType}.
 */
public final class Card {
    private final CardType type;

    /**
     * Creates a card of the given type.
     *
     * @param type the type of the card
     */
    public Card(CardType type) {
        this.type = type;
    }

    public CardType getTypeofCard() {
        return type;
    }
}
