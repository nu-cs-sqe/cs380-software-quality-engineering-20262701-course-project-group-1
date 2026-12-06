package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class CardTypeTest {

    @ParameterizedTest
    @CsvSource({
            "SPECIAL_CAT_1, Fire Cat",
            "SPECIAL_CAT_2, Water Cat",
            "SPECIAL_CAT_3, Earth Cat",
            "SPECIAL_CAT_4, Air Cat"
    })
    void toString_specialCat_isDisplayName(CardType type, String expected) {
        assertEquals(expected, type.toString());
    }

    @Test
    void toString_regularCard_isConstantName() {
        assertEquals("SEE_THE_FUTURE", CardType.SEE_THE_FUTURE.toString());
        assertEquals("SKIP", CardType.SKIP.toString());
        assertEquals("BOMB_SQUAD_CAT", CardType.BOMB_SQUAD_CAT.toString());
    }

    @ParameterizedTest
    @EnumSource(names = {"TACOCAT", "CATTERMELON", "BEARD_CAT", "HAIRY_POTATO_CAT"})
    void isRegularCat_regularCat_returnsTrue(CardType type) {
        assertTrue(type.isRegularCat());
    }

    @Test
    void isRegularCat_actionCard_returnsFalse() {
        assertFalse(CardType.ATTACK.isRegularCat());
    }

    @Test
    void isRegularCat_elementalCat_returnsFalse() {
        assertFalse(CardType.SPECIAL_CAT_1.isRegularCat());
    }

    @ParameterizedTest
    @EnumSource(names = {"ATTACK", "SKIP", "SHUFFLE", "SEE_THE_FUTURE", "GAMBLE_CAT",
            "KITTY_LITTER"})
    void isNopeable_cancellableActionCard_returnsTrue(CardType type) {
        assertTrue(type.isNopeable());
    }

    @ParameterizedTest
    @EnumSource(names = {"DEFUSE", "EXPLODING_KITTEN", "NOPE", "BOMB_SQUAD_CAT",
            "SPECIAL_CAT_1", "SPECIAL_CAT_2", "SPECIAL_CAT_3", "SPECIAL_CAT_4"})
    void isNopeable_cardThatCannotBeNoped_returnsFalse(CardType type) {
        assertFalse(type.isNopeable());
    }

    @ParameterizedTest
    @EnumSource(names = {"TACOCAT", "CATTERMELON", "BEARD_CAT", "HAIRY_POTATO_CAT"})
    void isNopeable_regularCat_returnsTrue(CardType type) {
        assertTrue(type.isNopeable());
    }
}