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
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/**
 * Integration test for User Story #6 (Play in my language): a whole game played in Chinese,
 * using the real LanguageMenu, Messages, TerminalPrinting, GameLoop and GameManager.
 */
class ChineseFullGameIntegrationTest {

    @Test
    void fullGame_chosenChinese_everyStepPrintsChinese() {
        String input = "2\n"      // language menu: 2 = 简体中文
                + "2\n"           // player count
                + "Alice\n"
                + "Bob\n"
                + "d\n"           // Alice draws a Tacocat
                + "\n"            // pass device to Bob
                + "d\n"           // Bob draws the Exploding Kitten and has a Defuse
                + "0\n"           // Bob puts it back on top
                + "\n"            // pass device to Alice
                + "d\n";          // Alice draws it with no Defuse and is eliminated
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(out, true, StandardCharsets.UTF_8);
        Scanner in = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8);

        Messages messages = new LanguageMenu(printStream, in).choose();
        GameManager manager = GameManagerFixtures.alwaysFirstPlayer();
        GameLoop loop = new GameLoop(manager, new TerminalPrinting(printStream, messages), in);
        assertTrue(loop.startFromInput());

        Player alice = manager.getPlayers().get(0);
        while (alice.hasCard(CardType.DEFUSE)) {
            alice.removeCardOfType(CardType.DEFUSE);
        }
        GameManagerFixtures.putOnTop(manager, new Card(CardType.EXPLODING_KITTEN));
        GameManagerFixtures.putOnTop(manager, new Card(CardType.TACOCAT));

        loop.runTurns();

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(manager.isGameOver());
        assertEquals("Bob", manager.getWinner().getName());
        assertTrue(output.contains("请输入玩家人数（2-4）："));
        assertTrue(output.contains("你抽到了：塔可猫"));
        assertTrue(output.contains("把设备交给 Bob"));
        assertTrue(output.contains("你抽到了：爆炸猫"));
        assertTrue(output.contains("还好你有拆弹牌"));
        assertTrue(output.contains("Alice 被炸飞了，出局！"));
        assertTrue(output.contains("Bob 是最后的幸存者，获胜！"));
        assertFalse(output.contains("Drew:"));
        assertFalse(output.contains("Enter card index"));
        assertFalse(output.contains("won"));
    }
}