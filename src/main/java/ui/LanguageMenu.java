package ui;

import java.util.ArrayList;
import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;

/**
 * Lets the player pick a language at the start of the game.
 *
 * <p>The languages come from {@code languages.properties}, so adding a language only needs a new
 * {@code messages_xx.properties} file and one more tag in that list.
 */
public class LanguageMenu {
    /**
     * Creates a menu with the supported languages.
     *
     * @param out where to print the menu
     * @param in where to read the choice
     */
    public LanguageMenu(PrintStream out, Scanner in) {
    }

    /**
     * Returns the languages the game supports, in menu order.
     *
     * @return the supported languages
     */
    public static List<Locale> supportedLocales() {
        String tags = ResourceBundle.getBundle("languages", Locale.ROOT).getString("languages");
        List<Locale> locales = new ArrayList<>();
        for (String tag : tags.split(",")) {
            locales.add(Locale.forLanguageTag(tag.trim()));
        }
        return locales;
    }
}