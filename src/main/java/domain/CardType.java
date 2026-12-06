package domain;

/**
 * The kinds of cards that can appear in the game.
 *
 * <p>{@link #toString()} is the name shown to players. The four special cats have their display
 * names here, so renaming one only means changing its string.
 */
public enum CardType {

    DEFUSE,
    EXPLODING_KITTEN,
    SEE_THE_FUTURE,
    ATTACK,
    SKIP,
    SHUFFLE,
    GAMBLE_CAT,
    NOPE,
    KITTY_LITTER,
    BOMB_SQUAD_CAT,
    TACOCAT,
    CATTERMELON,
    BEARD_CAT,
    HAIRY_POTATO_CAT,
    SPECIAL_CAT_1("Fire Cat"),
    SPECIAL_CAT_2("Water Cat"),
    SPECIAL_CAT_3("Earth Cat"),
    SPECIAL_CAT_4("Air Cat");

    private final String displayName;

    CardType() {
        this.displayName = name();
    }

    CardType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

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