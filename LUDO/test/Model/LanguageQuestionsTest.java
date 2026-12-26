package Model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the question rules, the password rules and the question bank messages
 * in the chosen language.
 *
 * The questions are built in memory, only the password test opens a new database in its own folder.
 * Every test method checks one thing only, and every test puts English back at the end.
 */
public class LanguageQuestionsTest {

    @TempDir
    File testFolder;

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // A bank of this many easy questions, and the last question has the level that is given
    private static List<Question> bankOf(int count, QuestionDifficulty lastLevel) {
        List<Question> questions = new ArrayList<>();
        for (int id = 1; id <= count; id++) {
            QuestionDifficulty level = id == count ? lastLevel : QuestionDifficulty.EASY;
            questions.add(new Question(id, "Question number " + id, List.of("a", "b", "c", "d"), 0, level));
        }
        return questions;
    }

    // LQ01. A question without a text is refused with a Hebrew message
    @Test
    void questionWithoutTextHasHebrewMessage() {
        Texts.setLanguage(Language.HEBREW);
        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> new Question(1, " ", List.of("a", "b", "c", "d"), 0, QuestionDifficulty.EASY));
        assertEquals("לשאלה אין טקסט.", refused.getMessage());
    }

    // LQ02. A question with the same answer twice is refused with an Arabic message
    @Test
    void sameAnswerTwiceHasArabicMessage() {
        Texts.setLanguage(Language.ARABIC);
        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> new Question(1, "Which?", List.of("a", "a", "c", "d"), 0, QuestionDifficulty.EASY));
        assertEquals("في السؤال الإجابة نفسها مرتين.", refused.getMessage());
    }

    // LQ03. A bank with only the smallest number of questions says so in Hebrew with the number in it
    @Test
    void smallestBankHasHebrewMessage() {
        Texts.setLanguage(Language.HEBREW);
        String message = QuestionManager.checkCanDelete(bankOf(QuestionManager.MIN_QUESTIONS, QuestionDifficulty.EASY), 1);
        assertEquals("במאגר חייבות להישאר לפחות 30 שאלות, ולכן אי אפשר למחוק את השאלה הזו.", message);
    }

    // LQ04. The last hard question cannot change its level, and the Arabic message names the level in Arabic
    @Test
    void lastHardQuestionHasArabicMessage() {
        Texts.setLanguage(Language.ARABIC);
        List<Question> questions = bankOf(QuestionManager.MIN_QUESTIONS + 1, QuestionDifficulty.HARD);
        String message = QuestionManager.checkCanChangeLevel(questions, questions.size(), QuestionDifficulty.EASY);
        assertEquals("هذا آخر سؤال بمستوى صعب، لذلك لا يمكن تغيير مستواه.", message);
    }

    // LQ05. A new password with a space is refused with a Hebrew message
    @Test
    void passwordWithSpaceHasHebrewMessage() {
        AdminAccount account = new AdminAccount(new QuestionDatabase(new File(testFolder, "questions.db")));
        Texts.setLanguage(Language.HEBREW);
        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> account.changePassword("new pass 123"));
        assertEquals("הסיסמה החדשה לא יכולה להכיל רווחים.", refused.getMessage());
    }

    // LQ06. In English the bank message stays the same text as before the languages were added
    @Test
    void englishBankMessageStaysTheSame() {
        String message = QuestionManager.checkCanDelete(bankOf(QuestionManager.MIN_QUESTIONS + 1, QuestionDifficulty.EASY), 99);
        assertEquals("Question 99 is not in the bank.", message);
    }
}
