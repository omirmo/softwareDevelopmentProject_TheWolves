package Model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of Texts and Language, the sentences of the game in English, Hebrew and Arabic.
 *
 * Besides the texts themselves, the tests check the three texts files against each other, so a
 * sentence that was added in one language and forgotten in another is found right away.
 * Every test method checks one thing only, and every test puts English back at the end.
 */
public class TextsTest {

    // A place for a value inside a text, like {0}
    private static final Pattern PLACE = Pattern.compile("\\{\\d+\\}");

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // TX01. The game starts in English
    @Test
    void englishAtTheStart() {
        assertEquals("Settings", Texts.get("settings.title"));
    }

    // TX02. After choosing Hebrew the text comes from the Hebrew file
    @Test
    void hebrewText() {
        Texts.setLanguage(Language.HEBREW);

        assertEquals("הגדרות", Texts.get("settings.title"));
    }

    // TX03. After choosing Arabic the text comes from the Arabic file
    @Test
    void arabicText() {
        Texts.setLanguage(Language.ARABIC);

        assertEquals("الإعدادات", Texts.get("settings.title"));
    }

    // TX04. The values go into their places in order
    @Test
    void valuesGoIntoTheirPlaces() {
        assertEquals("Dana rolled 6", Texts.fillIn("{0} rolled {1}", "Dana", 6));
    }

    // TX05. A language may put the places in another order
    @Test
    void placesInAnotherOrder() {
        assertEquals("6 for Dana", Texts.fillIn("{1} for {0}", "Dana", 6));
    }

    // TX06. A single quote stays as it is, as in player's
    @Test
    void singleQuoteStays() {
        assertEquals("Dana's turn", Texts.fillIn("{0}'s turn", "Dana"));
    }

    // TX07. A name that no file has shows the name itself, so the missing text is easy to see
    @Test
    void missingNameShowsTheName() {
        assertEquals("no.such.text", Texts.get("no.such.text"));
    }

    // TX08. The Hebrew file has every name of the English file and no other name
    @Test
    void hebrewHasTheSameNames() {
        assertEquals(new TreeSet<>(Texts.namesOf(Language.ENGLISH)), new TreeSet<>(Texts.namesOf(Language.HEBREW)));
    }

    // TX09. The Arabic file has every name of the English file and no other name
    @Test
    void arabicHasTheSameNames() {
        assertEquals(new TreeSet<>(Texts.namesOf(Language.ENGLISH)), new TreeSet<>(Texts.namesOf(Language.ARABIC)));
    }

    // TX10. No text is empty in any language
    @Test
    void noEmptyText() {
        for (Language language : Language.values()) {
            Texts.setLanguage(language);
            for (String name : Texts.namesOf(language)) {
                assertFalse(Texts.get(name).isBlank(), name + " is empty in " + language.getCode());
            }
        }
    }

    // TX11. Every text has the same places in all three languages, so no value is lost in a translation
    @Test
    void samePlacesInEveryLanguage() {
        for (String name : Texts.namesOf(Language.ENGLISH)) {
            Set<String> englishPlaces = placesOf(Language.ENGLISH, name);
            assertEquals(englishPlaces, placesOf(Language.HEBREW, name), name + " in Hebrew");
            assertEquals(englishPlaces, placesOf(Language.ARABIC, name), name + " in Arabic");
        }
    }

    // The places like {0} in the text of one name in one language
    private static Set<String> placesOf(Language language, String name) {
        Set<String> places = new TreeSet<>();
        Matcher matcher = PLACE.matcher(Texts.bundleOf(language).getString(name));
        while (matcher.find()) {
            places.add(matcher.group());
        }
        return places;
    }

    // TX12. A saved code gives its language, and a missing or unknown code gives English
    @Test
    void codeGivesLanguage() {
        assertEquals(Language.HEBREW, Language.fromCode("he"));
        assertEquals(Language.ENGLISH, Language.fromCode("xx"));
        assertEquals(Language.ENGLISH, Language.fromCode(null));
    }

    // TX13. Hebrew and Arabic are read from right to left, English from left to right
    @Test
    void rightToLeftLanguages() {
        assertTrue(Language.HEBREW.isRightToLeft());
        assertTrue(Language.ARABIC.isRightToLeft());
        assertFalse(Language.ENGLISH.isRightToLeft());
    }
}
