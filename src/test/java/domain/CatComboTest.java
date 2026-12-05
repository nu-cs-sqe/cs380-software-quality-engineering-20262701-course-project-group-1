package domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;

class CatComboTest {

    private static Random alwaysFirst() {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };
    }

    private static Random alwaysLast() {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return bound - 1;
            }
        };
    }

    private static Player playerWith(String name, CardType... cards) {
        Player player = new Player(name);
        for (CardType type : cards) {
            player.addCard(new Card(type));
        }
        return player;
    }

    private static int countType(List<Card> cards, CardType type) {
        int count = 0;
        for (Card card : cards) {
            if (card.getTypeofCard() == type) {
                count++;
            }
        }
        return count;
    }

    @Test
    void requirePlayable_nonCatCard_throwsIllegalArgumentException() {
        Player a = playerWith("A", CardType.ATTACK, CardType.ATTACK);
        Player b = playerWith("B");
        CatCombo combo = new CatCombo(new Random());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> combo.requirePlayable(a, CardType.ATTACK, CatCombo.Size.PAIR, b));
        assertEquals("gameManager.cat.notACat", ex.getMessage());
    }

    @Test
    void requirePlayable_elementalCat_throwsIllegalArgumentException() {
        Player a = playerWith("A", CardType.SPECIAL_CAT_1, CardType.SPECIAL_CAT_1);
        Player b = playerWith("B");
        CatCombo combo = new CatCombo(new Random());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> combo.requirePlayable(a, CardType.SPECIAL_CAT_1, CatCombo.Size.PAIR, b));
        assertEquals("gameManager.cat.notACat", ex.getMessage());
    }

    @Test
    void requirePlayable_pairWithOneCat_throwsNeedTwo() {
        Player a = playerWith("A", CardType.TACOCAT);
        Player b = playerWith("B");
        CatCombo combo = new CatCombo(new Random());

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> combo.requirePlayable(a, CardType.TACOCAT, CatCombo.Size.PAIR, b));
        assertEquals("gameManager.catPair.needTwo", ex.getMessage());
    }

    @Test
    void requirePlayable_tripleWithTwoCats_throwsNeedThree() {
        Player a = playerWith("A", CardType.TACOCAT, CardType.TACOCAT);
        Player b = playerWith("B");
        CatCombo combo = new CatCombo(new Random());

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> combo.requirePlayable(a, CardType.TACOCAT, CatCombo.Size.TRIPLE, b));
        assertEquals("gameManager.catTriple.needThree", ex.getMessage());
    }

    @Test
    void requirePlayable_targetIsSelf_throwsIllegalArgumentException() {
        Player a = playerWith("A", CardType.TACOCAT, CardType.TACOCAT);
        CatCombo combo = new CatCombo(new Random());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> combo.requirePlayable(a, CardType.TACOCAT, CatCombo.Size.PAIR, a));
        assertEquals("gameManager.cat.targetSelf", ex.getMessage());
    }

    @Test
    void requirePlayable_targetEliminated_throwsIllegalStateException() {
        Player a = playerWith("A", CardType.TACOCAT, CardType.TACOCAT);
        Player b = playerWith("B");
        b.eliminate();
        CatCombo combo = new CatCombo(new Random());

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> combo.requirePlayable(a, CardType.TACOCAT, CatCombo.Size.PAIR, b));
        assertEquals("gameManager.cat.targetEliminated", ex.getMessage());
    }

    @Test
    void requirePlayable_pairOfRegularCats_doesNotThrow() {
        Player a = playerWith("A", CardType.TACOCAT, CardType.TACOCAT);
        Player b = playerWith("B");

        assertDoesNotThrow(() -> new CatCombo(new Random())
                .requirePlayable(a, CardType.TACOCAT, CatCombo.Size.PAIR, b));
    }

    @Test
    void requirePlayable_tripleOfRegularCats_doesNotThrow() {
        Player a = playerWith("A", CardType.BEARD_CAT, CardType.BEARD_CAT, CardType.BEARD_CAT);
        Player b = playerWith("B");

        assertDoesNotThrow(() -> new CatCombo(new Random())
                .requirePlayable(a, CardType.BEARD_CAT, CatCombo.Size.TRIPLE, b));
    }

    @Test
    void removeCats_pairFromThree_removesTwoAndKeepsTheRest() {
        Player a = playerWith(
                "A", CardType.TACOCAT, CardType.DEFUSE, CardType.TACOCAT, CardType.TACOCAT);

        List<Card> removed = new CatCombo(new Random())
                .removeCats(a, CardType.TACOCAT, CatCombo.Size.PAIR);

        assertEquals(2, countType(removed, CardType.TACOCAT));
        assertEquals(2, removed.size());
        assertEquals(1, countType(a.getHand(), CardType.TACOCAT));
        assertEquals(1, countType(a.getHand(), CardType.DEFUSE));
    }

    @Test
    void removeCats_triple_removesAllThree() {
        Player a = playerWith("A", CardType.CATTERMELON, CardType.CATTERMELON,
                CardType.CATTERMELON);

        List<Card> removed = new CatCombo(new Random())
                .removeCats(a, CardType.CATTERMELON, CatCombo.Size.TRIPLE);

        assertEquals(3, removed.size());
        assertTrue(a.getHand().isEmpty());
    }

    @Test
    void stealRandom_targetHandEmpty_returnsEmptyAndNothingMoves() {
        Player a = playerWith("A", CardType.DEFUSE);
        Player b = playerWith("B");

        Optional<Card> stolen = new CatCombo(new Random()).stealRandom(a, b);

        assertFalse(stolen.isPresent());
        assertEquals(1, a.getHand().size());
    }

    @Test
    void stealRandom_randomFirst_takesTargetsFirstCard() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.DEFUSE, CardType.ATTACK);

        Optional<Card> stolen = new CatCombo(alwaysFirst()).stealRandom(a, b);

        assertEquals(CardType.DEFUSE, stolen.orElseThrow().getTypeofCard());
        assertEquals(1, countType(a.getHand(), CardType.DEFUSE));
        assertEquals(CardType.ATTACK, b.getHand().get(0).getTypeofCard());
        assertEquals(1, b.getHand().size());
    }

    @Test
    void stealRandom_randomLast_takesTargetsLastCard() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.DEFUSE, CardType.ATTACK);

        Optional<Card> stolen = new CatCombo(alwaysLast()).stealRandom(a, b);

        assertEquals(CardType.ATTACK, stolen.orElseThrow().getTypeofCard());
        assertEquals(1, countType(a.getHand(), CardType.ATTACK));
        assertEquals(1, countType(b.getHand(), CardType.DEFUSE));
    }

    @Test
    void takeNamed_targetHasCard_movesOneToCurrentPlayer() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.DEFUSE, CardType.DEFUSE, CardType.NOPE);

        Optional<Card> taken = new CatCombo(new Random()).takeNamed(a, b, CardType.DEFUSE);

        assertEquals(CardType.DEFUSE, taken.orElseThrow().getTypeofCard());
        assertEquals(1, countType(a.getHand(), CardType.DEFUSE));
        assertEquals(1, countType(b.getHand(), CardType.DEFUSE));
        assertEquals(1, countType(b.getHand(), CardType.NOPE));
    }

    @Test
    void takeNamed_targetLacksCard_returnsEmptyAndNothingMoves() {
        Player a = playerWith("A");
        Player b = playerWith("B", CardType.NOPE);

        Optional<Card> taken = new CatCombo(new Random()).takeNamed(a, b, CardType.DEFUSE);

        assertFalse(taken.isPresent());
        assertTrue(a.getHand().isEmpty());
        assertEquals(1, b.getHand().size());
    }
}