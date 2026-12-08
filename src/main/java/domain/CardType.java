package domain;

/**
 * The kinds of cards that can appear in the game.
 *
 * <p>The names shown to players live in {@code messages.properties} (and its translations)
 * under {@code card.<CONSTANT_NAME>}, so renaming a card only means changing that file.
 */
public enum CardType {

    DEFUSE,
    EXPLODING_KITTEN,
    SEE_THE_FUTURE,
    ATTACK,
    SKIP,
    REVERSE,
    SHUFFLE,
    GAMBLE_CAT,
    NOPE,
    KITTY_LITTER,
    BOMB_SQUAD_CAT,
    TACOCAT,
    CATTERMELON,
    BEARD_CAT,
    HAIRY_POTATO_CAT,
    SPECIAL_CAT_1,
    SPECIAL_CAT_2,
    SPECIAL_CAT_3,
    SPECIAL_CAT_4;

    /**
     * Returns whether this is a regular cat, played as a pair or a triple.
     *
     * @return true for Tacocat, Cattermelon, Beard Cat and Hairy Potato Cat
     */
    public boolean isRegularCat() {
        return GameRules.REGULAR_CATS.contains(this);
    }

    /**
     * Returns whether other players get a chance to Nope this card when it is played.
     *
     * @return true for the action cards that can be cancelled and for the regular cats
     */
    public boolean isNopeable() {
        return GameRules.NOPEABLE.contains(this);
    }
}