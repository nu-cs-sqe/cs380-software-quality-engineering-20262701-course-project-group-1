package ui;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Looks up player-facing text by key for one language.
 */
public class Messages {

    private static final String BASE_NAME = "messages";

    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private final ResourceBundle bundle;

    /**
     * Creates messages for the given language.
     *
     * @param locale the language to show
     */
    public Messages(Locale locale) {
        this(BASE_NAME, locale);
    }

    /**
     * Creates messages from a given bundle. Used by tests so they don't depend on the real
     * translations.
     *
     * @param baseName the bundle name, e.g. {@code "messages"}
     * @param locale the language to show
     */
    Messages(String baseName, Locale locale) {
        this.bundle = ResourceBundle.getBundle(baseName, locale, NO_FALLBACK);
    }

    /**
     * Returns the text for a key.
     *
     * @param key the message key
     * @return the text in this language
     */
    public String get(String key) {
        return bundle.getString(key);
    }
}