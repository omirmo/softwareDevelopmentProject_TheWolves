package Model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the setup texts in the chosen language, the names of the colors and levels and
 * the messages a player sees when the setup is not right.
 *
 * Every test method checks one thing only, and every test puts English back at the end, so the
 * other tests keep their English messages.
 */
public class LanguageSetupTest {

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // Tries to make a game of these players on a new Easy board and returns the message of the refusal
    private static String refusalOf(List<Player> players) {
        Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        return assertThrows(IllegalArgumentException.class,
                () -> new GameSession(players, new Random(1), board, new QuestionBank(List.of()))).getMessage();
    }

    // LS01. A color has its Hebrew name in Hebrew
    @Test
    void colorNameInHebrew() {
        Texts.setLanguage(Language.HEBREW);

        assertEquals("ירוק", PlayerColor.GREEN.getDisplayName());
    }

    // LS02. A level has its Arabic name in Arabic
    @Test
    void levelNameInArabic() {
        Texts.setLanguage(Language.ARABIC);

        assertEquals("صعب", DifficultyLevel.HARD.getDisplayName());
    }

    // LS03. The color boxes of the setup show the name in the chosen language
    @Test
    void colorBoxShowsChosenLanguage() {
        Texts.setLanguage(Language.HEBREW);

        assertEquals("כחול", PlayerColor.BLUE.toString());
    }

    // LS04. A missing nickname is explained in Hebrew
    @Test
    void missingNicknameInHebrew() {
        Texts.setLanguage(Language.HEBREW);

        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> new Player(" ", PlayerColor.RED));
        assertEquals("יש להזין כינוי לכל שחקן.", refused.getMessage());
    }

    // LS05. A long nickname is explained in Arabic with the nickname and the limit in their places
    @Test
    void longNicknameInArabic() {
        Texts.setLanguage(Language.ARABIC);

        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> new Player("abcdefghijklmnopq", PlayerColor.RED));
        assertEquals("اللقب abcdefghijklmnopq طويل جدًا. يمكن أن يتكون اللقب من 15 حرفًا على الأكثر.", refused.getMessage());
    }

    // LS06. The same color twice is explained in Hebrew with the Hebrew name of the color
    @Test
    void sameColorInHebrew() {
        List<Player> players = List.of(new Player("Dana", PlayerColor.RED), new Player("Omer", PlayerColor.RED));
        Texts.setLanguage(Language.HEBREW);

        assertEquals("לכל שחקן צריך להיות צבע אחר, אבל הצבע אדום נבחר פעמיים.", refusalOf(players));
    }

    // LS07. Back in English the same mistake is explained in English again
    @Test
    void backInEnglish() {
        Texts.setLanguage(Language.HEBREW);
        Texts.setLanguage(Language.ENGLISH);
        List<Player> players = List.of(new Player("Dana", PlayerColor.RED), new Player("Omer", PlayerColor.RED));

        assertEquals("Each player must have a different color, but Red was chosen twice.", refusalOf(players));
    }
}
