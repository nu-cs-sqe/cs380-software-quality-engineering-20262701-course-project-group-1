package ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class LanguageMenuTest {

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    private LanguageMenu menuWithInput(String input) {
        return new LanguageMenu(
                new PrintStream(buffer, true, StandardCharsets.UTF_8),
                new Scanner(input));
    }

    private String output() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void supportedLocales_returnsEnglishThenSimplifiedChinese() {
        assertEquals(
                List.of(Locale.ENGLISH, Locale.SIMPLIFIED_CHINESE),
                LanguageMenu.supportedLocales());
    }

    @Test
    void constructor_doesNotThrow() {
        assertDoesNotThrow(() -> new LanguageMenu(System.out, new Scanner("")));
    }

    @Test
    void choose_printsMenu() {
        menuWithInput("1\n").choose();

        assertEquals("1 = English\n2 = 简体中文\nChoose a language / 选择语言:\n", output());
    }

    @Test
    void choose_one_returnsEnglish() {
        Messages messages = menuWithInput("1\n").choose();

        assertEquals("English", messages.get("language.name"));
    }

    @Test
    void choose_two_returnsChinese() {
        Messages messages = menuWithInput("2\n").choose();

        assertEquals("简体中文", messages.get("language.name"));
    }

    @Test
    void choose_zeroThenOne_printsInvalidAndReturnsEnglish() {
        Messages messages = menuWithInput("0\n1\n").choose();

        assertTrue(output().contains("Invalid input / 输入无效\n"));
        assertEquals("English", messages.get("language.name"));
    }

    @Test
    void choose_threeThenTwo_printsInvalidAndReturnsChinese() {
        Messages messages = menuWithInput("3\n2\n").choose();

        assertTrue(output().contains("Invalid input / 输入无效\n"));
        assertEquals("简体中文", messages.get("language.name"));
    }

    @Test
    void choose_notANumberThenOne_printsInvalidAndReturnsEnglish() {
        Messages messages = menuWithInput("abc\n1\n").choose();

        assertTrue(output().contains("Invalid input / 输入无效\n"));
        assertEquals("English", messages.get("language.name"));
    }

    @Test
    void choose_twoWithSpaces_returnsChinese() {
        Messages messages = menuWithInput(" 2 \n").choose();

        assertEquals("简体中文", messages.get("language.name"));
    }

    @Test
    void choose_noInput_returnsEnglish() {
        Messages messages = menuWithInput("").choose();

        assertEquals("English", messages.get("language.name"));
    }
}