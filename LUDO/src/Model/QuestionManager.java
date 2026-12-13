package Model;

import java.util.List;

/**
 * The rules of the question management screens, used only by the administrator.
 *
 * The administrator can add, change and delete questions, see FR ADMIN 2. Every question is
 * checked before it is saved, so the database only ever holds complete questions, see FR ADMIN 3.
 * The questions are saved in the question database, and every new game reads them again,
 * so a change counts from the next game, see FR ADMIN 7.
 */
public class QuestionManager {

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
        database.updateQuestion(checked);
        return checked;
    }

    // The same question twice in the bank would be shown twice in a game, so a text can be used only once.
    // The question that is being changed may of course keep its own text.
    private void checkTextIsNew(String text, int questionIdBeingChanged) {
        for (Question question : database.loadAllQuestions()) {
            if (question.getId() != questionIdBeingChanged && question.getText().equalsIgnoreCase(text)) {
                throw new IllegalArgumentException("The bank already has this question, it is question "
                        + question.getId() + ".");
            }
        }
    }
}
