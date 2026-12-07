package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/**
 * Integration test for User Story #4 (Play a round): three players take turns through the real
 * GameLoop, GameManager, TurnManager, Player and Deck, with an Attack and two eliminations.
 */
class PlayRoundIntegrationTest {

    private static final String TURN_PREFIX = "Turn: ";

    @Test
    void threePlayers_attackAndEliminations_turnsFollowSeatingOrder() {
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        manager.startNewGame(List.of("A", "B", "C"));
        Player b = manager.getPlayers().get(1);
        Player c = manager.getPlayers().get(2);
        for (Player player : manager.getPlayers()) {
            removeAll(player, CardType.NOPE);
        }
        removeAll(b, CardType.DEFUSE);
        removeAll(c, CardType.DEFUSE);
        Player a = manager.getPlayers().get(0);
        a.addCard(new Card(CardType.ATTACK));
        int attackIndex = a.getHand().size() - 1;
        stackDrawPile(manager);

        String input = attackIndex + "\n\n" // A plays Attack, pass device to B
                + "d\n"                      // B draws (1st of 2 owed turns)
                + "d\n\n"                    // B draws (2nd), pass to C
                + "d\n\n"                    // C draws, pass to A (wraps around)
                + "d\n\n"                    // A draws, pass to B
                + "d\n\n"                    // B draws a Kitten, no Defuse, out; pass to C
                + "d\n\n"                    // C draws, pass to A
                + "d\n\n"                    // A draws, pass to C (B is skipped)
                + "d\n";                     // C draws a Kitten, no Defuse, out
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        runTurns(manager, out, input);

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(
                List.of("A", "B", "B", "C", "A", "B", "C", "A", "C"), turnOrder(output));
        assertFalse(b.isAlive());
        assertFalse(c.isAlive());
        assertTrue(a.isAlive());
        assertTrue(manager.isGameOver());
        assertEquals("A", manager.getWinner().getName());
        assertTrue(output.contains("B eliminated"));
        assertTrue(output.contains("C eliminated"));
        assertTrue(output.contains("A won"));
    }

    private static void removeAll(Player player, CardType type) {
        while (player.hasCard(type)) {
            player.removeCardOfType(type);
        }
    }

    /**
     * Puts the cards on top of the draw pile so they come out in this order:
     * B, B, C, A get a Tacocat, B gets a Kitten, C and A get a Tacocat, C gets a Kitten.
     */
    private static void stackDrawPile(GameManager manager) {
        List<CardType> drawOrder = List.of(
                CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT, CardType.TACOCAT,
                CardType.EXPLODING_KITTEN, CardType.TACOCAT, CardType.TACOCAT,
                CardType.EXPLODING_KITTEN);
        for (int i = drawOrder.size() - 1; i >= 0; i--) {
            GameManagerFixtures.putOnTop(manager, new Card(drawOrder.get(i)));
        }
    }

    private static void runTurns(GameManager manager, ByteArrayOutputStream out, String input) {
        TerminalPrinting printer = new TerminalPrinting(
                new PrintStream(out, true, StandardCharsets.UTF_8));
        Scanner in = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);
        new GameLoop(manager, printer, in).runTurns();
    }

    private static List<String> turnOrder(String output) {
        List<String> names = new ArrayList<>();
        for (String line : output.split("\\R")) {
            if (line.startsWith(TURN_PREFIX)) {
                names.add(line.substring(TURN_PREFIX.length()));
            }
        }
        return names;
    }
}