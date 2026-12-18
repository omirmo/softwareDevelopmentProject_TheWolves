package Controller;

import Model.AdminAccount;
import Model.LoginResult;
import Model.QuestionDatabase;
import View.MainWindow;

/**
 * Lets only the administrator into the question management, see FR MENU 3 and FR ADMIN 1.
 *
 * The Question Management button of the menu first opens the login window. The password is
 * checked by the AdminAccount of the model, and this controller shows what happened.
 * Leaving the question management logs the administrator out, so the next visit asks for the
 * password again, see FR ADMIN 8.
 */
public class AdminController {

    private final MainWindow mainWindow;
    // Opens the list of questions after a right password
    private final QuestionManagementController questionManagementController;
    // Created at the first login, so a problem with the database never stops the game from starting
    private AdminAccount adminAccount;

    public AdminController(MainWindow mainWindow, QuestionManagementController questionManagementController) {
        this.mainWindow = mainWindow;
        this.questionManagementController = questionManagementController;
        mainWindow.getMainMenuPanel().addQuestionManagementListener(event -> logInAndOpenQuestionManagement());
        mainWindow.getQuestionManagementPanel().addBackListener(event -> logOut());
    }

    private void logInAndOpenQuestionManagement() {
        AdminAccount account = getAdminAccount();
        if (account == null) {
            return;
        }
        String password = mainWindow.askAdminPassword();
        // Cancel in the login window simply keeps the menu
        if (password == null) {
            return;
        }
        long now = System.currentTimeMillis();
        LoginResult result;
        try {
            result = account.tryLogin(password, now);
        } catch (IllegalStateException databaseProblem) {
            // The database could not save the login, for example a file that was replaced or is read only.
            // The account is read again on the next try, so it never works with an old file.
            adminAccount = null;
            mainWindow.showErrorMessage(databaseProblem.getMessage());
            return;
        }
        if (result == LoginResult.LOCKED) {
            mainWindow.showErrorMessage("Too many wrong passwords. Please try again in "
                    + seconds(account.getSecondsLeftInLock(now)) + ".");
        } else if (result == LoginResult.WRONG_PASSWORD) {
            // The message tells nothing about the real password, see FR ADMIN 9
            String message = "Wrong password.";
            if (account.isLocked(now)) {
                message = message + " That was the third wrong password, the login is locked for "
                        + seconds(account.getSecondsLeftInLock(now)) + ".";
            }
            mainWindow.showErrorMessage(message);
        } else if (result == LoginResult.MUST_CHANGE_PASSWORD) {
            if (chooseNewPassword(account)) {
                questionManagementController.open();
            }
        } else {
            questionManagementController.open();
        }
    }

    // The number with the word second or seconds
    private static String seconds(long count) {
        return count + (count == 1 ? " second" : " seconds");
    }

    // Asks for a new password until the model accepts one or the administrator cancels.
    // Returns true when a new password was saved.
    private boolean chooseNewPassword(AdminAccount account) {
        while (true) {
            String newPassword = mainWindow.askNewAdminPassword();
            if (newPassword == null) {
                mainWindow.showInformationMessage("The password was not changed, so the question management stays closed.");
                return false;
            }
            try {
                account.changePassword(newPassword);
                mainWindow.showInformationMessage("The new password was saved. Please use it from now on.");
                return true;
            } catch (IllegalArgumentException brokenRule) {
                // The model explains which rule the password broke, and the window opens again
                mainWindow.showErrorMessage(brokenRule.getMessage());
            } catch (IllegalStateException databaseProblem) {
                mainWindow.showErrorMessage(databaseProblem.getMessage());
                return false;
            }
        }
    }

    // The account is read from the question database the first time it is needed
    private AdminAccount getAdminAccount() {
        if (adminAccount == null) {
            try {
                adminAccount = new AdminAccount(QuestionDatabase.openDefault());
            } catch (IllegalStateException databaseProblem) {
                mainWindow.showErrorMessage(databaseProblem.getMessage());
                return null;
            }
        }
        return adminAccount;
    }

    // Going back to the menu ends the visit, the next visit needs the password again
    private void logOut() {
        mainWindow.showMainMenuScreen();
    }
}
