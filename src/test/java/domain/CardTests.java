package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class CardTests {
    @Test
    public void cardConstructor_withDefuse_storesDefuseType() {
        Card card = new Card(CardType.DEFUSE);
        assertEquals(CardType.DEFUSE, card.getTypeofCard());
    }

    @ParameterizedTest
    @EnumSource(CardType.class)
    public void getTypeofCard_returnsTypeGivenAtConstruction(CardType type) {
        Card card = new Card(type);
        assertEquals(type, card.getTypeofCard());
    }
}
