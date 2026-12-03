package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class LanguageMenuTest {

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
}