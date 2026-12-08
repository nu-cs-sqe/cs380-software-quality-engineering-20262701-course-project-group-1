package ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.Card;
import domain.CardType;
import domain.GameManager;
import domain.GameManagerFixtures;
import domain.Player;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class GameLoopTest {

    private static GameLoop loopWithInput(
            GameManager manager, ByteArrayOutputStream out, String input) {
        TerminalPrinting printer = new TerminalPrinting(
                new PrintStream(out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        return new GameLoop(manager, printer, scanner);
    }

    private static GameLoop chineseLoopWithInput(
            GameManager manager, ByteArrayOutputStream out, String input) {
        TerminalPrinting printer = new TerminalPrinting(
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new Messages(Locale.SIMPLIFIED_CHINESE));
        Scanner scanner = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        return new GameLoop(manager, printer, scanner);
    }

    private static String outputOf(ByteArrayOutputStream out) {
        return out.toString(StandardCharsets.UTF_8);
    }

    private static int occurrences(String text, String part) {
        return text.split(Pattern.quote(part), -1).length - 1;
    }

    private static int indexOfType(Player player, CardType type) {
        List<Card> hand = player.getHand();
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).getType() == type) {
                return i;
            }
        }
        return -1;
    }

    private static void ensureInHand(Player player, CardType type) {
        if (indexOfType(player, type) < 0) {
            player.addCard(new Card(type));
        }
    }

    private static void removeAllOfType(Player player, CardType type) {
        while (player.hasCard(type)) {
            player.removeCardOfType(type);
        }
    }

    private static void setUpCats(GameManager manager, int tacocats) {
        for (Player player : manager.getPlayers()) {
            removeAllOfType(player, CardType.NOPE);
            removeAllOfType(player, CardType.TACOCAT);
        }
        for (int i = 0; i < tacocats; i++) {
            manager.getCurrentPlayer().addCard(new Card(CardType.TACOCAT));
        }
    }

    private static void runTurnsWithInput(
            GameManager manager, ByteArrayOutputStream out, String turnInput) {
        GameLoop loop = loopWithInput(manager, out, turnInput);
        loop.runTurns();
    }

    @Test
    void constructor_doesNotThrow() {
        GameManager manager = new GameManager();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertDoesNotThrow(() -> loopWithInput(manager, out, ""));
    }

    @Test
    void run_onePlayer_rejectsAndDoesNotStart() {
        GameManager manager = new GameManager();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GameLoop loop = loopWithInput(manager, out, "1\n");

        loop.run();

        assertTrue(manager.getPlayers().isEmpty());
        assertFalse(outputOf(out).isEmpty());
    }

    @Test
    void run_fourPlayers_startsAndPrintsSetup() {
        GameManager manager = new GameManager();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GameLoop loop = loopWithInput(manager, out, "4\nA\nB\nC\nD\nq\n");

        loop.run();

        assertEquals(4, manager.getPlayers().size());
        assertEquals("A", manager.getPlayers().get(0).getName());
        assertEquals("D", manager.getPlayers().get(3).getName());
        String printed = outputOf(out);
        assertTrue(printed.contains("A alive"));
        assertTrue(printed.contains("B alive"));
        assertTrue(printed.contains("C alive"));
        assertTrue(printed.contains("D alive"));
        assertTrue(printed.contains("Current turn:"));
    }

    @Test
    void run_blankName_rejectsAndDoesNotStart() {
        GameManager manager = new GameManager();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GameLoop loop = loopWithInput(manager, out, "2\n\nB\n");

        loop.run();

        assertTrue(manager.getPlayers().isEmpty());
        assertFalse(outputOf(out).isEmpty());
    }

    @Test
    void run_playAttack_byIndex_movesTurn() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        ensureInHand(a, CardType.ATTACK);
        int attackIndex = indexOfType(a, CardType.ATTACK);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, attackIndex + "\n\nq\n");

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(2, manager.getTurnsRemaining());
        assertTrue(outputOf(out).contains("Turn:"));
    }

    @Test
    void run_playShuffle_byIndex_keepsTurn() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        ensureInHand(a, CardType.SHUFFLE);
        int shuffleIndex = indexOfType(a, CardType.SHUFFLE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, shuffleIndex + "\nq\n");

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void run_playSeeTheFuture_byIndex_printsPeek() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        ensureInHand(a, CardType.SEE_THE_FUTURE);
        int index = indexOfType(a, CardType.SEE_THE_FUTURE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nq\n");

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertTrue(outputOf(out).contains("See the Future:"));
    }

    @Test
    void run_draw_nonExploding_endsTurn() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        GameManagerFixtures.putOnTop(manager, new Card(CardType.SEE_THE_FUTURE));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "d\n\nq\n");

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertTrue(outputOf(out).contains("Drew: See_The_Future"));
    }

    @Test
    void run_drawExplodingKitten_withDefuse_reinsertsAtTop() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        GameManagerFixtures.putOnTop(manager, kitten);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "d\n0\n\nq\n");

        assertSame(kitten, manager.getDrawPile().get(0));
        assertEquals("B", manager.getCurrentPlayer().getName());
        Player a = manager.getPlayers().get(0);
        assertEquals(0, countType(a.getHand(), CardType.EXPLODING_KITTEN));
    }

    @Test
    void run_drawExplodingKitten_withDefuse_reinsertsAtBottom() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        GameManagerFixtures.putOnTop(manager, kitten);
        int bottomAfterDraw = manager.getDrawPile().size() - 1;
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "d\n" + bottomAfterDraw + "\n\nq\n");

        List<Card> pile = manager.getDrawPile();
        assertSame(kitten, pile.get(pile.size() - 1));
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void run_drawExplodingKitten_nonNumberThenTop_asksAgainAndReinserts() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        GameManagerFixtures.putOnTop(manager, kitten);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "d\nx\n0\n\nq\n");

        String printed = outputOf(out);
        assertTrue(printed.contains("Invalid input"));
        assertEquals(2, occurrences(printed, "Enter reinsert index"));
        assertSame(kitten, manager.getDrawPile().get(0));
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void run_drawExplodingKitten_positionPastBottomThenTop_asksAgainAndReinserts() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        GameManagerFixtures.putOnTop(manager, kitten);
        int pastBottom = manager.getDrawPile().size();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "d\n" + pastBottom + "\n0\n\nq\n");

        String printed = outputOf(out);
        assertTrue(printed.contains("That position is not in the draw pile."));
        assertEquals(2, occurrences(printed, "Enter reinsert index"));
        assertSame(kitten, manager.getDrawPile().get(0));
        assertEquals("B", manager.getCurrentPlayer().getName());
    }

    @Test
    void run_drawExplodingKitten_withoutDefuse_eliminatesAndEndsGame() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.DEFUSE);
        GameManagerFixtures.putOnTop(manager, new Card(CardType.EXPLODING_KITTEN));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "d\n");

        assertFalse(a.isAlive());
        assertTrue(manager.isGameOver());
        assertEquals("B", manager.getWinner().getName());
        String printed = outputOf(out);
        assertTrue(printed.contains("A"));
        assertTrue(printed.toLowerCase().contains("eliminated"));
        assertTrue(printed.contains("B"));
        assertTrue(printed.toLowerCase().contains("won"));
    }

    @Test
    void run_twoPlayers_drawUntilEliminate_printsWinner() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GameLoop loop = loopWithInput(manager, out, "2\nA\nB\nd\n");

        assertTrue(loop.startFromInput());
        Player a = manager.getCurrentPlayer();
        a.removeCardOfType(CardType.DEFUSE);
        GameManagerFixtures.putOnTop(manager, new Card(CardType.EXPLODING_KITTEN));
        loop.runTurns();

        assertTrue(manager.isGameOver());
        assertEquals("B", manager.getWinner().getName());
        String printed = outputOf(out);
        assertTrue(printed.contains("A alive"));
        assertTrue(printed.toLowerCase().contains("eliminated"));
        assertTrue(printed.toLowerCase().contains("won"));
    }

    @Test
    void main_startsWithoutThrowing_whenQuitImmediately() {
        String input = "1\n2\nA\nB\nq\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        java.io.InputStream originalIn = System.in;
        try {
            System.setIn(in);
            System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
            assertDoesNotThrow(() -> Main.main(new String[] {}));
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        assertTrue(outputOf(out).contains("Current turn:"));
    }

    @Test
    void run_playDefuseFromMenu_printsErrorAndHandUnchanged() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        ensureInHand(a, CardType.DEFUSE);
        int defuseIndex = indexOfType(a, CardType.DEFUSE);
        List<Card> handBefore = a.getHand();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, defuseIndex + "\nq\n");

        assertEquals(handBefore, a.getHand());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertTrue(outputOf(out).contains("Cannot play that card now"));
    }

    @Test
    void run_invalidIndex_printsErrorAndTurnUnchanged() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        List<Card> handBefore = a.getHand();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "99\nq\n");

        assertEquals(handBefore, a.getHand());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertTrue(outputOf(out).contains("Invalid card index"));
    }

    @Test
    void run_indexEqualToHandSize_printsErrorAndTurnUnchanged() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        List<Card> handBefore = a.getHand();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, handBefore.size() + "\nq\n");

        assertEquals(handBefore, a.getHand());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertTrue(outputOf(out).contains("Invalid card index"));
    }

    @Test
    void run_negativeIndex_printsErrorAndTurnUnchanged() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        List<Card> handBefore = a.getHand();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "-1\nq\n");

        assertEquals(handBefore, a.getHand());
        assertEquals("A", manager.getCurrentPlayer().getName());
        assertTrue(outputOf(out).contains("Invalid card index"));
    }

    @Test
    void run_nonIntegerInput_printsErrorAndTurnUnchanged() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        assertEquals("A", manager.getCurrentPlayer().getName());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "x\nq\n");

        assertEquals("A", manager.getCurrentPlayer().getName());
        assertTrue(outputOf(out).contains("Invalid input"));
    }

    @Test
    void run_afterTurnEnds_promptsHotseatPass() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        GameManagerFixtures.putOnTop(manager, new Card(CardType.SEE_THE_FUTURE));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, "d\n\nq\n");

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertTrue(outputOf(out).contains("Pass device to B"));
        assertTrue(outputOf(out).contains("Press Enter"));
    }

    @Test
    void run_playGambleCatLucky_printsLuckyAndPassesTurn() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        ensureInHand(a, CardType.GAMBLE_CAT);
        int index = indexOfType(a, CardType.GAMBLE_CAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n\nq\n");

        assertEquals("B", manager.getCurrentPlayer().getName());
        String printed = outputOf(out);
        assertTrue(printed.contains("Gamble Cat: lucky! Your turn ends without drawing"));
        assertTrue(printed.contains("Pass device to B"));
    }

    @Test
    void run_playGambleCatUnlucky_printsUnluckyAndNeedsTwoDraws() {
        GameManager manager = GameManagerFixtures.alwaysLastPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        ensureInHand(b, CardType.GAMBLE_CAT);
        int index = indexOfType(b, CardType.GAMBLE_CAT);
        GameManagerFixtures.putOnTop(manager, new Card(CardType.SEE_THE_FUTURE));
        GameManagerFixtures.putOnTop(manager, new Card(CardType.SEE_THE_FUTURE));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nd\nd\n\nq\n");

        assertEquals("A", manager.getCurrentPlayer().getName());
        String printed = outputOf(out);
        assertTrue(printed.contains("Gamble Cat: unlucky! Draw two cards to end your turn"));
        assertEquals(1, printed.split("Pass device to A", -1).length - 1);
    }

    @Test
    void run_playCardBetweenUnluckyDraws_rejectedAndTurnUnchanged() {
        GameManager manager = GameManagerFixtures.alwaysLastPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        ensureInHand(b, CardType.GAMBLE_CAT);
        b.addCard(new Card(CardType.ATTACK));
        int gambleIndex = indexOfType(b, CardType.GAMBLE_CAT);
        GameManagerFixtures.putOnTop(manager, new Card(CardType.SEE_THE_FUTURE));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GameLoop loop = loopWithInput(manager, out, gambleIndex + "\nd\n");
        loop.runTurns();
        int attackIndex = indexOfType(b, CardType.ATTACK);
        int attacksBefore = countType(b.getHand(), CardType.ATTACK);

        runTurnsWithInput(manager, out, attackIndex + "\nq\n");

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(attacksBefore, countType(b.getHand(), CardType.ATTACK));
    }

    @Test
    void run_playSpecialCat_twoPlayersFullSet_printsEliminatedAndWinner() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        giveAllSpecialCats(a);
        int index = indexOfType(a, CardType.SPECIAL_CAT_2);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n");

        assertTrue(manager.isGameOver());
        assertSame(a, manager.getWinner());
        String printed = outputOf(out);
        assertTrue(printed.contains("B eliminated\n"));
        assertTrue(printed.contains("A won\n"));
    }

    @Test
    void run_playSpecialCat_threePlayersAlive_rejectedAndCatsKept() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B", "C"));
        Player a = manager.getCurrentPlayer();
        giveAllSpecialCats(a);
        int index = indexOfType(a, CardType.SPECIAL_CAT_1);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nq\n");

        assertFalse(manager.isGameOver());
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, countType(a.getHand(), CardType.SPECIAL_CAT_1));
        assertEquals(1, countType(a.getHand(), CardType.SPECIAL_CAT_4));
    }

    @Test
    void run_playShuffle_nobodyHoldsNope_noNopePrompt() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        ensureInHand(a, CardType.SHUFFLE);
        int index = indexOfType(a, CardType.SHUFFLE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nq\n");

        assertFalse(outputOf(out).contains("Nope?"));
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void run_playAttack_otherPlayerNopes_attackCancelled() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.ATTACK);
        int index = indexOfType(a, CardType.ATTACK);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nB\nq\n");

        String printed = outputOf(out);
        assertTrue(printed.contains("Nope?"));
        assertTrue(printed.contains("B played Nope"));
        assertTrue(printed.contains("Attack was Noped"));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void run_playAttack_nopeOnNope_attackHappens() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        a.addCard(new Card(CardType.NOPE));
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.ATTACK);
        int index = indexOfType(a, CardType.ATTACK);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nB\nA\n\nq\n");

        assertSame(b, manager.getCurrentPlayer());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void run_playAttack_unknownNopeName_printsErrorAndAttackHappens() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.ATTACK);
        int index = indexOfType(a, CardType.ATTACK);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nZ\n\n\nq\n");

        assertTrue(outputOf(out).contains("No such player"));
        assertSame(b, manager.getCurrentPlayer());
        assertEquals(2, manager.getTurnsRemaining());
    }

    @Test
    void run_playAttack_nopeFromPlayerWithoutNope_printsErrorAndAttackHappens() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.ATTACK);
        int index = indexOfType(a, CardType.ATTACK);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nA\n\n\nq\n");

        assertTrue(outputOf(out).contains("You don't have that card."));
        assertSame(b, manager.getCurrentPlayer());
    }

    @Test
    void run_playGambleCat_noped_noCoinFlipLine() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.GAMBLE_CAT);
        int index = indexOfType(a, CardType.GAMBLE_CAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nB\nq\n");

        String printed = outputOf(out);
        assertTrue(printed.contains("Gamble_Cat was Noped"));
        assertFalse(printed.contains("Gamble Cat:"));
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void run_playNopeFromMenu_printsCannotPlayAndNopeKept() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        removeAllOfType(a, CardType.NOPE);
        a.addCard(new Card(CardType.NOPE));
        int index = indexOfType(a, CardType.NOPE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nq\n");

        assertTrue(outputOf(out).contains("Cannot play that card now"));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, countType(a.getHand(), CardType.NOPE));
    }

    @Test
    void run_playCatPair_stealsFromTarget() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        removeAllOfType(a, CardType.TACOCAT);
        a.addCard(new Card(CardType.TACOCAT));
        a.addCard(new Card(CardType.TACOCAT));
        int index = indexOfType(a, CardType.TACOCAT);
        final int bSizeBefore = b.getHand().size();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n2\nB\nq\n");

        assertTrue(outputOf(out).contains("Stole: "));
        assertEquals(bSizeBefore - 1, b.getHand().size());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.TACOCAT));
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void run_playCatTriple_takesNamedCard() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        setUpCats(manager, 3);
        Player a = manager.getCurrentPlayer();
        int index = indexOfType(a, CardType.TACOCAT);
        final int defusesBefore = countType(a.getHand(), CardType.DEFUSE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n3\nB\nDefuse\nq\n");

        assertTrue(outputOf(out).contains("Stole: Defuse"));
        assertEquals(defusesBefore + 1, countType(a.getHand(), CardType.DEFUSE));
    }

    @Test
    void run_playCatTriple_targetLacksCard_printsNothingToSteal() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        setUpCats(manager, 3);
        Player a = manager.getCurrentPlayer();
        removeAllOfType(manager.getPlayers().get(1), CardType.ATTACK);
        int index = indexOfType(a, CardType.TACOCAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n3\nB\nAttack\nq\n");

        assertTrue(outputOf(out).contains("Nothing to steal"));
        assertEquals(3, countType(manager.getDiscardPile(), CardType.TACOCAT));
    }

    @Test
    void run_playCatPair_onlyOneCat_printsNeedTwo() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        setUpCats(manager, 1);
        Player a = manager.getCurrentPlayer();
        int index = indexOfType(a, CardType.TACOCAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n2\nq\n");

        assertTrue(outputOf(out).contains("You need 2 Tacocat cards"));
        assertEquals(1, countType(a.getHand(), CardType.TACOCAT));
    }

    @Test
    void run_playCatPair_unknownTarget_printsPickAnother() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        setUpCats(manager, 2);
        Player a = manager.getCurrentPlayer();
        int index = indexOfType(a, CardType.TACOCAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n2\nZ\nq\n");

        assertTrue(outputOf(out).contains("Pick another living player"));
        assertEquals(2, countType(a.getHand(), CardType.TACOCAT));
    }

    @Test
    void run_playCatPair_targetSelf_printsPickAnother() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        setUpCats(manager, 2);
        Player a = manager.getCurrentPlayer();
        int index = indexOfType(a, CardType.TACOCAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n2\nA\nq\n");

        assertTrue(outputOf(out).contains("Pick another living player"));
        assertEquals(2, countType(a.getHand(), CardType.TACOCAT));
    }

    @Test
    void run_playCatTriple_unknownCard_printsNoSuchCard() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        setUpCats(manager, 3);
        Player a = manager.getCurrentPlayer();
        int index = indexOfType(a, CardType.TACOCAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n3\nB\nBanana\nq\n");

        assertTrue(outputOf(out).contains("No such card"));
        assertEquals(3, countType(a.getHand(), CardType.TACOCAT));
    }

    @Test
    void run_playCatPair_noped_printsNoped() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        setUpCats(manager, 2);
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        b.addCard(new Card(CardType.NOPE));
        int index = indexOfType(a, CardType.TACOCAT);
        final int bSizeBefore = b.getHand().size();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n2\nB\nB\nq\n");

        assertTrue(outputOf(out).contains("Tacocat was Noped"));
        assertEquals(bSizeBefore - 1, b.getHand().size());
        assertEquals(2, countType(manager.getDiscardPile(), CardType.TACOCAT));
    }

    @Test
    void run_playCats_invalidCount_printsInvalidInput() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        setUpCats(manager, 2);
        Player a = manager.getCurrentPlayer();
        int index = indexOfType(a, CardType.TACOCAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n5\nq\n");

        assertTrue(outputOf(out).contains("Invalid input"));
        assertEquals(2, countType(a.getHand(), CardType.TACOCAT));
    }


    @Test
    void run_playSkip_byIndex_endsTurnWithoutDrawing() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        ensureInHand(a, CardType.SKIP);
        int index = indexOfType(a, CardType.SKIP);
        final List<Card> pileBefore = manager.getDrawPile();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n\nq\n");

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.SKIP));
    }

    @Test
    void run_playSkip_otherPlayerNopes_turnUnchanged() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.SKIP);
        int index = indexOfType(a, CardType.SKIP);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nB\nq\n");

        String printed = outputOf(out);
        assertTrue(printed.contains("B played Nope"));
        assertTrue(printed.contains("Skip was Noped"));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void run_playBombSquadCat_byIndex_armsChargeAndKeepsTurn() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        ensureInHand(a, CardType.BOMB_SQUAD_CAT);
        int index = indexOfType(a, CardType.BOMB_SQUAD_CAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nq\n");

        assertTrue(manager.isBombSquadArmed());
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
        String printed = outputOf(out);
        assertEquals(2, occurrences(printed, "Bomb Squad armed for your next draw"));
        assertFalse(printed.contains("Nope?"));
    }

    @Test
    void run_playBombSquadCat_otherPlayerHoldsNope_noNopePromptAndChargeArms() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.BOMB_SQUAD_CAT);
        int index = indexOfType(a, CardType.BOMB_SQUAD_CAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nq\n");

        assertTrue(manager.isBombSquadArmed());
        assertEquals(1, countType(b.getHand(), CardType.NOPE));
        assertFalse(outputOf(out).contains("Nope?"));
        assertSame(a, manager.getCurrentPlayer());
    }

    @Test
    void run_drawExplodingKitten_withBombSquadArmed_reinsertsWithoutDefuse() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        a.removeCardOfType(CardType.DEFUSE);
        ensureInHand(a, CardType.BOMB_SQUAD_CAT);
        int index = indexOfType(a, CardType.BOMB_SQUAD_CAT);
        Card kitten = new Card(CardType.EXPLODING_KITTEN);
        GameManagerFixtures.putOnTop(manager, kitten);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nd\n0\n\nq\n");

        assertSame(kitten, manager.getDrawPile().get(0));
        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(0, countType(a.getHand(), CardType.EXPLODING_KITTEN));
        assertEquals(0, countType(manager.getDiscardPile(), CardType.DEFUSE));
        assertTrue(a.isAlive());
    }

    @Test
    void run_playKittyLitter_byIndex_movesTopCardAndKeepsTurn() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        ensureInHand(a, CardType.KITTY_LITTER);
        int index = indexOfType(a, CardType.KITTY_LITTER);
        Card oldTop = manager.getDrawPile().get(0);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nq\n");

        List<Card> pile = manager.getDrawPile();
        assertSame(oldTop, pile.get(pile.size() - 1));
        assertTrue(outputOf(out).contains("Moved the top card to the bottom"));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
    }

    @Test
    void run_playKittyLitter_otherPlayerNopes_drawPileUnchanged() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.KITTY_LITTER);
        int index = indexOfType(a, CardType.KITTY_LITTER);
        final List<Card> pileBefore = manager.getDrawPile();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nB\nq\n");

        String printed = outputOf(out);
        assertTrue(printed.contains("B played Nope"));
        assertTrue(printed.contains("Kitty_Litter was Noped"));
        assertFalse(printed.contains("Moved the top card to the bottom"));
        assertEquals(pileBefore, manager.getDrawPile());
        assertSame(a, manager.getCurrentPlayer());
    }

    private static void giveAllSpecialCats(Player player) {
        player.addCard(new Card(CardType.SPECIAL_CAT_1));
        player.addCard(new Card(CardType.SPECIAL_CAT_2));
        player.addCard(new Card(CardType.SPECIAL_CAT_3));
        player.addCard(new Card(CardType.SPECIAL_CAT_4));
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

    @Test
    void startFromInput_chinese_invalidCount_printsChinese() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GameLoop loop = chineseLoopWithInput(new GameManager(), out, "1\n");

        assertFalse(loop.startFromInput());
        String printed = outputOf(out);
        assertTrue(printed.contains("请输入玩家人数（2-4）："));
        assertTrue(printed.contains("人数不对哦"));
    }

    @Test
    void runTurns_chinese_invalidInputThenDraw_printsChinese() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        GameManagerFixtures.putOnTop(manager, new Card(CardType.ATTACK));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        chineseLoopWithInput(manager, out, "x\nd\n\nq\n").runTurns();

        String printed = outputOf(out);
        assertTrue(printed.contains("看不懂你的输入，再试一次"));
        assertTrue(printed.contains("你抽到了：攻击"));
        assertTrue(printed.contains("把设备交给 B"));
    }

    @Test
    void runTurns_chinese_playKittyLitter_printsChinese() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(manager.getPlayers().get(1), CardType.NOPE);
        ensureInHand(a, CardType.KITTY_LITTER);
        int index = indexOfType(a, CardType.KITTY_LITTER);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        chineseLoopWithInput(manager, out, index + "\nq\n").runTurns();

        assertTrue(outputOf(out).contains("猫砂一铲，牌堆顶的牌被埋到了最底下"));
    }


    @Test
    void runTurns_chinese_playBombSquadCat_printsChinese() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(manager.getPlayers().get(1), CardType.NOPE);
        ensureInHand(a, CardType.BOMB_SQUAD_CAT);
        int index = indexOfType(a, CardType.BOMB_SQUAD_CAT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        chineseLoopWithInput(manager, out, index + "\nq\n").runTurns();

        assertTrue(outputOf(out).contains("拆弹猫已待命，下一次抽牌有保护"));
    }

    @Test
    void runTurns_chinese_otherPlayerNopes_printsChinese() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.KITTY_LITTER);
        int index = indexOfType(a, CardType.KITTY_LITTER);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        chineseLoopWithInput(manager, out, index + "\nB\nq\n").runTurns();

        String printed = outputOf(out);
        assertTrue(printed.contains("有人要 Nope 吗？"));
        assertTrue(printed.contains("B 大喊一声：Nope！"));
        assertTrue(printed.contains("猫砂 被 Nope 了，白打！"));
    }

    @Test
    void runTurns_chinese_catTripleNamedInChinese_stealsCard() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        setUpCats(manager, 3);
        Player a = manager.getCurrentPlayer();
        int index = indexOfType(a, CardType.TACOCAT);
        final int defusesBefore = countType(a.getHand(), CardType.DEFUSE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        chineseLoopWithInput(manager, out, index + "\n3\nB\n拆弹\nq\n").runTurns();

        String printed = outputOf(out);
        assertTrue(printed.contains("输入 2：随机顺走一张牌；输入 3：指定一张牌："));
        assertTrue(printed.contains("要对哪位玩家下手？"));
        assertTrue(printed.contains("顺到了：拆弹"));
        assertEquals(defusesBefore + 1, countType(a.getHand(), CardType.DEFUSE));
    }

    @Test
    void runTurns_chinese_drawKittenWithDefuse_printsChineseReinsertPrompt() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        GameManagerFixtures.putOnTop(manager, new Card(CardType.EXPLODING_KITTEN));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        chineseLoopWithInput(manager, out, "d\n0\n\nq\n").runTurns();

        assertTrue(outputOf(out).contains("爆炸猫！还好你有拆弹牌，把它偷偷塞回牌堆吧"));
    }

    @Test
    void run_playCatPairBetweenUnluckyDraws_rejectedAndCatsKept() {
        GameManager manager = GameManagerFixtures.alwaysLastPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player b = manager.getCurrentPlayer();
        setUpCats(manager, 0);
        ensureInHand(b, CardType.GAMBLE_CAT);
        int gambleIndex = indexOfType(b, CardType.GAMBLE_CAT);
        GameManagerFixtures.putOnTop(manager, new Card(CardType.SEE_THE_FUTURE));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        runTurnsWithInput(manager, out, gambleIndex + "\nd\n");
        b.addCard(new Card(CardType.TACOCAT));
        b.addCard(new Card(CardType.TACOCAT));
        int catIndex = indexOfType(b, CardType.TACOCAT);

        runTurnsWithInput(manager, out, catIndex + "\n2\nA\nq\n");

        String printed = outputOf(out);
        assertTrue(printed.contains("Steal from which player?"));
        assertTrue(printed.contains("You must finish drawing first."));
        assertEquals(2, b.countOf(CardType.TACOCAT));
        assertSame(b, manager.getCurrentPlayer());
    }

    @Test
    void run_nopedAttackThenUnplayableCard_onlyAttackReportedNoped() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.ATTACK);
        int attackIndex = indexOfType(a, CardType.ATTACK);
        int defuseIndex = indexOfType(a, CardType.DEFUSE);
        if (defuseIndex > attackIndex) {
            defuseIndex--;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, attackIndex + "\nB\n" + defuseIndex + "\nq\n");

        String printed = outputOf(out);
        assertTrue(printed.contains("Cannot play that card now"));
        assertEquals(1, occurrences(printed, "was Noped"));
    }

    @Test
    void run_playReverse_byIndex_endsTurnWithoutDrawing() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        ensureInHand(a, CardType.REVERSE);
        int index = indexOfType(a, CardType.REVERSE);
        final List<Card> pileBefore = manager.getDrawPile();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n\nq\n");

        assertEquals("B", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(pileBefore, manager.getDrawPile());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.REVERSE));
        assertFalse(outputOf(out).contains("was Noped"));
    }

    @Test
    void run_playReverse_otherPlayerNopes_turnAndDirectionUnchanged() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.REVERSE);
        int index = indexOfType(a, CardType.REVERSE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\nB\nq\n");

        String printed = outputOf(out);
        assertTrue(printed.contains("B played Nope"));
        assertTrue(printed.contains("Reverse was Noped"));
        assertSame(a, manager.getCurrentPlayer());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(1, manager.getDirection());
    }

    @Test
    void run_playReverse_fourPlayers_passesCounterClockwiseToD() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B", "C", "D"));
        Player a = manager.getCurrentPlayer();
        for (Player player : manager.getPlayers()) {
            removeAllOfType(player, CardType.NOPE);
        }
        ensureInHand(a, CardType.REVERSE);
        int index = indexOfType(a, CardType.REVERSE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        runTurnsWithInput(manager, out, index + "\n\nq\n");

        assertEquals("D", manager.getCurrentPlayer().getName());
        assertEquals(1, manager.getTurnsRemaining());
        assertEquals(1, countType(manager.getDiscardPile(), CardType.REVERSE));
    }

    @Test
    void runTurns_chinese_playReverseNoped_printsChinese() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B"));
        Player a = manager.getCurrentPlayer();
        Player b = manager.getPlayers().get(1);
        removeAllOfType(a, CardType.NOPE);
        removeAllOfType(b, CardType.NOPE);
        b.addCard(new Card(CardType.NOPE));
        ensureInHand(a, CardType.REVERSE);
        int index = indexOfType(a, CardType.REVERSE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        chineseLoopWithInput(manager, out, index + "\nB\nq\n").runTurns();

        String printed = outputOf(out);
        assertTrue(printed.contains("有人要 Nope 吗？"));
        assertTrue(printed.contains("B 大喊一声：Nope！"));
        assertTrue(printed.contains("逆转 被 Nope 了，白打！"));
    }
}
