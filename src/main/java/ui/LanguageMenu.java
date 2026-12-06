package ui;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Scanner;

/**
 * Lets the player pick a language at the start of the game.
 *
 * <p>The languages come from {@code languages.properties}, so adding a language only needs a new
 * {@code messages_xx.properties} file and one more tag in that list.
 */
public class LanguageMenu {

    private final List<Messages> languages = new ArrayList<>();
    private final PrintStream out;
    private final Scanner in;

    /**
     * Creates a menu with the supported languages.
     *
     * @param out where to print the menu
     * @param in where to read the choice
     */
    public LanguageMenu(PrintStream out, Scanner in) {
        for (Locale locale : supportedLocales()) {
            languages.add(new Messages(locale));
        }
        this.out = out;
        this.in = in;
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

    /**
     * Prints the menu and reads choices until a valid one is entered.
     *
     * @return the messages for the chosen language, or the first language if there is no input
     */
    public Messages choose() {
        for (int i = 0; i < languages.size(); i++) {
            out.println((i + 1) + " = " + languages.get(i).get("language.name"));
        }
        Optional<Messages> chosen = Optional.empty();
        while (chosen.isEmpty()) {
            out.println(inAllLanguages("language.prompt") + ":");
            if (!in.hasNextLine()) {
                return languages.get(0);
            }
            chosen = languageAt(toChoice(in.nextLine().trim()));
            if (chosen.isEmpty()) {
                out.println(inAllLanguages("language.invalid"));
            }
        }
        return chosen.get();
    }

    private Optional<Messages> languageAt(int choice) {
        if (choice < 1 || choice > languages.size()) {
            return Optional.empty();
        }
        return Optional.of(languages.get(choice - 1));
    }

    private String inAllLanguages(String key) {
        List<String> texts = new ArrayList<>();
        for (Messages messages : languages) {
            texts.add(messages.get(key));
        }
        return String.join(" / ", texts);
    }

    private static int toChoice(String line) {
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}