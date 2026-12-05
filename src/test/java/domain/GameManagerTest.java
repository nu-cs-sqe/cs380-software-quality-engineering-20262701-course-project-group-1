package domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.easymock.EasyMock;
import org.junit.jupiter.api.Test;

class GameManagerTest {

    private static void giveSpecialCats(Player player, int count) {
        List<CardType> cats = List.of(
                CardType.Special_Cat_1,
                CardType.Special_Cat_2,
                CardType.Special_Cat_3,
                CardType.Special_Cat_4);
        for (int i = 0; i < count; i++) {
            player.addCard(new Card(cats.get(i)));
        }
    }

    private static int countSpecialCats(List<Card> cards) {
        return countType(cards, CardType.Special_Cat_1)
                + countType(cards, CardType.Special_Cat_2)
                + countType(cards, CardType.Special_Cat_3)
                + countType(cards, CardType.Special_Cat_4);
    }

    @Test
    void constructor_getPlayers_isEmpty() {
        GameManager manager = new GameManager();
        assertTrue(manager.getPlayers().isEmpty());
    }

    @Test
    void startNewGame_onePlayer_throwsIllegalArgumentException() {
        GameManager manager = new GameManager();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.startNewGame(List.of("A")));
        assertEquals("gameManager.playerCount.outOfRange", ex.getMessage());
        assertTrue(manager.getPlayers().isEmpty());
    }

    @Test
    void startNewGame_zeroPlayers_throwsIllegalArgumentException() {
        GameManager manager = new GameManager();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.startNewGame(List.of()));
        assertEquals("gameManager.playerCount.outOfRange", ex.getMessage());
    }

    @Test
    void startNewGame_fivePlayers_throwsIllegalArgumentException() {
        GameManager manager = new GameManager();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.startNewGame(List.of("A", "B", "C", "D", "E")));
        assertEquals("gameManager.playerCount.outOfRange", ex.getMessage());
    }

    @Test
    void startNewGame_twoPlayers_storesNames() {
        GameManager manager = new GameManager();

        manager.startNewGame(List.of("A", "B"));

        assertEquals(List.of("A", "B"), namesOf(manager.getPlayers()));
        assertPlayersAlive(manager.getPlayers());
        assertStartingHands(manager.getPlayers());
        assertDrawPile(manager, 1, 4);
        assertRoughCardSupply(manager, 1);
    }

    @Test
    void startNewGame_fourPlayers_storesNames() {
        GameManager manager = new GameManager();

        manager.startNewGame(List.of("A", "B", "C", "D"));

        assertEquals(List.of("A", "B", "C", "D"), namesOf(manager.getPlayers()));
        assertPlayersAlive(manager.getPlayers());
        assertStartingHands(manager.getPlayers());
        assertDrawPile(manager, 3, 2);
        assertRoughCardSupply(manager, 3);
    }

    @Test
    void startNewGame_blankName_throwsIllegalArgumentException() {
        GameManager manager = new GameManager();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.startNewGame(List.of("", "B")));
        assertEquals("gameManager.playerName.blank", ex.getMessage());
        assertTrue(manager.getPlayers().isEmpty());
    }

    @Test
    void getPlayers_returnedListIsDefensiveCopy() {
        GameManager manager = new GameManager();
        manager.startNewGame(List.of("A", "B"));

        manager.getPlayers().clear();

        assertEquals(List.of("A", "B"), namesOf(manager.getPlayers()));
    }

    @Test
    void getDrawPile_returnedListIsDefensiveCopy() {
        GameManager manager = new GameManager();
        manager.startNewGame(List.of("A", "B"));
        int pileSize = manager.getDrawPile().size();

        manager.getDrawPile().clear();

        assertEquals(pileSize, manager.getDrawPile().size());
    }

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

    @Test
    void getCurrentPlayer_twoPlayers_randomFirst_returnsA() {
        GameManager manager = new GameManager(alwaysFirst());

        manager.startNewGame(List.of("A", "B"));

        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void getCurrentPlayer_twoPlayers_randomLast_returnsB() {
        GameManager manager = new GameManager(alwaysLast());

        manager.startNewGame(List.of("A", "B"));

        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void getCurrentPlayer_fourPlayers_randomFirst_returnsA() {
        GameManager manager = new GameManager(alwaysFirst());

        manager.startNewGame(List.of("A", "B", "C", "D"));

        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void getCurrentPlayer_fourPlayers_randomLast_returnsD() {
        GameManager manager = new GameManager(alwaysLast());

        manager.startNewGame(List.of("A", "B", "C", "D"));

        assertEquals("D", manager.getCurrentPlayer().getName());
    }

    private static List<String> namesOf(List<Player> players) {
        List<String> names = new ArrayList<>();
        for (Player player : players) {
            names.add(player.getName());
        }
        return names;
    }

    private static void assertPlayersAlive(List<Player> players) {
        for (Player player : players) {
            assertTrue(player.isAlive());
        }
    }

    private static void assertStartingHands(List<Player> players) {
        for (Player player : players) {
            List<Card> hand = player.getHand();
            assertEquals(6, hand.size());
            assertEquals(1, countType(hand, CardType.Defuse));
            assertEquals(0, countType(hand, CardType.Exploding_Kitten));
            int generics = countType(hand, CardType.See_The_Future)
                    + countType(hand, CardType.Attack)
                    + countType(hand, CardType.Skip)
                    + countType(hand, CardType.Shuffle)
                    + countType(hand, CardType.Gamble_Cat)
                    + countType(hand, CardType.Nope)
                    + countType(hand, CardType.Kitty_Litter)
                    + countType(hand, CardType.Bomb_Squad_Cat)
                    + countType(hand, CardType.Tacocat)
                    + countType(hand, CardType.Cattermelon)
                    + countType(hand, CardType.Beard_Cat)
                    + countType(hand, CardType.Hairy_Potato_Cat);
            assertEquals(5, generics);
        }
    }

    private static void assertDrawPile(GameManager manager, int explodingKittens, int defuses) {
        List<Card> pile = manager.getDrawPile();
        assertEquals(explodingKittens, countType(pile, CardType.Exploding_Kitten));
        assertEquals(defuses, countType(pile, CardType.Defuse));
    }

    private static void assertRoughCardSupply(GameManager manager, int explodingKittens) {
        List<Card> all = new ArrayList<>();
        for (Player player : manager.getPlayers()) {
            all.addAll(player.getHand());
        }
        all.addAll(manager.getDrawPile());
        assertEquals(10, countType(all, CardType.See_The_Future));
        assertEquals(5, countType(all, CardType.Attack));
        assertEquals(4, countType(all, CardType.Skip));
        assertEquals(5, countType(all, CardType.Shuffle));
        assertEquals(4, countType(all, CardType.Gamble_Cat));
        assertEquals(4, countType(all, CardType.Nope));
        assertEquals(4, countType(all, CardType.Kitty_Litter));
        assertEquals(2, countType(all, CardType.Bomb_Squad_Cat));
        assertEquals(4, countType(all, CardType.Tacocat));
        assertEquals(4, countType(all, CardType.Cattermelon));
        assertEquals(4, countType(all, CardType.Beard_Cat));
        assertEquals(4, countType(all, CardType.Hairy_Potato_Cat));
        assertEquals(6, countType(all, CardType.Defuse));
        assertEquals(explodingKittens, countType(all, CardType.Exploding_Kitten));
    }

    /**
     * In a 3-player game started at seat 0, plays until "B" explodes and it is "A"'s turn again.
     */
    private static void eliminateSecondPlayerThroughPlay(GameManager manager) {
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();                                     // A's turn ends; B's turn
        manager.getCurrentPlayer().removeCardOfType(CardType.Defuse);
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.drawCard();                                     // B explodes; C's turn
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();                                     // C's turn ends; A's turn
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

    private static void removeAllOfType(Player player, CardType type) {
        while (player.hasCard(type)) {
            player.removeCardOfType(type);
        }
    }

    @Test
    void getDrawPile_twoPlayers_hasOneKittenAndFourDefuse() {
        GameManager manager = new GameManager();

        manager.startNewGame(List.of("A", "B"));

        List<Card> pile = manager.getDrawPile();
        assertEquals(1, countType(pile, CardType.Exploding_Kitten));
        assertEquals(4, countType(pile, CardType.Defuse));
    }

    @Test
    void getDrawPile_fourPlayers_hasThreeKittensAndTwoDefuse() {
        GameManager manager = new GameManager();

        manager.startNewGame(List.of("A", "B", "C", "D"));

        List<Card> pile = manager.getDrawPile();
        assertEquals(3, countType(pile, CardType.Exploding_Kitten));
        assertEquals(2, countType(pile, CardType.Defuse));
    }

    @Test
    void playAttack_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playAttack);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playAttack_noAttackInHand_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        List<Card> handBefore = manager.getCurrentPlayer().getHand();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playAttack);
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(handBefore, manager.getCurrentPlayer().getHand());
    }

    @Test
    void getDiscardPile_beforeStart_isEmpty() {
        GameManager manager = new GameManager();
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void getDiscardPile_afterStartThreePlayers_isEmpty() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));

        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void getTurnsRemaining_beforeStart_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::getTurnsRemaining);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void getTurnsRemaining_afterStartFourPlayers_isOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));

        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playAttack_twoPlayers_attackDiscardedAndNextPlayerOwesTwo() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card attack = new Card(CardType.Attack);
        manager.getCurrentPlayer().addCard(attack);

        manager.playAttack();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.Attack));
        List<Card> discard = manager.getDiscardPile();
        assertSame(attack, discard.get(discard.size() - 1));
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void getDiscardPile_returnedListIsDefensiveCopy() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();

        manager.getDiscardPile().clear();

        assertEquals(1, manager.getDiscardPile().size());
    }

    @Test
    void startNewGame_afterAttack_discardEmptyAndOneTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();

        manager.startNewGame(List.of("A", "B"));

        assertTrue(manager.getDiscardPile().isEmpty());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playAttack_fourPlayersFromFirstSeat_nextPlayerIsB() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));

        manager.playAttack();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void playAttack_fourPlayersFromLastSeat_wrapsToA() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));

        manager.playAttack();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void playAttack_twoAttacksInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));

        manager.playAttack();

        Player a = manager.getPlayers().get(0);
        assertEquals(1, countType(a.getHand(), CardType.Attack));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Attack));
    }

    @Test
    void playAttack_stackedAttackThreePlayers_passesToThirdPlayerOwingFour() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();                                   // B, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));

        manager.playAttack();

        assertEquals("C", manager.getCurrentPlayer().getName());
        assertEquals(4, manager.getTurnsRemaining());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.Attack));
    }

    @Test
    void playShuffle_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playShuffle);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playShuffle_noShuffleInHand_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        List<Card> handBefore = manager.getCurrentPlayer().getHand();
        List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playShuffle);
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertEquals(handBefore, manager.getCurrentPlayer().getHand());
        assertEquals(pileBefore, manager.getDrawPile());
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playShuffle_twoPlayers_shuffleDiscardedAndDrawPileShuffled() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card shuffle = new Card(CardType.Shuffle);
        manager.getCurrentPlayer().addCard(shuffle);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playShuffle();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.Shuffle));
        List<Card> discard = manager.getDiscardPile();
        assertSame(shuffle, discard.get(discard.size() - 1));

        List<Card> pileAfter = manager.getDrawPile();
        int size = pileBefore.size();
        assertEquals(size, pileAfter.size());
        for (int i = 0; i < size - 1; i++) {
            assertSame(pileBefore.get(i + 1), pileAfter.get(i));
        }
        assertSame(pileBefore.get(0), pileAfter.get(size - 1));
    }

    @Test
    void playShuffle_fourPlayersFromLastSeat_turnDoesNotChange() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Shuffle));

        manager.playShuffle();

        assertEquals("D", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playShuffle_twoShufflesInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Shuffle));
        manager.getCurrentPlayer().addCard(new Card(CardType.Shuffle));

        manager.playShuffle();

        Player a = manager.getPlayers().get(0);
        assertEquals(1, countType(a.getHand(), CardType.Shuffle));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Shuffle));
    }

    @Test
    void playShuffle_whileUnderAttack_turnsRemainingUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();                                   // B, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.Shuffle));

        manager.playShuffle();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void playSeeTheFuture_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSeeTheFuture);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playSeeTheFuture_noSeeTheFutureInHand_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        while (countType(a.getHand(), CardType.See_The_Future) > 0) {
            a.removeCardOfType(CardType.See_The_Future);
        }
        final List<Card> handBefore = a.getHand();
        final List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSeeTheFuture);
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertEquals(handBefore, a.getHand());
        assertEquals(pileBefore, manager.getDrawPile());
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playSeeTheFuture_twoPlayers_returnsTopThreeAndPileUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        while (countType(a.getHand(), CardType.See_The_Future) > 0) {
            a.removeCardOfType(CardType.See_The_Future);
        }
        a.addCard(new Card(CardType.See_The_Future));
        a.addCard(new Card(CardType.See_The_Future));
        a.addCard(new Card(CardType.See_The_Future));
        a.addCard(new Card(CardType.See_The_Future));
        a.addCard(new Card(CardType.See_The_Future));
        final List<Card> pileBefore = manager.getDrawPile();

        List<Card> seen = manager.playSeeTheFuture();

        assertEquals(3, seen.size());
        for (int i = 0; i < 3; i++) {
            assertSame(pileBefore.get(i), seen.get(i));
        }
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.See_The_Future));
        assertEquals(4, countType(a.getHand(), CardType.See_The_Future));
    }

    @Test
    void playSeeTheFuture_fourPlayersFromLastSeat_turnDoesNotChange() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.See_The_Future));
        final List<Card> pileBefore = manager.getDrawPile();

        List<Card> seen = manager.playSeeTheFuture();

        assertEquals(43, pileBefore.size());
        for (int i = 0; i < 3; i++) {
            assertSame(pileBefore.get(i), seen.get(i));
        }
        assertEquals("D", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playSeeTheFuture_whileUnderAttack_turnsRemainingUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();                                   // B, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.See_The_Future));

        manager.playSeeTheFuture();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void playSeeTheFuture_returnedListIsDefensiveCopy() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.See_The_Future));
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playSeeTheFuture().clear();

        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void drawCard_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::drawCard);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void drawCard_twoPlayers_cardGoesToHandAndTurnPasses() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card top = new Card(CardType.See_The_Future);
        manager.placeOnTopOfDrawPile(top);
        int pileBefore = manager.getDrawPile().size();
        final Player a = manager.getCurrentPlayer();

        Card drawn = manager.drawCard();

        assertSame(top, drawn);
        assertTrue(a.getHand().contains(top));
        assertEquals(pileBefore - 1, manager.getDrawPile().size());
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void drawCard_whileUnderAttack_samePlayerOwesOneMoreTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));

        manager.drawCard();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }


    @Test
    void drawCard_fourPlayersFromLastSeat_wrapsToA() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));

        manager.drawCard();

        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void drawCard_explodingKittenWithDefuse_kittenInHandAndTurnWaits() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        Player a = manager.getCurrentPlayer();

        manager.drawCard();

        assertTrue(a.getHand().contains(kitten));
        assertTrue(a.isAlive());
        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void drawCard_explodingKittenWithoutDefuse_playerEliminatedAndKittenDiscarded() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.Defuse);
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);

        manager.drawCard();

        assertFalse(a.isAlive());
        List<Card> discard = manager.getDiscardPile();
        assertSame(kitten, discard.get(discard.size() - 1));
        assertFalse(a.getHand().contains(kitten));
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void drawCard_skipsEliminatedNextPlayer() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));

        manager.drawCard();

        assertEquals("C", manager.getCurrentPlayer().getName());
    }

    @Test
    void drawCard_explodeSkipsAlreadyEliminatedPlayer() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.Defuse);
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));

        manager.drawCard();

        assertFalse(a.isAlive());
        assertEquals("C", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playAttack_skipsEliminatedNextPlayer() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));

        manager.playAttack();

        assertEquals("C", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void isGameOver_beforeStart_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::isGameOver);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void isGameOver_afterStart_bothAlive_false() {
        GameManager manager = new GameManager();
        manager.startNewGame(List.of("A", "B"));

        assertFalse(manager.isGameOver());
    }

    @Test
    void isGameOver_onePlayerLeft_true() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().removeCardOfType(CardType.Defuse);
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));

        manager.drawCard();

        assertTrue(manager.isGameOver());
    }

    @Test
    void isGameOver_threePlayersOneEliminated_false() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        manager.getPlayers().get(0).eliminate();

        assertFalse(manager.isGameOver());
    }

    @Test
    void getWinner_beforeStart_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::getWinner);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void getWinner_gameNotOver_throwsIllegalStateException() {
        GameManager manager = new GameManager();
        manager.startNewGame(List.of("A", "B"));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::getWinner);
        assertEquals("gameManager.notOver", ex.getMessage());
    }

    @Test
    void getWinner_twoPlayersAfterEliminate_returnsSurvivor() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().removeCardOfType(CardType.Defuse);
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));

        manager.drawCard();

        assertEquals("B", manager.getWinner().getName());
    }

    @Test
    void getWinner_threePlayersTwoEliminated_returnsSurvivor() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        manager.getPlayers().get(0).eliminate();
        manager.getPlayers().get(1).eliminate();

        assertEquals("C", manager.getWinner().getName());
    }

    @Test
    void playDefuse_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playDefuse(0));
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playDefuse_noKittenInHand_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        List<Card> handBefore = manager.getCurrentPlayer().getHand();
        List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playDefuse(0));
        assertEquals("gameManager.defuse.noKitten", ex.getMessage());
        assertEquals(handBefore, manager.getCurrentPlayer().getHand());
        assertEquals(pileBefore, manager.getDrawPile());
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playDefuse_afterDrawingKitten_reinsertsAtTopAndEndsTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        Player a = manager.getCurrentPlayer();
        manager.drawCard();

        manager.playDefuse(0);

        assertFalse(a.getHand().contains(kitten));
        assertEquals(0, countType(a.getHand(), CardType.Defuse));
        List<Card> discard = manager.getDiscardPile();
        assertEquals(CardType.Defuse, discard.get(discard.size() - 1).getTypeofCard());
        assertSame(kitten, manager.getDrawPile().get(0));
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void playDefuse_afterDrawingKitten_reinsertsAtBottomAndEndsTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        manager.drawCard();
        int bottomIndex = manager.getDrawPile().size();

        manager.playDefuse(bottomIndex);

        List<Card> pile = manager.getDrawPile();
        assertSame(kitten, pile.get(pile.size() - 1));
        List<Card> discard = manager.getDiscardPile();
        assertEquals(CardType.Defuse, discard.get(discard.size() - 1).getTypeofCard());
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void playDefuse_whileUnderAttack_samePlayerOwesOneMoreTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.drawCard();

        manager.playDefuse(0);

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playDefuse_fourPlayersFromLastSeat_wrapsToA() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.drawCard();

        manager.playDefuse(0);

        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void playDefuse_twoDefusesInHand_removesExactlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Defuse));
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.drawCard();

        manager.playDefuse(0);

        assertEquals(1, countType(a.getHand(), CardType.Defuse));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Defuse));
    }

    @Test
    void playDefuse_invalidReinsertIndex_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        Player a = manager.getCurrentPlayer();
        manager.drawCard();
        List<Card> handBefore = a.getHand();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playDefuse(-1));
        assertEquals("gameManager.defuse.invalidIndex", ex.getMessage());
        assertEquals(handBefore, a.getHand());
        assertTrue(a.getHand().contains(kitten));
        assertEquals(1, countType(a.getHand(), CardType.Defuse));
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playDefuse_reinsertIndexPastBottom_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        Player a = manager.getCurrentPlayer();
        manager.drawCard();
        List<Card> handBefore = a.getHand();
        int pastBottom = manager.getDrawPileSize() + 1;

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playDefuse(pastBottom));
        assertEquals("gameManager.defuse.invalidIndex", ex.getMessage());
        assertEquals(handBefore, a.getHand());
        assertTrue(a.getHand().contains(kitten));
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playDefuse_noDefuseInHand_throwsAndKittenStays() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        Player a = manager.getCurrentPlayer();
        manager.drawCard();
        a.removeCardOfType(CardType.Defuse);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playDefuse(0));
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertTrue(a.getHand().contains(kitten));
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playGambleCat_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playGambleCat);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playGambleCat_noGambleCatInHand_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        final List<Card> handBefore = manager.getCurrentPlayer().getHand();
        final List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playGambleCat);
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(handBefore, manager.getCurrentPlayer().getHand());
        assertEquals(pileBefore, manager.getDrawPile());
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playGambleCat_twoPlayersLucky_turnEndsWithoutDrawing() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));
        final List<Card> pileBefore = manager.getDrawPile();

        boolean turnEnded = manager.playGambleCat();

        assertTrue(turnEnded);
        List<Card> discard = manager.getDiscardPile();
        assertEquals(CardType.Gamble_Cat, discard.get(discard.size() - 1).getTypeofCard());
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playGambleCat_fourPlayersLucky_nextPlayerIsB() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));

        assertTrue(manager.playGambleCat());
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void playGambleCat_fourPlayersUnlucky_turnContinues() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));
        final List<Card> pileBefore = manager.getDrawPile();

        boolean turnEnded = manager.playGambleCat();

        assertFalse(turnEnded);
        assertEquals("D", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playGambleCat_unlucky_turnEndsAfterSecondDraw() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));

        manager.drawCard();
        assertEquals("D", manager.getCurrentPlayer().getName());

        manager.drawCard();
        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void playGambleCat_unluckyMidDraw_cannotPlayCards() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.Gamble_Cat));
        b.addCard(new Card(CardType.Attack));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playAttack);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(1, countType(b.getHand(), CardType.Attack));
    }

    @Test
    void playGambleCat_unluckyKittenDefused_countsAsOneDraw() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));

        manager.drawCard();
        manager.playDefuse(manager.getDrawPile().size());
        assertEquals("B", manager.getCurrentPlayer().getName());

        manager.drawCard();
        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void playGambleCat_luckyWhileUnderAttack_cancelsOneTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();                                   // B, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));

        assertTrue(manager.playGambleCat());
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playGambleCat_unluckyWhileUnderAttack_twoDrawsThenOneTurnLeft() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();                                   // A, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));

        manager.drawCard();
        manager.drawCard();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playGambleCat_unluckyThenAttackBeforeDrawing_extraDrawCancelled() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.Gamble_Cat));
        b.addCard(new Card(CardType.Attack));
        manager.playGambleCat();

        manager.playAttack();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playGambleCat_twoGambleCatsInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Gamble_Cat));
        a.addCard(new Card(CardType.Gamble_Cat));

        manager.playGambleCat();

        assertEquals(1, countType(a.getHand(), CardType.Gamble_Cat));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Gamble_Cat));
    }

    @Test
    void playGambleCat_unlucky_asksRandomForOneCoinFlip() {
        Random random = EasyMock.createNiceMock(Random.class);
        EasyMock.replay(random);
        GameManager manager = new GameManager(random);
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));

        EasyMock.resetToStrict(random);
        EasyMock.expect(random.nextInt(2)).andReturn(1);
        EasyMock.replay(random);

        boolean turnEnded = manager.playGambleCat();

        assertFalse(turnEnded);
        assertEquals("A", manager.getCurrentPlayer().getName());
        EasyMock.verify(random);
    }

    @Test
    void playGambleCat_lucky_asksRandomForOneCoinFlip() {
        Random random = EasyMock.createNiceMock(Random.class);
        EasyMock.replay(random);
        GameManager manager = new GameManager(random);
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));

        EasyMock.resetToStrict(random);
        EasyMock.expect(random.nextInt(2)).andReturn(0);
        EasyMock.replay(random);

        boolean turnEnded = manager.playGambleCat();

        assertTrue(turnEnded);
        assertEquals("B", manager.getCurrentPlayer().getName());
        EasyMock.verify(random);
    }

    @Test
    void playGambleCat_unluckyKittenOnSecondDraw_canStillDefuse() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Gamble_Cat));
        manager.playGambleCat();
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));

        manager.drawCard();                                   // first draw, now mid-draw
        manager.drawCard();                                   // second draw: the Kitten
        manager.playDefuse(manager.getDrawPile().size());

        List<Card> pile = manager.getDrawPile();
        assertSame(kitten, pile.get(pile.size() - 1));
        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void getDrawPileSize_beforeStart_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::getDrawPileSize);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void getDrawPileSize_afterStart_matchesDrawPile() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));

        assertEquals(manager.getDrawPile().size(), manager.getDrawPileSize());
    }

    @Test
    void getDrawPileSize_afterDraw_isOneSmaller() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        final int sizeBefore = manager.getDrawPileSize();

        manager.drawCard();

        assertEquals(sizeBefore - 1, manager.getDrawPileSize());
    }

    @Test
    void startNewGame_twoPlayers_drawPileHasOneOfEachSpecialCat() {
        GameManager manager = new GameManager();

        manager.startNewGame(List.of("A", "B"));

        List<Card> pile = manager.getDrawPile();
        assertEquals(1, countType(pile, CardType.Special_Cat_1));
        assertEquals(1, countType(pile, CardType.Special_Cat_2));
        assertEquals(1, countType(pile, CardType.Special_Cat_3));
        assertEquals(1, countType(pile, CardType.Special_Cat_4));
        for (Player player : manager.getPlayers()) {
            assertEquals(0, countSpecialCats(player.getHand()));
        }
    }

    @Test
    void startNewGame_fourPlayers_drawPileHasOneOfEachSpecialCat() {
        GameManager manager = new GameManager();

        manager.startNewGame(List.of("A", "B", "C", "D"));

        assertEquals(4, countSpecialCats(manager.getDrawPile()));
        for (Player player : manager.getPlayers()) {
            assertEquals(0, countSpecialCats(player.getHand()));
        }
    }

    @Test
    void startNewGame_randomFirst_deckShuffledBeforeDealing() {
        GameManager manager = new GameManager(alwaysFirst());

        manager.startNewGame(List.of("A", "B"));

        Player b = manager.getPlayers().get(1);
        assertEquals(1, countType(b.getHand(), CardType.Attack));
    }

    @Test
    void startNewGame_randomFirst_deckShuffledAfterAddingKittensAndSpecialCats() {
        GameManager manager = new GameManager(alwaysFirst());

        manager.startNewGame(List.of("A", "B"));

        List<Card> pile = manager.getDrawPile();
        assertEquals(CardType.Attack, pile.get(pile.size() - 1).getTypeofCard());
    }

    @Test
    void startNewGame_again_replacesPlayers() {
        GameManager manager = new GameManager();
        manager.startNewGame(List.of("A", "B"));

        manager.startNewGame(List.of("C", "D", "E"));

        assertEquals(List.of("C", "D", "E"), namesOf(manager.getPlayers()));
    }

    @Test
    void playSpecialCatSet_twoPlayersAllFourCats_opponentEliminatedAndCurrentWins() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        giveSpecialCats(a, 4);

        Player eliminated = manager.playSpecialCatSet();

        assertSame(b, eliminated);
        assertFalse(b.isAlive());
        assertTrue(manager.isGameOver());
        assertSame(a, manager.getWinner());
        assertEquals(0, countSpecialCats(a.getHand()));
        assertEquals(4, countSpecialCats(manager.getDiscardPile()));
    }

    @Test
    void playSpecialCatSet_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSpecialCatSet);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playSpecialCatSet_threePlayersAlive_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        giveSpecialCats(a, 4);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSpecialCatSet);
        assertEquals("gameManager.catSet.needTwoPlayers", ex.getMessage());
        assertEquals(4, countSpecialCats(a.getHand()));
        assertTrue(manager.getDiscardPile().isEmpty());
        assertFalse(manager.isGameOver());
    }

    @Test
    void playSpecialCatSet_twoPlayersOnlyThreeCats_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        giveSpecialCats(a, 3);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSpecialCatSet);
        assertEquals("gameManager.catSet.incomplete", ex.getMessage());
        assertEquals(3, countSpecialCats(a.getHand()));
        assertTrue(manager.getDiscardPile().isEmpty());
        assertTrue(manager.getPlayers().get(1).isAlive());
    }

    @Test
    void playSpecialCatSet_threePlayersOneEliminated_eliminatesLastOpponent() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        Player a = manager.getCurrentPlayer();
        Player c = manager.getPlayers().get(2);
        giveSpecialCats(a, 4);

        Player eliminated = manager.playSpecialCatSet();

        assertSame(c, eliminated);
        assertTrue(manager.isGameOver());
        assertSame(a, manager.getWinner());
    }

    @Test
    void playSpecialCatSet_fourPlayersAlive_throwsIllegalStateException() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        giveSpecialCats(manager.getCurrentPlayer(), 4);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSpecialCatSet);
        assertEquals("gameManager.catSet.needTwoPlayers", ex.getMessage());
    }

    @Test
    void playSpecialCatSet_unluckyMidDraw_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.Gamble_Cat));
        giveSpecialCats(b, 4);
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSpecialCatSet);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertEquals(4, countSpecialCats(b.getHand()));
        assertTrue(manager.getPlayers().get(0).isAlive());
    }

    @Test
    void playNope_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playNope(new Player("A")));
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playNope_playerHasNoNope_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getPlayers().get(1);
        while (b.hasCard(CardType.Nope)) {
            b.removeCardOfType(CardType.Nope);
        }

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playNope(b));
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertTrue(manager.getDiscardPile().isEmpty());
        assertFalse(manager.isNoped());
    }

    @Test
    void playNope_otherPlayerHoldsNope_nopeDiscardedAndActionNoped() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        final Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        b.addCard(new Card(CardType.Nope));
        int nopesBefore = countType(b.getHand(), CardType.Nope);

        manager.playNope(b);

        List<Card> discard = manager.getDiscardPile();
        assertEquals(CardType.Nope, discard.get(discard.size() - 1).getTypeofCard());
        assertEquals(nopesBefore - 1, countType(b.getHand(), CardType.Nope));
        assertTrue(manager.isNoped());
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playNope_holdsTwoNopes_onlyOneDiscarded() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getPlayers().get(1);
        b.addCard(new Card(CardType.Nope));
        b.addCard(new Card(CardType.Nope));
        int nopesBefore = countType(b.getHand(), CardType.Nope);

        manager.playNope(b);

        assertEquals(1, countType(manager.getDiscardPile(), CardType.Nope));
        assertEquals(nopesBefore - 1, countType(b.getHand(), CardType.Nope));
    }

    @Test
    void playNope_nopeOnNope_notNoped() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Nope));
        b.addCard(new Card(CardType.Nope));

        manager.playNope(b);
        manager.playNope(a);

        assertFalse(manager.isNoped());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.Nope));
    }

    @Test
    void playNope_eliminatedPlayer_throwsAndNopeKept() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        Player b = manager.getPlayers().get(1);
        b.addCard(new Card(CardType.Nope));
        int nopesBefore = countType(b.getHand(), CardType.Nope);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playNope(b));
        assertEquals("gameManager.nope.eliminated", ex.getMessage());
        assertEquals(nopesBefore, countType(b.getHand(), CardType.Nope));
        assertFalse(manager.isNoped());
    }

    @Test
    void playNope_unluckyMidDraw_throwsAndNopeKept() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        final Player a = manager.getPlayers().get(0);
        b.addCard(new Card(CardType.Gamble_Cat));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();
        a.addCard(new Card(CardType.Nope));
        int nopesBefore = countType(a.getHand(), CardType.Nope);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playNope(a));
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertEquals(nopesBefore, countType(a.getHand(), CardType.Nope));
    }

    @Test
    void isNoped_afterStartNewGame_isFalse() {
        GameManager manager = new GameManager();
        manager.startNewGame(List.of("A", "B"));

        assertFalse(manager.isNoped());
    }

    @Test
    void isNoped_nopedThenNewGame_isFalse() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getPlayers().get(1);
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);

        manager.startNewGame(List.of("A", "B"));

        assertFalse(manager.isNoped());
    }

    @Test
    void playAttack_noped_attackDiscardedAndTurnUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Attack));
        final int attacksBefore = countType(a.getHand(), CardType.Attack);
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);

        manager.playAttack();

        assertEquals(attacksBefore - 1, countType(a.getHand(), CardType.Attack));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Attack));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
        assertFalse(manager.isNoped());
    }

    @Test
    void playAttack_nopeOnNope_attackHappens() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        final Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Attack));
        a.addCard(new Card(CardType.Nope));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);
        manager.playNope(a);

        manager.playAttack();

        assertSame(b, manager.getCurrentPlayer());
        assertEquals(2, manager.getTurnsRemaining());
        assertFalse(manager.isNoped());
    }

    @Test
    void playShuffle_noped_drawPileUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        final Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Shuffle));
        b.addCard(new Card(CardType.Nope));
        final List<Card> pileBefore = manager.getDrawPile();
        manager.playNope(b);

        manager.playShuffle();

        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Shuffle));
        assertFalse(manager.isNoped());
    }

    @Test
    void playSeeTheFuture_noped_returnsEmptyList() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.See_The_Future));
        b.addCard(new Card(CardType.Nope));
        final List<Card> pileBefore = manager.getDrawPile();
        manager.playNope(b);

        List<Card> seen = manager.playSeeTheFuture();

        assertTrue(seen.isEmpty());
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.See_The_Future));
        assertFalse(manager.isNoped());
    }

    @Test
    void playSeeTheFuture_noped_returnedListCanBeChanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.See_The_Future));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);

        List<Card> seen = manager.playSeeTheFuture();
        seen.add(new Card(CardType.Defuse));

        assertEquals(1, seen.size());
    }

    @Test
    void playGambleCat_noped_noLuckyOrUnluckyEffect() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Gamble_Cat));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);

        boolean turnEnded = manager.playGambleCat();

        assertFalse(turnEnded);
        assertSame(a, manager.getCurrentPlayer());
        assertFalse(manager.isNoped());
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();
        assertSame(b, manager.getCurrentPlayer());
    }

    @Test
    void playCatPair_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatPair(CardType.Tacocat, new Player("A")));
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playCatTriple_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatTriple(
                        CardType.Tacocat, new Player("A"), CardType.Defuse));
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playCatPair_notCat_throwsAndHandsUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Attack));
        a.addCard(new Card(CardType.Attack));
        final List<Card> handA = a.getHand();
        final List<Card> handB = b.getHand();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatPair(CardType.Attack, b));
        assertEquals("gameManager.cat.notACat", ex.getMessage());
        assertEquals(handA, a.getHand());
        assertEquals(handB, b.getHand());
    }

    @Test
    void playCatPair_specialCat_throwsAndHandsUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Special_Cat_1));
        a.addCard(new Card(CardType.Special_Cat_1));
        final List<Card> handA = a.getHand();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatPair(CardType.Special_Cat_1, b));
        assertEquals("gameManager.cat.notACat", ex.getMessage());
        assertEquals(handA, a.getHand());
    }

    @Test
    void playCatTriple_notCat_throwsAndHandsUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Attack));
        a.addCard(new Card(CardType.Attack));
        a.addCard(new Card(CardType.Attack));
        final List<Card> handA = a.getHand();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatTriple(CardType.Attack, b, CardType.Defuse));
        assertEquals("gameManager.cat.notACat", ex.getMessage());
        assertEquals(handA, a.getHand());
    }

    @Test
    void playCatPair_onlyOneCat_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        final List<Card> handA = a.getHand();
        final List<Card> handB = b.getHand();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatPair(CardType.Tacocat, b));
        assertEquals("gameManager.catPair.needTwo", ex.getMessage());
        assertEquals(handA, a.getHand());
        assertEquals(handB, b.getHand());
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playCatTriple_onlyTwoCats_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        final List<Card> handA = a.getHand();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatTriple(CardType.Tacocat, b, CardType.Defuse));
        assertEquals("gameManager.catTriple.needThree", ex.getMessage());
        assertEquals(handA, a.getHand());
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playCatPair_targetIsSelf_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        final List<Card> handA = a.getHand();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatPair(CardType.Tacocat, a));
        assertEquals("gameManager.cat.targetSelf", ex.getMessage());
        assertEquals(handA, a.getHand());
    }

    @Test
    void playCatPair_targetEliminated_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        final List<Card> handA = a.getHand();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatPair(CardType.Tacocat, b));
        assertEquals("gameManager.cat.targetEliminated", ex.getMessage());
        assertEquals(handA, a.getHand());
    }

    @Test
    void playCatPair_unluckyMidDraw_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        final Player a = manager.getPlayers().get(0);
        b.addCard(new Card(CardType.Gamble_Cat));
        b.addCard(new Card(CardType.Tacocat));
        b.addCard(new Card(CardType.Tacocat));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();
        final List<Card> handB = b.getHand();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatPair(CardType.Tacocat, a));
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertEquals(handB, b.getHand());
    }

    @Test
    void playCatTriple_targetIsSelf_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatTriple(CardType.Tacocat, a, CardType.Defuse));
        assertEquals("gameManager.cat.targetSelf", ex.getMessage());
    }

    @Test
    void playCatPair_randomFirst_stealsTargetsFirstCard() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        removeAllOfType(b, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        final CardType firstType = b.getHand().get(0).getTypeofCard();
        final int aHadBefore = countType(a.getHand(), firstType);
        final int bSizeBefore = b.getHand().size();

        Optional<Card> stolen = manager.playCatPair(CardType.Tacocat, b);

        assertTrue(stolen.isPresent());
        assertEquals(firstType, stolen.get().getTypeofCard());
        assertEquals(aHadBefore + 1, countType(a.getHand(), firstType));
        assertEquals(bSizeBefore - 1, b.getHand().size());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.Tacocat));
        assertEquals(0, countType(a.getHand(), CardType.Tacocat));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playCatPair_randomLast_stealsTargetsLastCard() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        Player a = manager.getPlayers().get(0);
        removeAllOfType(a, CardType.Tacocat);
        removeAllOfType(b, CardType.Tacocat);
        b.addCard(new Card(CardType.Tacocat));
        b.addCard(new Card(CardType.Tacocat));
        List<Card> handA = a.getHand();
        final CardType lastType = handA.get(handA.size() - 1).getTypeofCard();

        Optional<Card> stolen = manager.playCatPair(CardType.Tacocat, a);

        assertEquals(lastType, stolen.get().getTypeofCard());
    }

    @Test
    void playCatPair_threeCats_discardsOnlyTwo() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        removeAllOfType(b, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));

        manager.playCatPair(CardType.Tacocat, b);

        assertEquals(2, countType(manager.getDiscardPile(), CardType.Tacocat));
        assertEquals(1, countType(a.getHand(), CardType.Tacocat));
    }

    @Test
    void playCatPair_targetHandEmpty_catsDiscardedNothingStolen() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        while (!b.getHand().isEmpty()) {
            b.removeCardOfType(b.getHand().get(0).getTypeofCard());
        }
        removeAllOfType(a, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        final int aSizeBefore = a.getHand().size();

        Optional<Card> stolen = manager.playCatPair(CardType.Tacocat, b);

        assertTrue(stolen.isEmpty());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.Tacocat));
        assertEquals(aSizeBefore - 2, a.getHand().size());
    }

    @Test
    void playCatTriple_targetHasWanted_takesIt() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        final int aDefusesBefore = countType(a.getHand(), CardType.Defuse);
        final int bDefusesBefore = countType(b.getHand(), CardType.Defuse);

        Optional<Card> taken = manager.playCatTriple(CardType.Tacocat, b, CardType.Defuse);

        assertEquals(CardType.Defuse, taken.get().getTypeofCard());
        assertEquals(aDefusesBefore + 1, countType(a.getHand(), CardType.Defuse));
        assertEquals(bDefusesBefore - 1, countType(b.getHand(), CardType.Defuse));
        assertEquals(3, countType(manager.getDiscardPile(), CardType.Tacocat));
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void playCatTriple_targetHasTwoWanted_takesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        removeAllOfType(b, CardType.Defuse);
        b.addCard(new Card(CardType.Defuse));
        b.addCard(new Card(CardType.Defuse));

        manager.playCatTriple(CardType.Tacocat, b, CardType.Defuse);

        assertEquals(1, countType(b.getHand(), CardType.Defuse));
    }

    @Test
    void playCatTriple_targetLacksWanted_catsDiscardedNothingTaken() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        removeAllOfType(b, CardType.Attack);
        final List<Card> handB = b.getHand();

        Optional<Card> taken = manager.playCatTriple(CardType.Tacocat, b, CardType.Attack);

        assertTrue(taken.isEmpty());
        assertEquals(3, countType(manager.getDiscardPile(), CardType.Tacocat));
        assertEquals(handB, b.getHand());
    }

    @Test
    void playCatTriple_fourCats_discardsOnlyThree() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        for (int i = 0; i < 4; i++) {
            a.addCard(new Card(CardType.Tacocat));
        }

        manager.playCatTriple(CardType.Tacocat, b, CardType.Defuse);

        assertEquals(3, countType(manager.getDiscardPile(), CardType.Tacocat));
        assertEquals(1, countType(a.getHand(), CardType.Tacocat));
    }

    @Test
    void playCatPair_noped_catsDiscardedNothingStolen() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);
        final List<Card> handB = b.getHand();

        Optional<Card> stolen = manager.playCatPair(CardType.Tacocat, b);

        assertTrue(stolen.isEmpty());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.Tacocat));
        assertEquals(handB, b.getHand());
        assertFalse(manager.isNoped());
    }

    @Test
    void playCatPair_nopeOnNope_stealHappens() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Nope));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);
        manager.playNope(a);
        final int bSizeBefore = b.getHand().size();

        manager.playCatPair(CardType.Tacocat, b);

        assertEquals(bSizeBefore - 1, b.getHand().size());
        assertFalse(manager.isNoped());
    }

    @Test
    void playCatTriple_noped_catsDiscardedNothingTaken() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.Tacocat);
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        a.addCard(new Card(CardType.Tacocat));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);
        final int bDefusesBefore = countType(b.getHand(), CardType.Defuse);

        Optional<Card> taken = manager.playCatTriple(CardType.Tacocat, b, CardType.Defuse);

        assertTrue(taken.isEmpty());
        assertEquals(3, countType(manager.getDiscardPile(), CardType.Tacocat));
        assertEquals(bDefusesBefore, countType(b.getHand(), CardType.Defuse));
        assertFalse(manager.isNoped());
    }

    @Test
    void playSkip_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSkip);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playSkip_noSkipInHand_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        final List<Card> handBefore = manager.getCurrentPlayer().getHand();
        final List<Card> discardBefore = manager.getDiscardPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSkip);
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(handBefore, manager.getCurrentPlayer().getHand());
        assertEquals(discardBefore, manager.getDiscardPile());
    }

    @Test
    void playSkip_twoPlayers_skipDiscardedAndTurnPassesWithoutDrawing() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card skip = new Card(CardType.Skip);
        manager.getCurrentPlayer().addCard(skip);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playSkip();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.Skip));
        List<Card> discard = manager.getDiscardPile();
        assertSame(skip, discard.get(discard.size() - 1));
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playSkip_fourPlayers_nextPlayerIsB() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Skip));
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playSkip();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playSkip_fourPlayers_wrapsFromLastSeatToA() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Skip));

        manager.playSkip();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playSkip_twoSkipsInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Skip));
        a.addCard(new Card(CardType.Skip));

        manager.playSkip();

        assertEquals(1, countType(a.getHand(), CardType.Skip));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Skip));
    }

    @Test
    void playSkip_whileUnderAttack_cancelsOneOwedTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();
        manager.getCurrentPlayer().addCard(new Card(CardType.Skip));
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playSkip();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playSkip_twiceWhileUnderAttack_advancesAfterSecond() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.Skip));
        b.addCard(new Card(CardType.Skip));

        manager.playSkip();
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());

        manager.playSkip();
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playSkip_skipsEliminatedNextPlayer() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        manager.getCurrentPlayer().addCard(new Card(CardType.Skip));
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playSkip();

        assertEquals("C", manager.getCurrentPlayer().getName());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playSkip_unluckyMidDraw_throwsMustFinishDrawing() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.Gamble_Cat));
        b.addCard(new Card(CardType.Skip));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSkip);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(1, countType(b.getHand(), CardType.Skip));
    }

    @Test
    void playSkip_afterUnluckyBeforeDrawing_cancelsExtraDrawAndEndsTurn() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.Gamble_Cat));
        Card skip = new Card(CardType.Skip);
        b.addCard(skip);
        manager.playGambleCat();
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playSkip();

        List<Card> discard = manager.getDiscardPile();
        assertSame(skip, discard.get(discard.size() - 1));
        assertEquals(0, countType(b.getHand(), CardType.Skip));
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playSkip_noped_skipDiscardedAndTurnUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Skip));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);

        manager.playSkip();

        assertEquals(0, countType(a.getHand(), CardType.Skip));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Skip));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
        assertFalse(manager.isNoped());
    }

    @Test
    void playSkip_nopeOnNope_skipHappens() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Skip));
        a.addCard(new Card(CardType.Nope));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);
        manager.playNope(a);

        manager.playSkip();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertFalse(manager.isNoped());
    }

    @Test
    void playKittyLitter_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playKittyLitter);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playKittyLitter_noKittyLitterInHand_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        List<Card> handBefore = manager.getCurrentPlayer().getHand();
        List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playKittyLitter);
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertEquals(handBefore, manager.getCurrentPlayer().getHand());
        assertEquals(pileBefore, manager.getDrawPile());
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playKittyLitter_twoPlayers_discardedAndTopCardMovedToBottom() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kittyLitter = new Card(CardType.Kitty_Litter);
        manager.getCurrentPlayer().addCard(kittyLitter);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playKittyLitter();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.Kitty_Litter));
        List<Card> discard = manager.getDiscardPile();
        assertSame(kittyLitter, discard.get(discard.size() - 1));

        List<Card> pileAfter = manager.getDrawPile();
        int size = pileBefore.size();
        assertEquals(size, pileAfter.size());
        for (int i = 0; i < size - 1; i++) {
            assertSame(pileBefore.get(i + 1), pileAfter.get(i));
        }
        assertSame(pileBefore.get(0), pileAfter.get(size - 1));
    }

    @Test
    void playKittyLitter_twoPlayers_turnDoesNotChange() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Kitty_Litter));

        manager.playKittyLitter();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playKittyLitter_whileUnderAttack_turnsRemainingUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();
        manager.getCurrentPlayer().addCard(new Card(CardType.Kitty_Litter));

        manager.playKittyLitter();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void playKittyLitter_twoInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Kitty_Litter));
        a.addCard(new Card(CardType.Kitty_Litter));

        manager.playKittyLitter();

        assertEquals(1, countType(a.getHand(), CardType.Kitty_Litter));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Kitty_Litter));
    }


    @Test
    void playKittyLitter_unluckyMidDraw_throwsMustFinishDrawing() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.Gamble_Cat));
        b.addCard(new Card(CardType.Kitty_Litter));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();
        final List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playKittyLitter);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertEquals(1, countType(b.getHand(), CardType.Kitty_Litter));
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playKittyLitter_noped_discardedAndDrawPileUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Kitty_Litter));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playKittyLitter();

        assertEquals(1, countType(manager.getDiscardPile(), CardType.Kitty_Litter));
        assertEquals(pileBefore, manager.getDrawPile());
        assertFalse(manager.isNoped());
    }

    @Test
    void playKittyLitter_nopeOnNope_topCardMovedToBottom() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Kitty_Litter));
        a.addCard(new Card(CardType.Nope));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);
        manager.playNope(a);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playKittyLitter();

        List<Card> pileAfter = manager.getDrawPile();
        assertSame(pileBefore.get(0), pileAfter.get(pileAfter.size() - 1));
        assertSame(pileBefore.get(1), pileAfter.get(0));
        assertFalse(manager.isNoped());
    }

    @Test
    void playBombSquadCat_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playBombSquadCat_noBombSquadCatInHand_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        final List<Card> handBefore = manager.getCurrentPlayer().getHand();
        final List<Card> discardBefore = manager.getDiscardPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(handBefore, manager.getCurrentPlayer().getHand());
        assertEquals(discardBefore, manager.getDiscardPile());
        assertFalse(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_twoPlayers_cardDiscardedAndChargeArmed() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card bombSquadCat = new Card(CardType.Bomb_Squad_Cat);
        manager.getCurrentPlayer().addCard(bombSquadCat);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playBombSquadCat();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.Bomb_Squad_Cat));
        List<Card> discard = manager.getDiscardPile();
        assertSame(bombSquadCat, discard.get(discard.size() - 1));
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(pileBefore, manager.getDrawPile());
        assertTrue(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_twoInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        a.addCard(new Card(CardType.Bomb_Squad_Cat));

        manager.playBombSquadCat();

        assertEquals(1, countType(a.getHand(), CardType.Bomb_Squad_Cat));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Bomb_Squad_Cat));
        assertTrue(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_alreadyArmed_secondPlayRejected() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.bombSquad.alreadyArmed", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.Bomb_Squad_Cat));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Bomb_Squad_Cat));
        assertTrue(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_kittenPending_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.drawCard();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        final List<Card> discardBefore = manager.getDiscardPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.Bomb_Squad_Cat));
        assertEquals(1, countType(a.getHand(), CardType.Exploding_Kitten));
        assertEquals(discardBefore, manager.getDiscardPile());
    }

    @Test
    void playBombSquadCat_unluckyMidDraw_throwsMustFinishDrawing() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.Gamble_Cat));
        b.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(1, countType(b.getHand(), CardType.Bomb_Squad_Cat));
    }

    @Test
    void playBombSquadCat_noped_chargeStillArmed() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        b.addCard(new Card(CardType.Nope));
        manager.playNope(b);

        manager.playBombSquadCat();

        assertEquals(1, countType(manager.getDiscardPile(), CardType.Bomb_Squad_Cat));
        assertTrue(manager.isBombSquadArmed());
        assertFalse(manager.isNoped());
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void drawCard_armedBombSquad_kittenWaitsWithoutDefuse() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.Defuse);
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);

        Card drawn = manager.drawCard();

        assertSame(kitten, drawn);
        assertTrue(a.getHand().contains(kitten));
        assertTrue(a.isAlive());
        assertSame(a, manager.getCurrentPlayer());
        assertFalse(manager.isBombSquadArmed());
    }

    @Test
    void playDefuse_bombSquadTriggered_defuseCardNotUsed() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        manager.drawCard();

        manager.playDefuse(0);

        List<Card> pile = manager.getDrawPile();
        assertSame(kitten, pile.get(0));
        assertEquals(1, countType(a.getHand(), CardType.Defuse));
        assertEquals(0, countType(manager.getDiscardPile(), CardType.Defuse));
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void playDefuse_bombSquadTriggered_reinsertTop_noDefuseDiscarded() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.Defuse);
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        manager.drawCard();

        manager.playDefuse(0);

        List<Card> pile = manager.getDrawPile();
        assertSame(kitten, pile.get(0));
        assertEquals(0, countType(a.getHand(), CardType.Exploding_Kitten));
        assertEquals(0, countType(manager.getDiscardPile(), CardType.Defuse));
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playDefuse_bombSquadTriggered_reinsertBottom() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.Defuse);
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        Card kitten = new Card(CardType.Exploding_Kitten);
        manager.placeOnTopOfDrawPile(kitten);
        manager.drawCard();

        manager.playDefuse(manager.getDrawPile().size());

        List<Card> pile = manager.getDrawPile();
        assertSame(kitten, pile.get(pile.size() - 1));
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void playDefuse_bombSquadTriggered_invalidIndex_kittenStaysWaiting() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.Defuse);
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.drawCard();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playDefuse(-1));
        assertEquals("gameManager.defuse.invalidIndex", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.Exploding_Kitten));
        assertTrue(a.isAlive());
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void playBombSquadCat_bombSquadKittenPending_secondPlayRejected() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.Defuse);
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.drawCard();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.Bomb_Squad_Cat));
        assertEquals(1, countType(a.getHand(), CardType.Exploding_Kitten));
    }

    @Test
    void playShuffle_bombSquadKittenPending_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.Defuse);
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.drawCard();
        a.addCard(new Card(CardType.Shuffle));
        final List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playShuffle);
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.Shuffle));
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(a.getHand(), CardType.Exploding_Kitten));
    }

    @Test
    void drawCard_bombSquadKittenPending_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.Defuse);
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.drawCard();
        final List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::drawCard);
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(a.getHand(), CardType.Exploding_Kitten));
    }

    @Test
    void drawCard_armedBombSquad_normalCard_chargeExpiresAndTurnPasses() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        Card top = new Card(CardType.See_The_Future);
        manager.placeOnTopOfDrawPile(top);

        Card drawn = manager.drawCard();

        assertSame(top, drawn);
        assertTrue(a.getHand().contains(top));
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertFalse(manager.isBombSquadArmed());
    }

    @Test
    void drawCard_chargeDoesNotProtectNextPlayer() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();
        Player b = manager.getPlayers().get(1);
        b.removeCardOfType(CardType.Defuse);
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));

        manager.drawCard();

        assertFalse(b.isAlive());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.Exploding_Kitten));
        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void playSkip_armedBombSquad_chargeExpires() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        a.addCard(new Card(CardType.Skip));
        manager.playBombSquadCat();

        manager.playSkip();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertFalse(manager.isBombSquadArmed());
    }

    @Test
    void playAttack_armedBombSquad_chargeExpires() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        a.addCard(new Card(CardType.Attack));
        manager.playBombSquadCat();

        manager.playAttack();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
        assertFalse(manager.isBombSquadArmed());
    }

    @Test
    void playGambleCat_luckyWhileArmed_chargeExpires() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        a.addCard(new Card(CardType.Gamble_Cat));
        manager.playBombSquadCat();

        boolean turnEnded = manager.playGambleCat();

        assertTrue(turnEnded);
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertFalse(manager.isBombSquadArmed());
    }

    @Test
    void playShuffle_armedBombSquad_chargeStaysArmed() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        a.addCard(new Card(CardType.Shuffle));
        manager.playBombSquadCat();

        manager.playShuffle();

        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
        assertTrue(manager.isBombSquadArmed());
    }

    @Test
    void playSeeTheFuture_armedBombSquad_chargeStaysArmed() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        a.addCard(new Card(CardType.See_The_Future));
        manager.playBombSquadCat();
        final List<Card> pileBefore = manager.getDrawPile();

        List<Card> seen = manager.playSeeTheFuture();

        assertEquals(3, seen.size());
        assertEquals(pileBefore, manager.getDrawPile());
        assertTrue(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_afterChargeExpires_canArmAgain() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        a.addCard(new Card(CardType.Bomb_Squad_Cat));
        a.addCard(new Card(CardType.Skip));
        manager.playBombSquadCat();
        manager.playSkip();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.drawCard();

        manager.playBombSquadCat();

        assertEquals(2, countType(manager.getDiscardPile(), CardType.Bomb_Squad_Cat));
        assertTrue(manager.isBombSquadArmed());
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void playBombSquadCat_underAttack_firstKittenProtected() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();
        Player b = manager.getCurrentPlayer();
        b.removeCardOfType(CardType.Defuse);
        b.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));

        manager.drawCard();
        assertEquals(1, countType(b.getHand(), CardType.Exploding_Kitten));
        assertSame(b, manager.getCurrentPlayer());

        manager.playDefuse(0);
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playBombSquadCat_underAttack_onlyFirstDrawProtected() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Attack));
        manager.playAttack();
        Player b = manager.getCurrentPlayer();
        b.removeCardOfType(CardType.Defuse);
        b.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));

        manager.drawCard();
        assertSame(b, manager.getCurrentPlayer());
        assertFalse(manager.isBombSquadArmed());

        manager.drawCard();
        assertFalse(b.isAlive());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playBombSquadCat_armedBeforeUnluckyGambleCat_firstKittenProtected() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.removeCardOfType(CardType.Defuse);
        b.addCard(new Card(CardType.Bomb_Squad_Cat));
        b.addCard(new Card(CardType.Gamble_Cat));
        manager.playBombSquadCat();
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.See_The_Future));
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));

        manager.drawCard();
        manager.playDefuse(manager.getDrawPile().size());
        assertSame(b, manager.getCurrentPlayer());

        manager.drawCard();
        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void playBombSquadCat_afterUnluckyGambleCatBeforeDrawing_firstKittenProtected() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.removeCardOfType(CardType.Defuse);
        b.addCard(new Card(CardType.Gamble_Cat));
        b.addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playGambleCat();

        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.Exploding_Kitten));
        Card drawn = manager.drawCard();

        assertEquals(CardType.Exploding_Kitten, drawn.getTypeofCard());
        assertTrue(b.getHand().contains(drawn));
        assertTrue(b.isAlive());
        assertSame(b, manager.getCurrentPlayer());
        assertFalse(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_fourPlayers_turnDoesNotChange() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Bomb_Squad_Cat));

        manager.playBombSquadCat();

        assertEquals("D", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertTrue(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_newGame_chargeDoesNotCarryOver() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.Bomb_Squad_Cat));
        manager.playBombSquadCat();

        manager.startNewGame(List.of("A", "B"));

        assertFalse(manager.isBombSquadArmed());
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void isBombSquadArmed_beforeStartNewGame_isFalse() {
        GameManager manager = new GameManager();

        assertFalse(manager.isBombSquadArmed());
    }

    @Test
    void isBombSquadArmed_afterStartNoPlay_isFalse() {
        GameManager manager = new GameManager();
        manager.startNewGame(List.of("A", "B"));

        assertFalse(manager.isBombSquadArmed());
    }
}