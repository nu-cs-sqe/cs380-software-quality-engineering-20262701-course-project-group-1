package ui;

import domain.CardType;
import java.text.MessageFormat;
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
    private final Locale locale;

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
        this.locale = locale;
    }

    /**
     * Returns the text for a key, with {@code {0}}, {@code {1}}, ... replaced by the arguments.
     *
     * @param key the message key
     * @param args values for the placeholders, in order
     * @return the text in this language, or the key itself if it is missing
     */
    public String get(String key, Object... args) {
        if (!bundle.containsKey(key)) {
            return key;
        }
        Object[] localized = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            localized[i] = localize(args[i]);
        }
        return new MessageFormat(bundle.getString(key), locale).format(localized);
    }

    /**
     * Returns the name of a card in this language.
     *
     * @param type the card type
     * @return the translated card name, or the card's {@code toString()} if it has no translation
     */
    public String cardName(CardType type) {
        return localize(type).toString();
    }

    private Object localize(Object arg) {
        if (!(arg instanceof CardType)) {
            return arg;
        }
        String key = "card." + ((CardType) arg).name();
        if (!bundle.containsKey(key)) {
            return arg;
        }
        return bundle.getString(key);
    }
}