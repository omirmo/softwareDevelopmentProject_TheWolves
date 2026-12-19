package Controller;

import Model.Question;
import Model.QuestionBank;
import Model.QuestionDatabase;
import Model.QuestionManager;
import View.MainWindow;
import View.QuestionFormDialog;
import View.QuestionManagementPanel;

/**
 * Runs the question management screens S8 and S9 after the administrator logged in.
 *
 * The buttons of the list screen add, edit and delete questions. Every change goes to the
 * QuestionManager of the model, which checks the rules and saves the question in the database.
 * When a rule is broken, its message is shown and nothing is saved, see FR ADMIN 3 and FR ADMIN 6.
 */
public class QuestionManagementController {

    private final MainWindow mainWindow;
    private final QuestionManagementPanel questionPanel;
    // Created every time the screen opens, so it always works with the current database
    private QuestionManager questionManager;

    public QuestionManagementController(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.questionPanel = mainWindow.getQuestionManagementPanel();
        questionPanel.addAddQuestionListener(event -> addQuestion());
        questionPanel.addEditQuestionListener(event -> editChosenQuestion());
        questionPanel.addDeleteQuestionListener(event -> deleteChosenQuestion());
    }

    /**
     * Opens the list of questions. Only the AdminController calls this, after a right password.
     */
    public void open() {
        try {
            QuestionDatabase database = QuestionDatabase.openDefault();
            // A new database is filled with the questions of the game first, like before a game.
            // Without this the administrator would see an empty list, and the first new question
            // would stop the questions of the game from ever being saved, see FR ADMIN 2.
            database.fillWhenEmpty(QuestionBank.readInitialQuestions());
            questionManager = new QuestionManager(database);
            refreshList();
            // Rows that are not valid questions are not in the list, so the administrator should know they exist
            int skippedRows = database.getSkippedRowCount();
            if (skippedRows > 0) {
                mainWindow.showErrorMessage("Rows of the question database that are not valid questions, " + skippedRows
                        + ". They are not shown here and they are never used in a game.");
            }
            mainWindow.showQuestionManagementScreen();
        } catch (IllegalStateException databaseProblem) {
            mainWindow.showErrorMessage(databaseProblem.getMessage());
        }
    }

    private void refreshList() {
        questionPanel.showQuestions(questionManager.getAllQuestions());
    }

    private void addQuestion() {
        QuestionFormDialog form = mainWindow.createQuestionForm(null);
        // The window opens again after a problem, until the question is saved or the window is cancelled
        while (form.askToSave()) {
            try {
                Question added = questionManager.addQuestion(form.getQuestionText(), form.getAnswers(),
                        form.getCorrectAnswerIndex(), form.getLevel());
                refreshList();
                mainWindow.showInformationMessage("Question " + added.getId() + " was added. It counts from the next game.");
                return;
            } catch (IllegalArgumentException | IllegalStateException problem) {
                mainWindow.showErrorMessage(problem.getMessage());
            }
        }
    }

    private void editChosenQuestion() {
        Question chosen = findChosenQuestion();
        if (chosen == null) {
            return;
        }
        QuestionFormDialog form = mainWindow.createQuestionForm(chosen);
        while (form.askToSave()) {
            try {
                questionManager.updateQuestion(chosen.getId(), form.getQuestionText(), form.getAnswers(),
                        form.getCorrectAnswerIndex(), form.getLevel());
                refreshList();
                mainWindow.showInformationMessage("Question " + chosen.getId() + " was saved. It counts from the next game.");
                return;
            } catch (IllegalArgumentException | IllegalStateException problem) {
                mainWindow.showErrorMessage(problem.getMessage());
            }
        }
    }

    private void deleteChosenQuestion() {
        Question chosen = findChosenQuestion();
        if (chosen == null) {
            return;
        }
        boolean sure = mainWindow.askForConfirmation("Delete the question?",
                "Delete question " + chosen.getId() + "? A deleted question cannot be brought back.");
        if (!sure) {
            return;
        }
        try {
            questionManager.deleteQuestion(chosen.getId());
            refreshList();
        } catch (IllegalArgumentException | IllegalStateException problem) {
            // For example the bank would have fewer than 30 questions
            mainWindow.showErrorMessage(problem.getMessage());
        }
    }

    // The question chosen in the table, or null with a message when no row is chosen
    private Question findChosenQuestion() {
        int chosenId = questionPanel.getSelectedQuestionId();
        if (chosenId < 0) {
            mainWindow.showInformationMessage("Please choose a question in the table first.");
            return null;
        }
        for (Question question : questionManager.getAllQuestions()) {
            if (question.getId() == chosenId) {
                return question;
            }
        }
        mainWindow.showErrorMessage("Question " + chosenId + " is not in the bank any more.");
        refreshList();
        return null;
    }
}