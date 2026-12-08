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
                CardType.SPECIAL_CAT_1,
                CardType.SPECIAL_CAT_2,
                CardType.SPECIAL_CAT_3,
                CardType.SPECIAL_CAT_4);
        for (int i = 0; i < count; i++) {
            player.addCard(new Card(cats.get(i)));
        }
    }

    private static int countSpecialCats(List<Card> cards) {
        return countType(cards, CardType.SPECIAL_CAT_1)
                + countType(cards, CardType.SPECIAL_CAT_2)
                + countType(cards, CardType.SPECIAL_CAT_3)
                + countType(cards, CardType.SPECIAL_CAT_4);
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
            assertEquals(1, countType(hand, CardType.DEFUSE));
            assertEquals(0, countType(hand, CardType.EXPLODING_KITTEN));
            int generics = countType(hand, CardType.SEE_THE_FUTURE)
                    + countType(hand, CardType.ATTACK)
                    + countType(hand, CardType.SKIP)
                    + countType(hand, CardType.REVERSE)
                    + countType(hand, CardType.SHUFFLE)
                    + countType(hand, CardType.GAMBLE_CAT)
                    + countType(hand, CardType.NOPE)
                    + countType(hand, CardType.KITTY_LITTER)
                    + countType(hand, CardType.BOMB_SQUAD_CAT)
                    + countType(hand, CardType.TACOCAT)
                    + countType(hand, CardType.CATTERMELON)
                    + countType(hand, CardType.BEARD_CAT)
                    + countType(hand, CardType.HAIRY_POTATO_CAT);
            assertEquals(5, generics);
        }
    }

    private static void assertDrawPile(GameManager manager, int explodingKittens, int defuses) {
        List<Card> pile = manager.getDrawPile();
        assertEquals(explodingKittens, countType(pile, CardType.EXPLODING_KITTEN));
        assertEquals(defuses, countType(pile, CardType.DEFUSE));
    }

    private static void assertRoughCardSupply(GameManager manager, int explodingKittens) {
        List<Card> all = new ArrayList<>();
        for (Player player : manager.getPlayers()) {
            all.addAll(player.getHand());
        }
        all.addAll(manager.getDrawPile());
        assertEquals(10, countType(all, CardType.SEE_THE_FUTURE));
        assertEquals(5, countType(all, CardType.ATTACK));
        assertEquals(4, countType(all, CardType.SKIP));
        assertEquals(4, countType(all, CardType.REVERSE));
        assertEquals(5, countType(all, CardType.SHUFFLE));
        assertEquals(4, countType(all, CardType.GAMBLE_CAT));
        assertEquals(4, countType(all, CardType.NOPE));
        assertEquals(4, countType(all, CardType.KITTY_LITTER));
        assertEquals(2, countType(all, CardType.BOMB_SQUAD_CAT));
        assertEquals(4, countType(all, CardType.TACOCAT));
        assertEquals(4, countType(all, CardType.CATTERMELON));
        assertEquals(4, countType(all, CardType.BEARD_CAT));
        assertEquals(4, countType(all, CardType.HAIRY_POTATO_CAT));
        assertEquals(6, countType(all, CardType.DEFUSE));
        assertEquals(explodingKittens, countType(all, CardType.EXPLODING_KITTEN));
    }

    /**
     * In a 3-player game started at seat 0, plays until "B" explodes and it is "A"'s turn again.
     */
    private static void eliminateSecondPlayerThroughPlay(GameManager manager) {
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();                                     // A's turn ends; B's turn
        manager.getCurrentPlayer().removeCardOfType(CardType.DEFUSE);
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();                                     // B explodes; C's turn
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();                                     // C's turn ends; A's turn
    }

    private static int countType(List<Card> cards, CardType type) {
        int count = 0;
        for (Card card : cards) {
            if (card.getType() == type) {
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
        assertEquals(1, countType(pile, CardType.EXPLODING_KITTEN));
        assertEquals(4, countType(pile, CardType.DEFUSE));
    }

    @Test
    void getDrawPile_fourPlayers_hasThreeKittensAndTwoDefuse() {
        GameManager manager = new GameManager();

        manager.startNewGame(List.of("A", "B", "C", "D"));

        List<Card> pile = manager.getDrawPile();
        assertEquals(3, countType(pile, CardType.EXPLODING_KITTEN));
        assertEquals(2, countType(pile, CardType.DEFUSE));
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
    void getDirection_beforeStart_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::getDirection);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void getDirection_afterStart_isClockwise() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));

        assertEquals(1, manager.getDirection());
    }

    @Test
    void playAttack_twoPlayers_attackDiscardedAndNextPlayerOwesTwo() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card attack = new Card(CardType.ATTACK);
        manager.getCurrentPlayer().addCard(attack);

        manager.playAttack();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.ATTACK));
        List<Card> discard = manager.getDiscardPile();
        assertSame(attack, discard.get(discard.size() - 1));
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void getDiscardPile_returnedListIsDefensiveCopy() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();

        manager.getDiscardPile().clear();

        assertEquals(1, manager.getDiscardPile().size());
    }

    @Test
    void startNewGame_afterAttack_discardEmptyAndOneTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();

        manager.startNewGame(List.of("A", "B"));

        assertTrue(manager.getDiscardPile().isEmpty());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playAttack_fourPlayersFromFirstSeat_nextPlayerIsB() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));

        manager.playAttack();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void playAttack_fourPlayersFromLastSeat_wrapsToA() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));

        manager.playAttack();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void playAttack_twoAttacksInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));

        manager.playAttack();

        Player a = manager.getPlayers().get(0);
        assertEquals(1, countType(a.getHand(), CardType.ATTACK));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.ATTACK));
    }

    @Test
    void playAttack_stackedAttackThreePlayers_passesToThirdPlayerOwingFour() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();                                   // B, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));

        manager.playAttack();

        assertEquals("C", manager.getCurrentPlayer().getName());
        assertEquals(4, manager.getTurnsRemaining());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.ATTACK));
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
        Card shuffle = new Card(CardType.SHUFFLE);
        manager.getCurrentPlayer().addCard(shuffle);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playShuffle();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.SHUFFLE));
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
        manager.getCurrentPlayer().addCard(new Card(CardType.SHUFFLE));

        manager.playShuffle();

        assertEquals("D", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playShuffle_twoShufflesInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        manager.getCurrentPlayer().addCard(new Card(CardType.SHUFFLE));
        manager.getCurrentPlayer().addCard(new Card(CardType.SHUFFLE));

        manager.playShuffle();

        Player a = manager.getPlayers().get(0);
        assertEquals(1, countType(a.getHand(), CardType.SHUFFLE));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.SHUFFLE));
    }

    @Test
    void playShuffle_whileUnderAttack_turnsRemainingUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();                                   // B, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.SHUFFLE));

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
        while (countType(a.getHand(), CardType.SEE_THE_FUTURE) > 0) {
            a.removeCardOfType(CardType.SEE_THE_FUTURE);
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
        while (countType(a.getHand(), CardType.SEE_THE_FUTURE) > 0) {
            a.removeCardOfType(CardType.SEE_THE_FUTURE);
        }
        a.addCard(new Card(CardType.SEE_THE_FUTURE));
        a.addCard(new Card(CardType.SEE_THE_FUTURE));
        a.addCard(new Card(CardType.SEE_THE_FUTURE));
        a.addCard(new Card(CardType.SEE_THE_FUTURE));
        a.addCard(new Card(CardType.SEE_THE_FUTURE));
        final List<Card> pileBefore = manager.getDrawPile();

        List<Card> seen = manager.playSeeTheFuture();

        assertEquals(3, seen.size());
        for (int i = 0; i < 3; i++) {
            assertSame(pileBefore.get(i), seen.get(i));
        }
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.SEE_THE_FUTURE));
        assertEquals(4, countType(a.getHand(), CardType.SEE_THE_FUTURE));
    }

    @Test
    void playSeeTheFuture_fourPlayersFromLastSeat_turnDoesNotChange() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.SEE_THE_FUTURE));
        final List<Card> pileBefore = manager.getDrawPile();

        List<Card> seen = manager.playSeeTheFuture();

        assertEquals(47, pileBefore.size());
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
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();                                   // B, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.SEE_THE_FUTURE));

        manager.playSeeTheFuture();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void playSeeTheFuture_returnedListIsDefensiveCopy() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.SEE_THE_FUTURE));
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
        Card top = new Card(CardType.SEE_THE_FUTURE);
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
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));

        manager.drawCard();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }


    @Test
    void drawCard_fourPlayersFromLastSeat_wrapsToA() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));

        manager.drawCard();

        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void drawCard_explodingKittenWithDefuse_kittenInHandAndTurnWaits() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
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
        a.removeCardOfType(CardType.DEFUSE);
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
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
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));

        manager.drawCard();

        assertEquals("C", manager.getCurrentPlayer().getName());
    }

    @Test
    void drawCard_explodeSkipsAlreadyEliminatedPlayer() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.DEFUSE);
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));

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
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));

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
        manager.getCurrentPlayer().removeCardOfType(CardType.DEFUSE);
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));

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
        manager.getCurrentPlayer().removeCardOfType(CardType.DEFUSE);
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));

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
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        manager.placeOnTopOfDrawPile(kitten);
        Player a = manager.getCurrentPlayer();
        manager.drawCard();

        manager.playDefuse(0);

        assertFalse(a.getHand().contains(kitten));
        assertEquals(0, countType(a.getHand(), CardType.DEFUSE));
        List<Card> discard = manager.getDiscardPile();
        assertEquals(CardType.DEFUSE, discard.get(discard.size() - 1).getType());
        assertSame(kitten, manager.getDrawPile().get(0));
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void playDefuse_afterDrawingKitten_reinsertsAtBottomAndEndsTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        manager.placeOnTopOfDrawPile(kitten);
        manager.drawCard();
        int bottomIndex = manager.getDrawPile().size();

        manager.playDefuse(bottomIndex);

        List<Card> pile = manager.getDrawPile();
        assertSame(kitten, pile.get(pile.size() - 1));
        List<Card> discard = manager.getDiscardPile();
        assertEquals(CardType.DEFUSE, discard.get(discard.size() - 1).getType());
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void playDefuse_whileUnderAttack_samePlayerOwesOneMoreTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();

        manager.playDefuse(0);

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playDefuse_fourPlayersFromLastSeat_wrapsToA() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();

        manager.playDefuse(0);

        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void playDefuse_twoDefusesInHand_removesExactlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.DEFUSE));
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();

        manager.playDefuse(0);

        assertEquals(1, countType(a.getHand(), CardType.DEFUSE));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.DEFUSE));
    }

    @Test
    void playDefuse_invalidReinsertIndex_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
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
        assertEquals(1, countType(a.getHand(), CardType.DEFUSE));
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playDefuse_reinsertIndexPastBottom_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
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
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        manager.placeOnTopOfDrawPile(kitten);
        Player a = manager.getCurrentPlayer();
        manager.drawCard();
        a.removeCardOfType(CardType.DEFUSE);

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
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));
        final List<Card> pileBefore = manager.getDrawPile();

        boolean turnEnded = manager.playGambleCat();

        assertTrue(turnEnded);
        List<Card> discard = manager.getDiscardPile();
        assertEquals(CardType.GAMBLE_CAT, discard.get(discard.size() - 1).getType());
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playGambleCat_fourPlayersLucky_nextPlayerIsB() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));

        assertTrue(manager.playGambleCat());
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void playGambleCat_fourPlayersUnlucky_turnContinues() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));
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
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));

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
        b.addCard(new Card(CardType.GAMBLE_CAT));
        b.addCard(new Card(CardType.ATTACK));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playAttack);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(1, countType(b.getHand(), CardType.ATTACK));
    }

    @Test
    void playGambleCat_unluckyKittenDefused_countsAsOneDraw() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));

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
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();                                   // B, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));

        assertTrue(manager.playGambleCat());
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playGambleCat_unluckyWhileUnderAttack_twoDrawsThenOneTurnLeft() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();                                   // A, owes 2
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));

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
        b.addCard(new Card(CardType.GAMBLE_CAT));
        b.addCard(new Card(CardType.ATTACK));
        manager.playGambleCat();

        manager.playAttack();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playGambleCat_twoGambleCatsInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.GAMBLE_CAT));
        a.addCard(new Card(CardType.GAMBLE_CAT));

        manager.playGambleCat();

        assertEquals(1, countType(a.getHand(), CardType.GAMBLE_CAT));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.GAMBLE_CAT));
    }

    @Test
    void playGambleCat_unlucky_asksRandomForOneCoinFlip() {
        Random random = EasyMock.createNiceMock(Random.class);
        EasyMock.replay(random);
        GameManager manager = new GameManager(random);
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));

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
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));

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
        manager.getCurrentPlayer().addCard(new Card(CardType.GAMBLE_CAT));
        manager.playGambleCat();
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        manager.placeOnTopOfDrawPile(kitten);
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));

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
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        final int sizeBefore = manager.getDrawPileSize();

        manager.drawCard();

        assertEquals(sizeBefore - 1, manager.getDrawPileSize());
    }

    @Test
    void startNewGame_twoPlayers_drawPileHasOneOfEachSpecialCat() {
        GameManager manager = new GameManager();

        manager.startNewGame(List.of("A", "B"));

        List<Card> pile = manager.getDrawPile();
        assertEquals(1, countType(pile, CardType.SPECIAL_CAT_1));
        assertEquals(1, countType(pile, CardType.SPECIAL_CAT_2));
        assertEquals(1, countType(pile, CardType.SPECIAL_CAT_3));
        assertEquals(1, countType(pile, CardType.SPECIAL_CAT_4));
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
        assertEquals(1, countType(b.getHand(), CardType.ATTACK));
    }

    @Test
    void startNewGame_randomFirst_deckShuffledAfterAddingKittensAndSpecialCats() {
        GameManager manager = new GameManager(alwaysFirst());

        manager.startNewGame(List.of("A", "B"));

        List<Card> pile = manager.getDrawPile();
        assertEquals(CardType.ATTACK, pile.get(pile.size() - 1).getType());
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
        b.addCard(new Card(CardType.GAMBLE_CAT));
        giveSpecialCats(b, 4);
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSpecialCatSet);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertEquals(4, countSpecialCats(b.getHand()));
        assertTrue(manager.getPlayers().get(0).isAlive());
    }

    @Test
    void playSpecialCatSet_kittenPending_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        giveSpecialCats(a, 4);
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();
        final List<Card> handBefore = a.getHand();
        final List<Card> discardBefore = manager.getDiscardPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSpecialCatSet);
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(handBefore, a.getHand());
        assertEquals(discardBefore, manager.getDiscardPile());
        assertTrue(manager.getPlayers().get(1).isAlive());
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
        while (b.hasCard(CardType.NOPE)) {
            b.removeCardOfType(CardType.NOPE);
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
        b.addCard(new Card(CardType.NOPE));
        int nopesBefore = countType(b.getHand(), CardType.NOPE);

        manager.playNope(b);

        List<Card> discard = manager.getDiscardPile();
        assertEquals(CardType.NOPE, discard.get(discard.size() - 1).getType());
        assertEquals(nopesBefore - 1, countType(b.getHand(), CardType.NOPE));
        assertTrue(manager.isNoped());
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playNope_holdsTwoNopes_onlyOneDiscarded() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getPlayers().get(1);
        b.addCard(new Card(CardType.NOPE));
        b.addCard(new Card(CardType.NOPE));
        int nopesBefore = countType(b.getHand(), CardType.NOPE);

        manager.playNope(b);

        assertEquals(1, countType(manager.getDiscardPile(), CardType.NOPE));
        assertEquals(nopesBefore - 1, countType(b.getHand(), CardType.NOPE));
    }

    @Test
    void playNope_nopeOnNope_notNoped() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.NOPE));
        b.addCard(new Card(CardType.NOPE));

        manager.playNope(b);
        manager.playNope(a);

        assertFalse(manager.isNoped());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.NOPE));
    }

    @Test
    void playNope_eliminatedPlayer_throwsAndNopeKept() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        Player b = manager.getPlayers().get(1);
        b.addCard(new Card(CardType.NOPE));
        int nopesBefore = countType(b.getHand(), CardType.NOPE);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playNope(b));
        assertEquals("gameManager.nope.eliminated", ex.getMessage());
        assertEquals(nopesBefore, countType(b.getHand(), CardType.NOPE));
        assertFalse(manager.isNoped());
    }

    @Test
    void playNope_unluckyMidDraw_throwsAndNopeKept() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        final Player a = manager.getPlayers().get(0);
        b.addCard(new Card(CardType.GAMBLE_CAT));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();
        a.addCard(new Card(CardType.NOPE));
        int nopesBefore = countType(a.getHand(), CardType.NOPE);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playNope(a));
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertEquals(nopesBefore, countType(a.getHand(), CardType.NOPE));
    }

    @Test
    void playNope_kittenPending_throwsAndNopeKept() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getPlayers().get(1);
        b.addCard(new Card(CardType.NOPE));
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();
        final List<Card> handB = b.getHand();
        final List<Card> discardBefore = manager.getDiscardPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playNope(b));
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(handB, b.getHand());
        assertEquals(discardBefore, manager.getDiscardPile());
        assertFalse(manager.isNoped());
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
        b.addCard(new Card(CardType.NOPE));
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
        a.addCard(new Card(CardType.ATTACK));
        final int attacksBefore = countType(a.getHand(), CardType.ATTACK);
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);

        manager.playAttack();

        assertEquals(attacksBefore - 1, countType(a.getHand(), CardType.ATTACK));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.ATTACK));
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
        a.addCard(new Card(CardType.ATTACK));
        a.addCard(new Card(CardType.NOPE));
        b.addCard(new Card(CardType.NOPE));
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
        a.addCard(new Card(CardType.SHUFFLE));
        b.addCard(new Card(CardType.NOPE));
        final List<Card> pileBefore = manager.getDrawPile();
        manager.playNope(b);

        manager.playShuffle();

        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.SHUFFLE));
        assertFalse(manager.isNoped());
    }

    @Test
    void playSeeTheFuture_noped_returnsEmptyList() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.SEE_THE_FUTURE));
        b.addCard(new Card(CardType.NOPE));
        final List<Card> pileBefore = manager.getDrawPile();
        manager.playNope(b);

        List<Card> seen = manager.playSeeTheFuture();

        assertTrue(seen.isEmpty());
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.SEE_THE_FUTURE));
        assertFalse(manager.isNoped());
    }

    @Test
    void playSeeTheFuture_noped_returnedListCanBeChanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.SEE_THE_FUTURE));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);

        List<Card> seen = manager.playSeeTheFuture();
        seen.add(new Card(CardType.DEFUSE));

        assertEquals(1, seen.size());
    }

    @Test
    void playGambleCat_noped_noLuckyOrUnluckyEffect() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.GAMBLE_CAT));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);

        boolean turnEnded = manager.playGambleCat();

        assertFalse(turnEnded);
        assertSame(a, manager.getCurrentPlayer());
        assertFalse(manager.isNoped());
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();
        assertSame(b, manager.getCurrentPlayer());
    }

    @Test
    void playCatPair_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatPair(CardType.TACOCAT, new Player("A")));
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playCatTriple_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatTriple(
                        CardType.TACOCAT, new Player("A"), CardType.DEFUSE));
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playCatPair_notCat_throwsAndHandsUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.ATTACK));
        a.addCard(new Card(CardType.ATTACK));
        final List<Card> handA = a.getHand();
        final List<Card> handB = b.getHand();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatPair(CardType.ATTACK, b));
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
        a.addCard(new Card(CardType.SPECIAL_CAT_1));
        a.addCard(new Card(CardType.SPECIAL_CAT_1));
        final List<Card> handA = a.getHand();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatPair(CardType.SPECIAL_CAT_1, b));
        assertEquals("gameManager.cat.notACat", ex.getMessage());
        assertEquals(handA, a.getHand());
    }

    @Test
    void playCatTriple_notCat_throwsAndHandsUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.ATTACK));
        a.addCard(new Card(CardType.ATTACK));
        a.addCard(new Card(CardType.ATTACK));
        final List<Card> handA = a.getHand();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatTriple(CardType.ATTACK, b, CardType.DEFUSE));
        assertEquals("gameManager.cat.notACat", ex.getMessage());
        assertEquals(handA, a.getHand());
    }

    @Test
    void playCatPair_onlyOneCat_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        final List<Card> handA = a.getHand();
        final List<Card> handB = b.getHand();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatPair(CardType.TACOCAT, b));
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
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        final List<Card> handA = a.getHand();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatTriple(CardType.TACOCAT, b, CardType.DEFUSE));
        assertEquals("gameManager.catTriple.needThree", ex.getMessage());
        assertEquals(handA, a.getHand());
        assertTrue(manager.getDiscardPile().isEmpty());
    }

    @Test
    void playCatPair_targetIsSelf_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        final List<Card> handA = a.getHand();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatPair(CardType.TACOCAT, a));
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
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        final List<Card> handA = a.getHand();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatPair(CardType.TACOCAT, b));
        assertEquals("gameManager.cat.targetEliminated", ex.getMessage());
        assertEquals(handA, a.getHand());
    }

    @Test
    void playCatPair_unluckyMidDraw_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        final Player a = manager.getPlayers().get(0);
        b.addCard(new Card(CardType.GAMBLE_CAT));
        b.addCard(new Card(CardType.TACOCAT));
        b.addCard(new Card(CardType.TACOCAT));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();
        final List<Card> handB = b.getHand();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatPair(CardType.TACOCAT, a));
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertEquals(handB, b.getHand());
    }

    @Test
    void playCatPair_kittenPending_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();
        final List<Card> handA = a.getHand();
        final List<Card> handB = b.getHand();
        final List<Card> discardBefore = manager.getDiscardPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatPair(CardType.TACOCAT, b));
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(handA, a.getHand());
        assertEquals(handB, b.getHand());
        assertEquals(discardBefore, manager.getDiscardPile());
    }

    @Test
    void playCatTriple_targetIsSelf_throwsAndHandUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playCatTriple(CardType.TACOCAT, a, CardType.DEFUSE));
        assertEquals("gameManager.cat.targetSelf", ex.getMessage());
    }

    @Test
    void playCatPair_randomFirst_stealsTargetsFirstCard() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        removeAllOfType(b, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        final CardType firstType = b.getHand().get(0).getType();
        final int aHadBefore = countType(a.getHand(), firstType);
        final int bSizeBefore = b.getHand().size();

        Optional<Card> stolen = manager.playCatPair(CardType.TACOCAT, b);

        assertTrue(stolen.isPresent());
        assertEquals(firstType, stolen.get().getType());
        assertEquals(aHadBefore + 1, countType(a.getHand(), firstType));
        assertEquals(bSizeBefore - 1, b.getHand().size());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.TACOCAT));
        assertEquals(0, countType(a.getHand(), CardType.TACOCAT));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playCatPair_randomLast_stealsTargetsLastCard() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        Player a = manager.getPlayers().get(0);
        removeAllOfType(a, CardType.TACOCAT);
        removeAllOfType(b, CardType.TACOCAT);
        b.addCard(new Card(CardType.TACOCAT));
        b.addCard(new Card(CardType.TACOCAT));
        List<Card> handA = a.getHand();
        final CardType lastType = handA.get(handA.size() - 1).getType();

        Optional<Card> stolen = manager.playCatPair(CardType.TACOCAT, a);

        assertEquals(lastType, stolen.get().getType());
    }

    @Test
    void playCatPair_threeCats_discardsOnlyTwo() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        removeAllOfType(b, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));

        manager.playCatPair(CardType.TACOCAT, b);

        assertEquals(2, countType(manager.getDiscardPile(), CardType.TACOCAT));
        assertEquals(1, countType(a.getHand(), CardType.TACOCAT));
    }

    @Test
    void playCatPair_targetHandEmpty_catsDiscardedNothingStolen() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        while (!b.getHand().isEmpty()) {
            b.removeCardOfType(b.getHand().get(0).getType());
        }
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        final int aSizeBefore = a.getHand().size();

        Optional<Card> stolen = manager.playCatPair(CardType.TACOCAT, b);

        assertTrue(stolen.isEmpty());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.TACOCAT));
        assertEquals(aSizeBefore - 2, a.getHand().size());
    }

    @Test
    void playCatTriple_targetHasWanted_takesIt() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        final int aDefusesBefore = countType(a.getHand(), CardType.DEFUSE);
        final int bDefusesBefore = countType(b.getHand(), CardType.DEFUSE);

        Optional<Card> taken = manager.playCatTriple(CardType.TACOCAT, b, CardType.DEFUSE);

        assertEquals(CardType.DEFUSE, taken.get().getType());
        assertEquals(aDefusesBefore + 1, countType(a.getHand(), CardType.DEFUSE));
        assertEquals(bDefusesBefore - 1, countType(b.getHand(), CardType.DEFUSE));
        assertEquals(3, countType(manager.getDiscardPile(), CardType.TACOCAT));
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void playCatTriple_kittenPending_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();
        final List<Card> handA = a.getHand();
        final List<Card> handB = b.getHand();
        final List<Card> discardBefore = manager.getDiscardPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> manager.playCatTriple(CardType.TACOCAT, b, CardType.DEFUSE));
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(handA, a.getHand());
        assertEquals(handB, b.getHand());
        assertEquals(discardBefore, manager.getDiscardPile());
    }

    @Test
    void playCatTriple_targetHasTwoWanted_takesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        removeAllOfType(b, CardType.DEFUSE);
        b.addCard(new Card(CardType.DEFUSE));
        b.addCard(new Card(CardType.DEFUSE));

        manager.playCatTriple(CardType.TACOCAT, b, CardType.DEFUSE);

        assertEquals(1, countType(b.getHand(), CardType.DEFUSE));
    }

    @Test
    void playCatTriple_targetLacksWanted_catsDiscardedNothingTaken() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        removeAllOfType(b, CardType.ATTACK);
        final List<Card> handB = b.getHand();

        Optional<Card> taken = manager.playCatTriple(CardType.TACOCAT, b, CardType.ATTACK);

        assertTrue(taken.isEmpty());
        assertEquals(3, countType(manager.getDiscardPile(), CardType.TACOCAT));
        assertEquals(handB, b.getHand());
    }

    @Test
    void playCatTriple_fourCats_discardsOnlyThree() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        for (int i = 0; i < 4; i++) {
            a.addCard(new Card(CardType.TACOCAT));
        }

        manager.playCatTriple(CardType.TACOCAT, b, CardType.DEFUSE);

        assertEquals(3, countType(manager.getDiscardPile(), CardType.TACOCAT));
        assertEquals(1, countType(a.getHand(), CardType.TACOCAT));
    }

    @Test
    void playCatPair_noped_catsDiscardedNothingStolen() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);
        final List<Card> handB = b.getHand();

        Optional<Card> stolen = manager.playCatPair(CardType.TACOCAT, b);

        assertTrue(stolen.isEmpty());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.TACOCAT));
        assertEquals(handB, b.getHand());
        assertFalse(manager.isNoped());
    }

    @Test
    void playCatPair_nopeOnNope_stealHappens() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.NOPE));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);
        manager.playNope(a);
        final int bSizeBefore = b.getHand().size();

        manager.playCatPair(CardType.TACOCAT, b);

        assertEquals(bSizeBefore - 1, b.getHand().size());
        assertFalse(manager.isNoped());
    }

    @Test
    void playCatTriple_noped_catsDiscardedNothingTaken() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        final Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);
        final int bDefusesBefore = countType(b.getHand(), CardType.DEFUSE);

        Optional<Card> taken = manager.playCatTriple(CardType.TACOCAT, b, CardType.DEFUSE);

        assertTrue(taken.isEmpty());
        assertEquals(3, countType(manager.getDiscardPile(), CardType.TACOCAT));
        assertEquals(bDefusesBefore, countType(b.getHand(), CardType.DEFUSE));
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
        Card skip = new Card(CardType.SKIP);
        manager.getCurrentPlayer().addCard(skip);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playSkip();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.SKIP));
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
        manager.getCurrentPlayer().addCard(new Card(CardType.SKIP));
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
        manager.getCurrentPlayer().addCard(new Card(CardType.SKIP));

        manager.playSkip();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playSkip_twoSkipsInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.SKIP));
        a.addCard(new Card(CardType.SKIP));

        manager.playSkip();

        assertEquals(1, countType(a.getHand(), CardType.SKIP));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.SKIP));
    }

    @Test
    void playSkip_whileUnderAttack_cancelsOneOwedTurn() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();
        manager.getCurrentPlayer().addCard(new Card(CardType.SKIP));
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
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.SKIP));
        b.addCard(new Card(CardType.SKIP));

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
        manager.getCurrentPlayer().addCard(new Card(CardType.SKIP));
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
        b.addCard(new Card(CardType.GAMBLE_CAT));
        b.addCard(new Card(CardType.SKIP));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playSkip);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(1, countType(b.getHand(), CardType.SKIP));
    }

    @Test
    void playSkip_afterUnluckyBeforeDrawing_cancelsExtraDrawAndEndsTurn() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.GAMBLE_CAT));
        Card skip = new Card(CardType.SKIP);
        b.addCard(skip);
        manager.playGambleCat();
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playSkip();

        List<Card> discard = manager.getDiscardPile();
        assertSame(skip, discard.get(discard.size() - 1));
        assertEquals(0, countType(b.getHand(), CardType.SKIP));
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
        a.addCard(new Card(CardType.SKIP));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);

        manager.playSkip();

        assertEquals(0, countType(a.getHand(), CardType.SKIP));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.SKIP));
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
        a.addCard(new Card(CardType.SKIP));
        a.addCard(new Card(CardType.NOPE));
        b.addCard(new Card(CardType.NOPE));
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
        Card kittyLitter = new Card(CardType.KITTY_LITTER);
        manager.getCurrentPlayer().addCard(kittyLitter);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playKittyLitter();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.KITTY_LITTER));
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
        manager.getCurrentPlayer().addCard(new Card(CardType.KITTY_LITTER));

        manager.playKittyLitter();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playKittyLitter_whileUnderAttack_turnsRemainingUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();
        manager.getCurrentPlayer().addCard(new Card(CardType.KITTY_LITTER));

        manager.playKittyLitter();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void playKittyLitter_twoInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.KITTY_LITTER));
        a.addCard(new Card(CardType.KITTY_LITTER));

        manager.playKittyLitter();

        assertEquals(1, countType(a.getHand(), CardType.KITTY_LITTER));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.KITTY_LITTER));
    }


    @Test
    void playKittyLitter_unluckyMidDraw_throwsMustFinishDrawing() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.GAMBLE_CAT));
        b.addCard(new Card(CardType.KITTY_LITTER));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();
        final List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playKittyLitter);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertEquals(1, countType(b.getHand(), CardType.KITTY_LITTER));
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playKittyLitter_noped_discardedAndDrawPileUnchanged() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.KITTY_LITTER));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playKittyLitter();

        assertEquals(1, countType(manager.getDiscardPile(), CardType.KITTY_LITTER));
        assertEquals(pileBefore, manager.getDrawPile());
        assertFalse(manager.isNoped());
    }

    @Test
    void playKittyLitter_nopeOnNope_topCardMovedToBottom() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.KITTY_LITTER));
        a.addCard(new Card(CardType.NOPE));
        b.addCard(new Card(CardType.NOPE));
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
        Card bombSquadCat = new Card(CardType.BOMB_SQUAD_CAT);
        manager.getCurrentPlayer().addCard(bombSquadCat);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playBombSquadCat();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.BOMB_SQUAD_CAT));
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
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));

        manager.playBombSquadCat();

        assertEquals(1, countType(a.getHand(), CardType.BOMB_SQUAD_CAT));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.BOMB_SQUAD_CAT));
        assertTrue(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_alreadyArmed_secondPlayRejected() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.bombSquad.alreadyArmed", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.BOMB_SQUAD_CAT));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.BOMB_SQUAD_CAT));
        assertTrue(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_kittenPending_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        final List<Card> discardBefore = manager.getDiscardPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.BOMB_SQUAD_CAT));
        assertEquals(1, countType(a.getHand(), CardType.EXPLODING_KITTEN));
        assertEquals(discardBefore, manager.getDiscardPile());
    }

    @Test
    void playBombSquadCat_unluckyMidDraw_throwsMustFinishDrawing() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.GAMBLE_CAT));
        b.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(1, countType(b.getHand(), CardType.BOMB_SQUAD_CAT));
    }

    @Test
    void playBombSquadCat_noped_chargeStillArmed() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);

        manager.playBombSquadCat();

        assertEquals(1, countType(manager.getDiscardPile(), CardType.BOMB_SQUAD_CAT));
        assertTrue(manager.isBombSquadArmed());
        assertFalse(manager.isNoped());
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void drawCard_armedBombSquad_kittenWaitsWithoutDefuse() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.DEFUSE);
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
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
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        manager.placeOnTopOfDrawPile(kitten);
        manager.drawCard();

        manager.playDefuse(0);

        List<Card> pile = manager.getDrawPile();
        assertSame(kitten, pile.get(0));
        assertEquals(1, countType(a.getHand(), CardType.DEFUSE));
        assertEquals(0, countType(manager.getDiscardPile(), CardType.DEFUSE));
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void playDefuse_bombSquadTriggered_reinsertTop_noDefuseDiscarded() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.DEFUSE);
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        manager.placeOnTopOfDrawPile(kitten);
        manager.drawCard();

        manager.playDefuse(0);

        List<Card> pile = manager.getDrawPile();
        assertSame(kitten, pile.get(0));
        assertEquals(0, countType(a.getHand(), CardType.EXPLODING_KITTEN));
        assertEquals(0, countType(manager.getDiscardPile(), CardType.DEFUSE));
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playDefuse_bombSquadTriggered_reinsertBottom() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.DEFUSE);
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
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
        a.removeCardOfType(CardType.DEFUSE);
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> manager.playDefuse(-1));
        assertEquals("gameManager.defuse.invalidIndex", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.EXPLODING_KITTEN));
        assertTrue(a.isAlive());
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void playBombSquadCat_bombSquadKittenPending_secondPlayRejected() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.DEFUSE);
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playBombSquadCat);
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.BOMB_SQUAD_CAT));
        assertEquals(1, countType(a.getHand(), CardType.EXPLODING_KITTEN));
    }

    @Test
    void playShuffle_bombSquadKittenPending_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.DEFUSE);
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();
        a.addCard(new Card(CardType.SHUFFLE));
        final List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playShuffle);
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(1, countType(a.getHand(), CardType.SHUFFLE));
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(a.getHand(), CardType.EXPLODING_KITTEN));
    }

    @Test
    void drawCard_bombSquadKittenPending_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.DEFUSE);
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();
        final List<Card> pileBefore = manager.getDrawPile();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::drawCard);
        assertEquals("gameManager.kittenPending", ex.getMessage());
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(a.getHand(), CardType.EXPLODING_KITTEN));
    }

    @Test
    void drawCard_armedBombSquad_normalCard_chargeExpiresAndTurnPasses() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        Card top = new Card(CardType.SEE_THE_FUTURE);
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
        manager.getCurrentPlayer().addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();
        Player b = manager.getPlayers().get(1);
        b.removeCardOfType(CardType.DEFUSE);
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));

        manager.drawCard();

        assertFalse(b.isAlive());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.EXPLODING_KITTEN));
        assertEquals("A", manager.getCurrentPlayer().getName());
    }

    @Test
    void playSkip_armedBombSquad_chargeExpires() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.SKIP));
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
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.ATTACK));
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
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.GAMBLE_CAT));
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
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.SHUFFLE));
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
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.SEE_THE_FUTURE));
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
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.SKIP));
        manager.playBombSquadCat();
        manager.playSkip();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();

        manager.playBombSquadCat();

        assertEquals(2, countType(manager.getDiscardPile(), CardType.BOMB_SQUAD_CAT));
        assertTrue(manager.isBombSquadArmed());
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void playBombSquadCat_underAttack_firstKittenProtected() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();
        Player b = manager.getCurrentPlayer();
        b.removeCardOfType(CardType.DEFUSE);
        b.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));

        manager.drawCard();
        assertEquals(1, countType(b.getHand(), CardType.EXPLODING_KITTEN));
        assertSame(b, manager.getCurrentPlayer());

        manager.playDefuse(0);
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void playBombSquadCat_underAttack_onlyFirstDrawProtected() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();
        Player b = manager.getCurrentPlayer();
        b.removeCardOfType(CardType.DEFUSE);
        b.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));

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
        b.removeCardOfType(CardType.DEFUSE);
        b.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        b.addCard(new Card(CardType.GAMBLE_CAT));
        manager.playBombSquadCat();
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));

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
        b.removeCardOfType(CardType.DEFUSE);
        b.addCard(new Card(CardType.GAMBLE_CAT));
        b.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playGambleCat();

        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        Card drawn = manager.drawCard();

        assertEquals(CardType.EXPLODING_KITTEN, drawn.getType());
        assertTrue(b.getHand().contains(drawn));
        assertTrue(b.isAlive());
        assertSame(b, manager.getCurrentPlayer());
        assertFalse(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_fourPlayers_turnDoesNotChange() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.BOMB_SQUAD_CAT));

        manager.playBombSquadCat();

        assertEquals("D", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertTrue(manager.isBombSquadArmed());
    }

    @Test
    void playBombSquadCat_newGame_chargeDoesNotCarryOver() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.BOMB_SQUAD_CAT));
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

    @Test
    void playDefuse_afterBombSquadDefuse_nextDefuseUsesCard() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.BOMB_SQUAD_CAT));
        manager.playBombSquadCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.EXPLODING_KITTEN));
        manager.drawCard();
        manager.playDefuse(0);
        Player b = manager.getCurrentPlayer();
        manager.drawCard();

        manager.playDefuse(0);

        assertEquals(0, countType(b.getHand(), CardType.DEFUSE));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.DEFUSE));
    }

    @Test
    void wasLastPlayNoped_afterStartNewGame_isFalse() {
        GameManager manager = new GameManager();
        manager.startNewGame(List.of("A", "B"));

        assertFalse(manager.wasLastPlayNoped());
    }

    @Test
    void wasLastPlayNoped_attackNoped_isTrue() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.ATTACK));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);

        manager.playAttack();

        assertTrue(manager.wasLastPlayNoped());
    }

    @Test
    void wasLastPlayNoped_nopeOnNope_isFalse() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.ATTACK));
        a.addCard(new Card(CardType.NOPE));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);
        manager.playNope(a);

        manager.playAttack();

        assertFalse(manager.wasLastPlayNoped());
    }

    @Test
    void wasLastPlayNoped_nopedPlayThenCleanPlay_isFalse() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.SHUFFLE));
        a.addCard(new Card(CardType.SHUFFLE));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);
        manager.playShuffle();

        manager.playShuffle();

        assertFalse(manager.wasLastPlayNoped());
    }

    @Test
    void wasLastPlayNoped_catPairNoped_isTrue() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);

        manager.playCatPair(CardType.TACOCAT, b);

        assertTrue(manager.wasLastPlayNoped());
    }

    @Test
    void playReverse_beforeStartNewGame_throwsIllegalStateException() {
        GameManager manager = new GameManager();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playReverse);
        assertEquals("gameManager.notStarted", ex.getMessage());
    }

    @Test
    void playReverse_noReverseInHand_throwsAndNothingChanges() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        final List<Card> handBefore = manager.getCurrentPlayer().getHand();
        final List<Card> discardBefore = manager.getDiscardPile();
        final int directionBefore = manager.getDirection();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playReverse);
        assertEquals("gameManager.play.notInHand", ex.getMessage());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(handBefore, manager.getCurrentPlayer().getHand());
        assertEquals(discardBefore, manager.getDiscardPile());
        assertEquals(directionBefore, manager.getDirection());
    }

    @Test
    void playReverse_twoPlayers_reverseDiscardedAndTurnPassesWithoutDrawing() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Card reverse = new Card(CardType.REVERSE);
        manager.getCurrentPlayer().addCard(reverse);
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playReverse();

        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.REVERSE));
        List<Card> discard = manager.getDiscardPile();
        assertSame(reverse, discard.get(discard.size() - 1));
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(-1, manager.getDirection());
    }

    @Test
    void playReverse_fourPlayers_passesCounterClockwiseToD() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.REVERSE));
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playReverse();

        assertEquals("D", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(-1, manager.getDirection());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playReverse_fourPlayersFromD_passesToC() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.REVERSE));

        manager.playReverse();

        assertEquals("C", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(-1, manager.getDirection());
    }

    @Test
    void playReverse_twoReversesInHand_removesOnlyOne() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.REVERSE));
        a.addCard(new Card(CardType.REVERSE));

        manager.playReverse();

        assertEquals(1, countType(a.getHand(), CardType.REVERSE));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.REVERSE));
    }

    @Test
    void playReverse_whileUnderAttack_cancelsOneOwedTurnAndFlips() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();
        manager.getCurrentPlayer().addCard(new Card(CardType.REVERSE));

        manager.playReverse();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(-1, manager.getDirection());
    }

    @Test
    void playReverse_twiceWhileUnderAttack_advancesAfterSecondAndFlipsBack() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        manager.getCurrentPlayer().addCard(new Card(CardType.ATTACK));
        manager.playAttack();
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.REVERSE));
        b.addCard(new Card(CardType.REVERSE));

        manager.playReverse();
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(-1, manager.getDirection());

        manager.playReverse();
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(1, manager.getDirection());
    }

    @Test
    void playReverse_thenReverseFromD_returnsToFirstPlayerAndRestoresClockwise() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C", "D"));
        manager.getCurrentPlayer().addCard(new Card(CardType.REVERSE));
        manager.playReverse();
        assertEquals("D", manager.getCurrentPlayer().getName());
        assertEquals(-1, manager.getDirection());

        manager.getCurrentPlayer().addCard(new Card(CardType.REVERSE));
        manager.playReverse();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getDirection());
    }

    @Test
    void playReverse_skipsEliminatedPlayerGoingCounterClockwise() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        manager.getCurrentPlayer().addCard(new Card(CardType.REVERSE));
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playReverse();

        assertEquals("C", manager.getCurrentPlayer().getName());
        assertEquals(-1, manager.getDirection());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playReverse_fromThirdPlayer_whenMiddleSeatEliminated_skipsDeadSeatToFirstPlayer() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B", "C"));
        eliminateSecondPlayerThroughPlay(manager);
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard(); // A ends; C's turn (B is dead)
        manager.getCurrentPlayer().addCard(new Card(CardType.REVERSE));

        manager.playReverse();

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(-1, manager.getDirection());
    }

    @Test
    void playReverse_unluckyMidDraw_throwsMustFinishDrawing() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.GAMBLE_CAT));
        b.addCard(new Card(CardType.REVERSE));
        manager.playGambleCat();
        manager.placeOnTopOfDrawPile(new Card(CardType.SEE_THE_FUTURE));
        manager.drawCard();
        final int directionBefore = manager.getDirection();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                manager::playReverse);
        assertEquals("gameManager.play.mustFinishDrawing", ex.getMessage());
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(1, countType(b.getHand(), CardType.REVERSE));
        assertEquals(directionBefore, manager.getDirection());
    }

    @Test
    void playReverse_afterUnluckyBeforeDrawing_cancelsExtraDrawAndEndsTurn() {
        GameManager manager = new GameManager(alwaysLast());
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        b.addCard(new Card(CardType.GAMBLE_CAT));
        Card reverse = new Card(CardType.REVERSE);
        b.addCard(reverse);
        manager.playGambleCat();
        final List<Card> pileBefore = manager.getDrawPile();

        manager.playReverse();

        List<Card> discard = manager.getDiscardPile();
        assertSame(reverse, discard.get(discard.size() - 1));
        assertEquals(0, countType(b.getHand(), CardType.REVERSE));
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(-1, manager.getDirection());
        assertEquals(pileBefore, manager.getDrawPile());
    }

    @Test
    void playReverse_noped_reverseDiscardedWithoutFlipping() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.REVERSE));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);

        manager.playReverse();

        assertEquals(0, countType(a.getHand(), CardType.REVERSE));
        assertEquals(1, countType(manager.getDiscardPile(), CardType.REVERSE));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(1, manager.getDirection());
        assertFalse(manager.isNoped());
    }

    @Test
    void playReverse_nopeOnNope_reverseHappens() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        a.addCard(new Card(CardType.REVERSE));
        a.addCard(new Card(CardType.NOPE));
        b.addCard(new Card(CardType.NOPE));
        manager.playNope(b);
        manager.playNope(a);

        manager.playReverse();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(-1, manager.getDirection());
        assertFalse(manager.isNoped());
    }

    @Test
    void playReverse_armedBombSquad_chargeExpires() {
        GameManager manager = new GameManager(alwaysFirst());
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.addCard(new Card(CardType.BOMB_SQUAD_CAT));
        a.addCard(new Card(CardType.REVERSE));
        manager.playBombSquadCat();

        manager.playReverse();

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertFalse(manager.isBombSquadArmed());
        assertEquals(-1, manager.getDirection());
    }
}