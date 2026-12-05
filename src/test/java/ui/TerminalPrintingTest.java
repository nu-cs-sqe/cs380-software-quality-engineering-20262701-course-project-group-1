package ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.Card;
import domain.CardType;
import domain.Player;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TerminalPrintingTest {

    private ByteArrayOutputStream buffer;
    private TerminalPrinting printer;

    @BeforeEach
    void setUp() {
        buffer = new ByteArrayOutputStream();
        printer = new TerminalPrinting(new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    private String output() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private TerminalPrinting chinesePrinter() {
        return new TerminalPrinting(
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                new Messages(Locale.SIMPLIFIED_CHINESE));
    }

    @Test
    void constructor_doesNotThrow() {
        assertDoesNotThrow(() -> new TerminalPrinting(System.out));
    }

    @Test
    void printSetup_twoPlayers_currentA() {
        Player a = new Player("A");
        Player b = new Player("B");

        printer.printSetup(List.of(a, b), a);

        assertEquals("A alive\nB alive\nCurrent turn: A\n", output());
    }

    @Test
    void printSetup_fourPlayers_currentD() {
        Player a = new Player("A");
        Player b = new Player("B");
        Player c = new Player("C");
        Player d = new Player("D");

        printer.printSetup(List.of(a, b, c, d), d);

        assertEquals(
                "A alive\nB alive\nC alive\nD alive\nCurrent turn: D\n",
                output());
    }

    @Test
    void printTurn_playerA_oneTurn_fiveInPile() {
        printer.printTurn(new Player("A"), 1, 5);

        assertEquals("Turn: A\nTurns remaining: 1\nDraw pile size: 5\n", output());
    }

    @Test
    void printTurn_playerB_twoTurns_emptyPile() {
        printer.printTurn(new Player("B"), 2, 0);

        assertEquals("Turn: B\nTurns remaining: 2\nDraw pile size: 0\n", output());
    }

    @Test
    void printHand_twoCards() {
        printer.printHand(List.of(new Card(CardType.DEFUSE), new Card(CardType.ATTACK)));

        assertEquals("0: Defuse\n1: Attack\n", output());
    }

    @Test
    void printHand_empty() {
        printer.printHand(List.of());

        assertEquals("Hand empty\n", output());
    }

    @Test
    void printHand_threeCards() {
        printer.printHand(List.of(
                new Card(CardType.SEE_THE_FUTURE),
                new Card(CardType.SHUFFLE),
                new Card(CardType.DEFUSE)));

        assertEquals("0: See_The_Future\n1: Shuffle\n2: Defuse\n", output());
    }

    @Test
    void printDiscardTop_empty() {
        printer.printDiscardTop(List.of());

        assertEquals("Discard: empty\n", output());
    }

    @Test
    void printDiscardTop_endsWithAttack() {
        printer.printDiscardTop(List.of(new Card(CardType.DEFUSE), new Card(CardType.ATTACK)));

        assertEquals("Discard top: Attack\n", output());
    }

    @Test
    void printSeeTheFuture_threeCards() {
        printer.printSeeTheFuture(List.of(
                new Card(CardType.EXPLODING_KITTEN),
                new Card(CardType.DEFUSE),
                new Card(CardType.SHUFFLE)));

        assertEquals(
                "See the Future:\n1: Exploding_Kitten\n2: Defuse\n3: Shuffle\n",
                output());
    }

    @Test
    void printSeeTheFuture_empty() {
        printer.printSeeTheFuture(List.of());

        assertEquals("See the Future:\nNo cards\n", output());
    }

    @Test
    void printEliminated_playerA() {
        printer.printEliminated(new Player("A"));

        String text = output();
        assertTrue(text.contains("A"));
        assertTrue(text.toLowerCase().contains("eliminated"));
    }

    @Test
    void printWinner_playerB() {
        printer.printWinner(new Player("B"));

        String text = output();
        assertTrue(text.contains("B"));
        assertTrue(text.toLowerCase().contains("won"));
    }

    @Test
    void printMessage_printsExactLine() {
        printer.printMessage("error");

        assertEquals("error\n", output());
    }

    @Test
    void printGambleResult_lucky_printsLuckyLine() {
        printer.printGambleResult(true);

        String expected = "Gamble Cat: lucky! Your turn ends without drawing"
                + System.lineSeparator();
        assertEquals(expected, buffer.toString(StandardCharsets.UTF_8));
    }

    @Test
    void printGambleResult_unlucky_printsUnluckyLine() {
        printer.printGambleResult(false);

        String expected = "Gamble Cat: unlucky! Draw two cards to end your turn"
                + System.lineSeparator();
        assertEquals(expected, buffer.toString(StandardCharsets.UTF_8));
    }

    @Test
    void printHand_specialCat_printsDisplayName() {
        printer.printHand(List.of(new Card(CardType.SPECIAL_CAT_1)));

        assertEquals("0: Fire Cat\n", output());
    }

    @Test
    void constructor_withMessages_doesNotThrow() {
        assertDoesNotThrow(() -> new TerminalPrinting(System.out, new Messages(Locale.ENGLISH)));
    }

    @Test
    void printSetup_chinese_twoPlayers_currentA() {
        Player a = new Player("A");
        Player b = new Player("B");

        chinesePrinter().printSetup(List.of(a, b), a);

        assertEquals("A 还活着\nB 还活着\n当前回合：A\n", output());
    }

    @Test
    void printTurn_chinese_playerA_oneTurn_fiveInPile() {
        chinesePrinter().printTurn(new Player("A"), 1, 5);

        assertEquals("回合：A\n剩余回合数：1\n牌堆剩余：5\n", output());
    }

    @Test
    void printHand_chinese_empty() {
        chinesePrinter().printHand(List.of());

        assertEquals("两手空空，一张牌都没有\n", output());
    }

    @Test
    void printHand_chinese_oneAttack() {
        chinesePrinter().printHand(List.of(new Card(CardType.ATTACK)));

        assertEquals("0：攻击\n", output());
    }

    @Test
    void printDiscardTop_chinese_empty() {
        chinesePrinter().printDiscardTop(List.of());

        assertEquals("弃牌堆：空\n", output());
    }

    @Test
    void printDiscardTop_chinese_attackOnTop() {
        chinesePrinter().printDiscardTop(List.of(new Card(CardType.ATTACK)));

        assertEquals("弃牌堆顶：攻击\n", output());
    }

    @Test
    void printSeeTheFuture_chinese_noCards() {
        chinesePrinter().printSeeTheFuture(List.of());

        assertEquals("预见未来：\n牌堆已经空空如也\n", output());
    }

    @Test
    void printSeeTheFuture_chinese_oneAttack() {
        chinesePrinter().printSeeTheFuture(List.of(new Card(CardType.ATTACK)));

        assertEquals("预见未来：\n1：攻击\n", output());
    }

    @Test
    void printEliminated_chinese_playerA() {
        chinesePrinter().printEliminated(new Player("A"));

        assertEquals("A 被炸飞了，出局！\n", output());
    }

    @Test
    void printWinner_chinese_playerA() {
        chinesePrinter().printWinner(new Player("A"));

        assertEquals("A 是最后的幸存者，获胜！\n", output());
    }

    @Test
    void printGambleResult_chinese_unlucky() {
        chinesePrinter().printGambleResult(false);

        assertEquals("赌徒猫：赌输了:(要抽两张牌才能结束回合\n", output());
    }

    @Test
    void printMessage_chinese_translatesKey() {
        chinesePrinter().printMessage("gameManager.notStarted");

        assertEquals("游戏还没有开始。\n", output());
    }

    @Test
    void printMessage_chinese_withArg() {
        chinesePrinter().printMessage("gameLoop.enterPlayerName", 1);

        assertEquals("请输入玩家 1 的名字：\n", output());
    }

    @Test
    void printGambleResult_chinese_lucky() {
        chinesePrinter().printGambleResult(true);

        assertEquals("赌徒猫：赌赢了^^本回合直接结束，不用抽牌\n", output());
    }

    @Test
    void cardName_chinese_attack() {
        assertEquals("攻击", chinesePrinter().cardName(CardType.ATTACK));
    }
}
