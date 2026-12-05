package domain;

import java.util.List;

/**
 * Game-wide rules: the player limits and the groups of cat cards.
 */
public final class GameRules {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;

    /** The four Elemental cats that together form the alternate win. One of each is in a game. */
    static final List<CardType> SPECIAL_CATS = List.of(
            CardType.SPECIAL_CAT_1,
            CardType.SPECIAL_CAT_2,
            CardType.SPECIAL_CAT_3,
            CardType.SPECIAL_CAT_4);

    /** The regular cats, played in pairs and triples. */
    static final List<CardType> REGULAR_CATS = List.of(
            CardType.TACOCAT,
            CardType.CATTERMELON,
            CardType.BEARD_CAT,
            CardType.HAIRY_POTATO_CAT);

    private GameRules() {
    }
}
