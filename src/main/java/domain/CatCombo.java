package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * The rules for playing matching regular cats: two to steal a random card, three to take a
 * named card.
 *
 * <p>Only {@link GameManager} uses it, so it is package-private. {@code GameManager} still owns
 * the turn checks, the discard pile and Nope.
 */
final class CatCombo {
    private static final String TARGET_SELF = "gameManager.cat.targetSelf";
    private static final String TARGET_ELIMINATED = "gameManager.cat.targetEliminated";

    /** How many matching cats a combo uses, and the message when a player has too few. */
    enum Size {
        PAIR(2, "gameManager.catPair.needTwo"),
        TRIPLE(3, "gameManager.catTriple.needThree");

        private final int cards;
        private final String notEnoughKey;

        Size(int cards, String notEnoughKey) {
            this.cards = cards;
            this.notEnoughKey = notEnoughKey;
        }
    }

    private static final String NOT_A_CAT = "gameManager.cat.notACat";
    private final Random random;

    /**
     * Creates the cat-combo rules.
     *
     * @param random the source used to pick the card a pair steals
     */
    CatCombo(Random random) {
        this.random = random;
    }

    /**
     * Checks that {@code current} can play this combo against {@code target}.
     *
     * @param current the player playing the cats
     * @param cat the cat type played
     * @param size a pair or a triple
     * @param target the player to steal from
     * @throws IllegalArgumentException if {@code cat} is not a regular cat or the target is the
     *     current player
     * @throws IllegalStateException if the player has too few of that cat or the target is
     *     eliminated
     */
    void requirePlayable(Player current, CardType cat, Size size, Player target) {
        if (!GameRules.REGULAR_CATS.contains(cat)) {
            throw new IllegalArgumentException(NOT_A_CAT);
        }
        if (countOf(current, cat) < size.cards) {
            throw new IllegalStateException(size.notEnoughKey);
        }
        if (target == current) {
            throw new IllegalArgumentException(TARGET_SELF);
        }
        if (!target.isAlive()) {
            throw new IllegalStateException(TARGET_ELIMINATED);
        }
    }

    /**
     * Removes the combo's cats from the player's hand.
     *
     * @param current the player playing the cats
     * @param cat the cat type played
     * @param size a pair or a triple
     * @return the removed cats, for the discard pile
     */
    List<Card> removeCats(Player current, CardType cat, Size size) {
        List<Card> removed = new ArrayList<>();
        for (int i = 0; i < size.cards; i++) {
            removed.add(current.removeCardOfType(cat));
        }
        return removed;
    }

    /**
     * Moves a random card from the target's hand to the current player's hand (a pair).
     *
     * @param current the player who steals
     * @param target the player stolen from
     * @return the stolen card, or empty if the target's hand is empty
     */
    Optional<Card> stealRandom(Player current, Player target) {
        List<Card> targetHand = target.getHand();
        if (targetHand.isEmpty()) {
            return Optional.empty();
        }
        Card picked = targetHand.get(random.nextInt(targetHand.size()));
        Card stolen = target.removeCardOfType(picked.getTypeofCard());
        current.addCard(stolen);
        return Optional.of(stolen);
    }

    /**
     * Moves one card of the named type from the target to the current player (a triple).
     *
     * @param current the player who takes
     * @param target the player taken from
     * @param wanted the card type asked for
     * @return the card taken, or empty if the target has none
     */
    Optional<Card> takeNamed(Player current, Player target, CardType wanted) {
        if (!target.hasCard(wanted)) {
            return Optional.empty();
        }
        Card taken = target.removeCardOfType(wanted);
        current.addCard(taken);
        return Optional.of(taken);
    }

    private static int countOf(Player player, CardType type) {
        int count = 0;
        for (Card card : player.getHand()) {
            if (card.getTypeofCard() == type) {
                count++;
            }
        }
        return count;
    }
}