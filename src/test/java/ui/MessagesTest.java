package ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import domain.CardType;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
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

    @Test
    void realBundles_chineseHasEveryEnglishKey() throws IOException {
        Properties english = load("/messages.properties");
        Properties chinese = load("/messages_zh_CN.properties");

        Set<String> missing = new TreeSet<>(english.stringPropertyNames());
        missing.removeAll(chinese.stringPropertyNames());

        assertEquals(Set.of(), missing);
    }

    private static Properties load(String path) throws IOException {
        Properties properties = new Properties();
        InputStream stream = Objects.requireNonNull(
                MessagesTest.class.getResourceAsStream(path), path);
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }

    @Test
    void get_chineseCardArg_usesChineseCardName() {
        Messages messages = new Messages("testmessages", Locale.SIMPLIFIED_CHINESE);

        assertEquals("抽到了：攻击", messages.get("drew", CardType.ATTACK));
    }


    @Test
    void get_chineseCardArgWithoutName_fallsBackToCardName() {
        Messages messages = new Messages("testmessages", Locale.SIMPLIFIED_CHINESE);

        assertEquals("抽到了：SKIP", messages.get("drew", CardType.SKIP));
    }

    @Test
    void get_englishSpecialCatWithoutName_usesConstantName() {
        Messages messages = new Messages("testmessages", Locale.ENGLISH);

        assertEquals("Drew: SPECIAL_CAT_1", messages.get("drew", CardType.SPECIAL_CAT_1));
    }

    @Test
    void cardName_chinese_returnsChineseName() {
        Messages messages = new Messages("testmessages", Locale.SIMPLIFIED_CHINESE);

        assertEquals("攻击", messages.cardName(CardType.ATTACK));
    }

    @Test
    void cardName_chineseReverse_returnsChineseName() {
        Messages messages = new Messages("testmessages", Locale.SIMPLIFIED_CHINESE);

        assertEquals("逆转", messages.cardName(CardType.REVERSE));
    }
}