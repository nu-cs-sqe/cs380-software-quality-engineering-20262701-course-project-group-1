package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CardTypeTest {

    @ParameterizedTest
    @CsvSource({
            "Special_Cat_1, Fire Cat",
            "Special_Cat_2, Water Cat",
            "Special_Cat_3, Earth Cat",
            "Special_Cat_4, Air Cat"
    })
    void toString_specialCat_isDisplayName(CardType type, String expected) {
        assertEquals(expected, type.toString());
    }

    @Test
    void toString_regularCard_isConstantName() {
        assertEquals("See_The_Future", CardType.See_The_Future.toString());
        assertEquals("Skip", CardType.Skip.toString());
        assertEquals("Bomb_Squad_Cat", CardType.Bomb_Squad_Cat.toString());
    }
}