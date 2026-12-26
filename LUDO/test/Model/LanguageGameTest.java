package Model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the game texts in the chosen language, the messages of the game and the names
 * of the pieces, dice and surprises.
 *
 * Every test plays on a new Easy board with an empty question bank, so no file is opened.
 * Every test method checks one thing only, and every test puts English back at the end.
 */
public class LanguageGameTest {

    private GameSession game;
    private final List<GameEvent> events = new ArrayList<>();

    @BeforeEach
    void createGameOfTwo() {
        List<Player> players = List.of(new Player("Dana", PlayerColor.GREEN), new Player("Omer", PlayerColor.BLUE));
        Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        game = new GameSession(players, new Random(1), board, new QuestionBank(List.of()));
        game.addGameEventListener(events::add);
    }

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // The message of the first event of this type, or null when there was none
    private String messageOf(GameEventType type) {
        for (GameEvent event : events) {
            if (event.getType() == type) {
                return event.getMessage();
            }
        }
        return null;
    }

    // LG01. The roll is told in Hebrew
    @Test
    void rollInHebrew() {
        Texts.setLanguage(Language.HEBREW);
        String roller = game.getCurrentPlayer().getNickname();

        DiceRollResult roll = game.rollDice();

        assertEquals(roller + " הטיל " + roll.getStepDiceValue() + ".", messageOf(GameEventType.DICE_ROLLED));
    }

    // LG02. The same roll is told in English again after going back to English
    @Test
    void rollInEnglishAgain() {
        Texts.setLanguage(Language.HEBREW);
        Texts.setLanguage(Language.ENGLISH);
        String roller = game.getCurrentPlayer().getNickname();

        DiceRollResult roll = game.rollDice();

        assertEquals(roller + " rolled " + roll.getStepDiceValue() + ".", messageOf(GameEventType.DICE_ROLLED));
    }

    // LG03. A move before the roll is refused in Arabic
    @Test
    void moveBeforeRollInArabic() {
        Texts.setLanguage(Language.ARABIC);
        GamePiece piece = game.getCurrentPlayer().getPieces().get(0);

        IllegalStateException refused = assertThrows(IllegalStateException.class, () -> game.movePiece(piece));
        assertEquals("يرجى رمي النرد أولًا.", refused.getMessage());
    }

    // LG04. A piece has its Hebrew name, the color comes in its place
    @Test
    void pieceNameInHebrew() {
        Texts.setLanguage(Language.HEBREW);

        assertEquals("הכלי האדום 2", new GamePiece(PlayerColor.RED, 2).toString());
    }

    // LG05. A piece has its Arabic name
    @Test
    void pieceNameInArabic() {
        Texts.setLanguage(Language.ARABIC);

        assertEquals("الحجر الأحمر 2", new GamePiece(PlayerColor.RED, 2).toString());
    }

    // LG06. A die has its Hebrew name
    @Test
    void dieNameInHebrew() {
        Texts.setLanguage(Language.HEBREW);

        assertEquals("קוביית אולטרה בוסט", DiceType.ULTRA_BOOST.getDisplayName());
    }

    // LG07. A surprise has its Arabic name
    @Test
    void surpriseNameInArabic() {
        Texts.setLanguage(Language.ARABIC);

        assertEquals("إلى النهاية مباشرة", new DirectFinishSurprise().getName());
    }

    // LG08. A question level has its Hebrew name
    @Test
    void questionLevelInHebrew() {
        Texts.setLanguage(Language.HEBREW);

        assertEquals("בינונית", QuestionDifficulty.MEDIUM.getDisplayName());
    }
}
