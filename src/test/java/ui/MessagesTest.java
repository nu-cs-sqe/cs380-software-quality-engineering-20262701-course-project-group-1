package ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.Locale;
import org.junit.jupiter.api.Test;

class MessagesTest {

    @Test
    void constructor_english_doesNotThrow() {
        assertDoesNotThrow(() -> new Messages(Locale.ENGLISH));
    }
}