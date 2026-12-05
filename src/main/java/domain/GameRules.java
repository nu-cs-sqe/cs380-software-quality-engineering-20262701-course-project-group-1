package domain;

import java.util.List;

/**
 * Game-wide limits shared by the domain and the user interface.
 */
public final class GameRules {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;
    static final List<CardType> SPECIAL_CATS = List.of(
            CardType.SPECIAL_CAT_1,
            CardType.SPECIAL_CAT_2,
            CardType.SPECIAL_CAT_3,
            CardType.SPECIAL_CAT_4);
    static final List<CardType> REGULAR_CATS = List.of(
                    CardType.TACOCAT,
                    CardType.CATTERMELON,
                    CardType.BEARD_CAT,
                    CardType.HAIRY_POTATO_CAT);

    private GameRules() {
    }
}
