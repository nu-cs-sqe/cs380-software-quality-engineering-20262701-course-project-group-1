package ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class MessagesTest {

    @Test
    void constructor_english_doesNotThrow() {
        assertDoesNotThrow(() -> new Messages(Locale.ENGLISH));
    }


    @Test
    void get_englishKeyExists_returnsEnglishText() {
        Messages messages = new Messages("testmessages", Locale.ENGLISH);

        assertEquals("Hello", messages.get("greeting"));
    }

    @Test
    void get_simplifiedChineseKeyExists_returnsChineseText() {
        Messages messages = new Messages("testmessages", Locale.SIMPLIFIED_CHINESE);

        assertEquals("你好", messages.get("greeting"));
    }

    @Test
    void get_englishWhileDefaultLocaleIsChinese_returnsEnglishText() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.SIMPLIFIED_CHINESE);
        ResourceBundle.clearCache();
        try {
            Messages messages = new Messages("testmessages", Locale.ENGLISH);

            assertEquals("Hello", messages.get("greeting"));
        } finally {
            Locale.setDefault(original);
            ResourceBundle.clearCache();
        }
    }

    @Test
    void get_oneArg_replacesPlaceholder() {
        Messages messages = new Messages("testmessages", Locale.ENGLISH);

        assertEquals("Turn: A", messages.get("turn", "A"));
    }

    @Test
    void get_twoArgs_replacesBothInOrder() {
        Messages messages = new Messages("testmessages", Locale.ENGLISH);

        assertEquals("A stole Attack", messages.get("stole", "A", "Attack"));
    }

    @Test
    void get_missingKey_returnsKey() {
        Messages messages = new Messages("testmessages", Locale.ENGLISH);

        assertEquals("noSuchKey", messages.get("noSuchKey"));
    }

    @Test
    void get_unsupportedLocale_returnsEnglishText() {
        Messages messages = new Messages("testmessages", Locale.FRENCH);

        assertEquals("Hello", messages.get("greeting"));
    }

    @Test
    void get_chineseKeyOnlyInEnglish_returnsEnglishText() {
        Messages messages = new Messages("testmessages", Locale.SIMPLIFIED_CHINESE);

        assertEquals("Only English", messages.get("onlyEnglish"));
    }

    @Test
    void get_escapedApostrophe_printsSingleApostrophe() {
        Messages messages = new Messages("testmessages", Locale.ENGLISH);

        assertEquals("Don't stop", messages.get("apostrophe"));
    }
}