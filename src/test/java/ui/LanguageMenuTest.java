package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class LanguageMenuTest {

    @Test
    void supportedLocales_returnsEnglishThenSimplifiedChinese() {
        assertEquals(
                List.of(Locale.ENGLISH, Locale.SIMPLIFIED_CHINESE),
                LanguageMenu.supportedLocales());
    }
}