package Model;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Set;

/**
 * Every sentence the players see, in the language they chose. This is how Java translates a
 * program, which is called i18n, short for internationalization.
 *
 * No sentence is written inside the code. The code asks for a sentence by its name, for example
 * Texts.get with menu.newGame, and gets the text in the current language. The texts are kept in
 * one file per language in the languages folder, texts_en for English, texts_he for Hebrew and
 * texts_ar for Arabic. Every file has the same names, only the texts differ. Java reads these
 * files with a ResourceBundle, and the files are saved in UTF8, so Hebrew and Arabic letters are
 * kept as they are.
 *
 * Some sentences have a place for a value, like a nickname or a number. The text marks that place
 * with the number of the value inside curly signs, so {0} is the first value, {1} the second.
 * Each language can put the places in the order that suits it.
 *
 * A name that is missing in the current language falls back to English, and a name that is
 * missing everywhere shows the name itself. So a missing text is easy to see and never stops the game.
 */
public final class Texts {

    // Where the texts files are. Java adds the code of the language, like texts_he.
    public static final String BUNDLE_NAME = "languages.texts";

    // The language of the screens right now. The start of the game sets the saved one.
    private static Language currentLanguage = Language.ENGLISH;
    // Every texts file is read once and then kept
    private static final Map<Language, ResourceBundle> BUNDLES = new EnumMap<>(Language.class);

    // Nobody creates an object of this class, it only holds the methods below
    private Texts() {
    }

    public static synchronized Language getLanguage() {
        return currentLanguage;
    }

    /**
     * Changes the language of every text that is asked for from now on.
     */
    public static synchronized void setLanguage(Language language) {
        if (language == null) {
            throw new IllegalArgumentException("Please choose a language.");
        }
        currentLanguage = language;
    }

    /**
     * True when the current language is read from right to left, Hebrew or Arabic.
     */
    public static boolean isRightToLeft() {
        return getLanguage().isRightToLeft();
    }

    /**
     * The sentence with this name in the current language, with the given values in their places.
     */
    public static String get(String name, Object... values) {
        String text = find(getLanguage(), name);
        if (text == null) {
            text = find(Language.ENGLISH, name);
        }
        if (text == null) {
            return name;
        }
        return fillIn(text, values);
    }

    // The text of a name in one language, or null when that file does not have the name
    private static String find(Language language, String name) {
        ResourceBundle bundle = bundleOf(language);
        if (bundle == null || !bundle.containsKey(name)) {
            return null;
        }
        return bundle.getString(name);
    }

    /**
     * Reads the texts file of a language, or returns null when the file is missing.
     * Java would use the language of the computer when a file is missing, we turn that off,
     * so the game always shows the language the player chose or English.
     */
    static synchronized ResourceBundle bundleOf(Language language) {
        if (!BUNDLES.containsKey(language)) {
            ResourceBundle bundle;
            try {
                bundle = ResourceBundle.getBundle(BUNDLE_NAME, language.getLocale(),
                        ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
            } catch (MissingResourceException missingFile) {
                bundle = null;
            }
            BUNDLES.put(language, bundle);
        }
        return BUNDLES.get(language);
    }

    /**
     * All the names in the texts file of a language. The tests use it to check that every
     * language has every sentence.
     */
    static Set<String> namesOf(Language language) {
        ResourceBundle bundle = bundleOf(language);
        if (bundle == null) {
            return Set.of();
        }
        return new HashSet<>(bundle.keySet());
    }

    /**
     * Puts the values in their places. The place {0} gets the first value, {1} the second and so on.
     * We do it ourselves and not with MessageFormat, because MessageFormat treats a single quote as a
     * special sign and changes numbers, and our texts are full of words like player's.
     */
    static String fillIn(String text, Object... values) {
        String result = text;
        for (int place = 0; place < values.length; place++) {
            result = result.replace("{" + place + "}", String.valueOf(values[place]));
        }
        return result;
    }
}
