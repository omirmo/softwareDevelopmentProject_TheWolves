package Model;

import java.util.Locale;

/**
 * The languages of the game. Every screen, button and message is shown in the language the
 * player chose. The questions themselves stay in English.
 *
 * Every language has a short code, the same code that ends the name of its texts file, for
 * example texts_he for Hebrew. Hebrew and Arabic are read from right to left, so the screens
 * are turned around for them.
 */
public enum Language {
    ENGLISH("en", "English", false),
    HEBREW("he", "עברית", true),
    ARABIC("ar", "العربية", true);

    private final String code;
    private final String nativeName;
    private final boolean rightToLeft;

    Language(String code, String nativeName, boolean rightToLeft) {
        this.code = code;
        this.nativeName = nativeName;
        this.rightToLeft = rightToLeft;
    }

    /**
     * The short code of the language, like he for Hebrew.
     */
    public String getCode() {
        return code;
    }

    /**
     * The name of the language written in the language itself, so every player finds their own
     * language in the list even when the screens are in another language.
     */
    public String getNativeName() {
        return nativeName;
    }

    public boolean isRightToLeft() {
        return rightToLeft;
    }

    /**
     * The Java locale of the language. Java uses it to find the texts file of the language.
     */
    public Locale getLocale() {
        return Locale.forLanguageTag(code);
    }

    /**
     * Finds the language of a short code. A code that is missing or unknown gives English,
     * so a damaged settings file still opens the game in a language.
     */
    public static Language fromCode(String code) {
        for (Language language : values()) {
            if (language.code.equals(code)) {
                return language;
            }
        }
        return ENGLISH;
    }

    @Override
    public String toString() {
        return nativeName;
    }
}
