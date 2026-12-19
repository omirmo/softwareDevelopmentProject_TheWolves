package Model;

import java.util.List;

/**
 * The rules of the question management screens, used only by the administrator.
 *
 * The administrator can add, change and delete questions, see FR ADMIN 2. Every question is
 * checked before it is saved, so the database only ever holds complete questions, see FR ADMIN 3.
 * The questions are saved in the question database, and every new game reads them again,
 * so a change counts from the next game, see FR ADMIN 7.
 *
 * The spec asks for a bank of at least 30 questions, and every level needs at least one question
 * for its question squares. So a deletion that breaks one of these is blocked, see FR ADMIN 6,
 * and the last question of a level cannot move to another level either.
 */
public class QuestionManager {

    public static final int MIN_QUESTIONS = 30;

    private final QuestionDatabase database;

    public QuestionManager(QuestionDatabase database) {
        if (database == null) {
            throw new IllegalArgumentException("The question management needs the question database.");
        }
        this.database = database;
    }

    /**
     * Every question of the database, ordered by id.
     */
    public List<Question> getAllQuestions() {
        return database.loadAllQuestions();
    }

    /**
     * Checks a new question and saves it. Returns the saved question with its new id.
     * A question that breaks a rule is not saved, and the message says which rule it broke.
     */
    public Question addQuestion(String text, List<String> answers, int correctAnswerIndex, QuestionDifficulty level) {
        // The Question class checks the text, the four answers, the correct answer and the level.
        // The id is not known before saving, so 0 is used only for this check.
        Question checked = new Question(0, text, answers, correctAnswerIndex, level);
        checkTextIsNew(checked.getText(), 0);
        int newId = database.addQuestion(checked);
        return new Question(newId, checked.getText(), checked.getOptions(), correctAnswerIndex, level);
    }

    /**
     * Checks the new content of a question and saves it in place of the old content.
     */
    public Question updateQuestion(int questionId, String text, List<String> answers, int correctAnswerIndex,
                                   QuestionDifficulty level) {
        Question checked = new Question(questionId, text, answers, correctAnswerIndex, level);
        checkTextIsNew(checked.getText(), questionId);
        String problem = checkCanChangeLevel(database.loadAllQuestions(), questionId, level);
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }
        database.updateQuestion(checked);
        return checked;
    }

    /**
     * Checks if the question with this id may move to the new level. The last question of a level
     * cannot move away, just like it cannot be deleted. Returns null when it may, or a message.
     */
    public static String checkCanChangeLevel(List<Question> questions, int questionId, QuestionDifficulty newLevel) {
        Question toChange = null;
        for (Question question : questions) {
            if (question.getId() == questionId) {
                toChange = question;
            }
        }
        if (toChange == null || toChange.getDifficulty() == newLevel) {
            return null;
        }
        int sameLevel = 0;
        for (Question question : questions) {
            if (question.getDifficulty() == toChange.getDifficulty()) {
                sameLevel++;
            }
        }
        if (sameLevel <= 1) {
            return "This is the last " + toChange.getDifficulty().getDisplayName()
                    + " question, so its level cannot change.";
        }
        return null;
    }

    /**
     * Deletes a question when the rules allow it. Otherwise nothing is deleted and the message says why.
     */
    public void deleteQuestion(int questionId) {
        String problem = checkCanDelete(database.loadAllQuestions(), questionId);
        if (problem != null) {
            throw new IllegalArgumentException(problem);
        }
        database.deleteQuestion(questionId);
    }

    /**
     * Checks if the question with this id may be deleted from this list of questions.
     * Returns null when it may, or a message that explains why it may not.
     */
    public static String checkCanDelete(List<Question> questions, int questionId) {
        Question toDelete = null;
        for (Question question : questions) {
            if (question.getId() == questionId) {
                toDelete = question;
            }
        }
        if (toDelete == null) {
            return "Question " + questionId + " is not in the bank.";
        }
        if (questions.size() <= MIN_QUESTIONS) {
            return "The bank must keep at least " + MIN_QUESTIONS + " questions, so this question cannot be deleted.";
        }
        int sameLevel = 0;
        for (Question question : questions) {
            if (question.getDifficulty() == toDelete.getDifficulty()) {
                sameLevel++;
            }
        }
        if (sameLevel <= 1) {
            return "This is the last " + toDelete.getDifficulty().getDisplayName()
                    + " question, so it cannot be deleted.";
        }
        return null;
    }

    // The same question twice in the bank would be shown twice in a game, so a text can be used only once.
    // The question that is being changed may of course keep its own text.
    // Texts that differ only by capital letters or extra spaces count as the same text.
    private void checkTextIsNew(String text, int questionIdBeingChanged) {
        String newText = Question.comparableText(text);
        for (Question question : database.loadAllQuestions()) {
            if (question.getId() != questionIdBeingChanged && Question.comparableText(question.getText()).equals(newText)) {
                throw new IllegalArgumentException("The bank already has this question, it is question "
                        + question.getId() + ".");
            }
        }
    }
}