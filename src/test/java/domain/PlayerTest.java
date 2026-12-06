package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void constructor_setsNameAliveAndEmptyHand() {
        Player player = new Player("A");

        assertEquals("A", player.getName());
        assertTrue(player.isAlive());
        assertTrue(player.getHand().isEmpty());
    }

    @Test
    void getName_returnsNameGivenAtConstruction() {
        Player player = new Player("B");

        assertEquals("B", player.getName());
    }

    @Test
    void addCard_onEmptyHand_handSizeIsOne() {
        Player player = new Player("A");

        player.addCard(new Card(CardType.SEE_THE_FUTURE));

        assertEquals(1, player.getHand().size());
    }

    @Test
    void getHand_returnedListIsDefensiveCopy() {
        Player player = new Player("A");
        player.addCard(new Card(CardType.SEE_THE_FUTURE));

        player.getHand().clear();

        assertEquals(1, player.getHand().size());
    }

    @Test
    void removeCardOfType_onlyCardMatches_returnsItAndHandIsEmpty() {
        Player player = new Player("A");
        Card defuse = new Card(CardType.DEFUSE);
        player.addCard(defuse);

        Card removed = player.removeCardOfType(CardType.DEFUSE);

        assertSame(defuse, removed);
        assertTrue(player.getHand().isEmpty());
    }

    @Test
    void removeCardOfType_matchNotFirst_removesFirstMatchOnly() {
        Player player = new Player("A");
        Card stf = new Card(CardType.SEE_THE_FUTURE);
        Card defuse1 = new Card(CardType.DEFUSE);
        Card defuse2 = new Card(CardType.DEFUSE);
        player.addCard(stf);
        player.addCard(defuse1);
        player.addCard(defuse2);

        Card removed = player.removeCardOfType(CardType.DEFUSE);

        assertSame(defuse1, removed);
        List<Card> hand = player.getHand();
        assertEquals(2, hand.size());
        assertSame(stf, hand.get(0));
        assertSame(defuse2, hand.get(1));
    }

    @Test
    void removeCardOfType_noMatch_throwsAndHandUnchanged() {
        Player player = new Player("A");
        Card stf = new Card(CardType.SEE_THE_FUTURE);
        player.addCard(stf);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> player.removeCardOfType(CardType.DEFUSE));
        assertEquals("player.card.notInHand", ex.getMessage());
        assertEquals(1, player.getHand().size());
        assertSame(stf, player.getHand().get(0));
    }

    @Test
    void eliminate_alivePlayer_isAliveFalse() {
        Player player = new Player("A");

        player.eliminate();

        assertFalse(player.isAlive());
    }

    @Test
    void eliminate_alreadyEliminated_staysEliminatedWithoutException() {
        Player player = new Player("A");
        player.eliminate();

        player.eliminate();

        assertFalse(player.isAlive());
    }

    @Test
    void hasCard_emptyHand_returnsFalse() {
        Player player = new Player("A");

        assertFalse(player.hasCard(CardType.DEFUSE));
    }

    @Test
    void hasCard_onlyCardMatches_returnsTrue() {
        Player player = new Player("A");
        player.addCard(new Card(CardType.DEFUSE));

        assertTrue(player.hasCard(CardType.DEFUSE));
    }

    @Test
    void hasCard_matchIsLastCard_returnsTrue() {
        Player player = new Player("A");
        player.addCard(new Card(CardType.SEE_THE_FUTURE));
        player.addCard(new Card(CardType.ATTACK));
        player.addCard(new Card(CardType.DEFUSE));

        assertTrue(player.hasCard(CardType.DEFUSE));
    }

    @Test
    void hasCard_noMatchingType_returnsFalse() {
        Player player = new Player("A");
        player.addCard(new Card(CardType.SEE_THE_FUTURE));
        player.addCard(new Card(CardType.ATTACK));

        assertFalse(player.hasCard(CardType.DEFUSE));
    }

    @Test
    void countOf_emptyHand_returnsZero() {
        Player player = new Player("A");

        assertEquals(0, player.countOf(CardType.TACOCAT));
    }

    @Test
    void countOf_twoMatchesAmongOthers_returnsTwo() {
        Player player = new Player("A");
        player.addCard(new Card(CardType.TACOCAT));
        player.addCard(new Card(CardType.DEFUSE));
        player.addCard(new Card(CardType.TACOCAT));

        assertEquals(2, player.countOf(CardType.TACOCAT));
    }

    @Test
    void countOf_noMatchingType_returnsZero() {
        Player player = new Player("A");
        player.addCard(new Card(CardType.DEFUSE));
        player.addCard(new Card(CardType.ATTACK));

        assertEquals(0, player.countOf(CardType.TACOCAT));
    }
}
