package ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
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
}