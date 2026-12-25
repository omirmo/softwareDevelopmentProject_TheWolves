package Controller;

import Model.AppSettings;
import Model.DataFolder;
import Model.QuestionDatabase;
import View.MainWindow;
import View.SettingsDialog;
import View.TextDirection;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.io.File;
import java.util.Random;

/**
 * The entry point of the application. Running the JAR starts here.
 *
 * Its job is to create the window, the controllers and the source of random numbers,
 * and to connect them. At the start it also makes sure the data folder exists and opens the
 * question database once, so a damaged file is reported right away. It sits in the Controller package because connecting the Model and
 * the View is the job of a controller. Keeping all of this wiring in one place makes it easy
 * to see how the three parts fit together.
 *
 * Some choices of the settings window, like the language, need every screen made again. Then the
 * application makes a new window with new screens and controllers in place of the old one.
 */
public final class LudoApplication {

    // The window that is open right now. It changes when the screens are made again.
    private static MainWindow currentWindow;

    // Nobody should create an object of this class, it only has the static main method
    private LudoApplication() {
    }

    public static void main(String[] args) {
        // Swing is not thread safe, so every GUI object must be created on the Swing event thread
        SwingUtilities.invokeLater(LudoApplication::startApplication);
    }

    private static void startApplication() {
        useSystemLookAndFeel();
        // The saved choices of the player, like the language, are used before any screen is made
        SettingsDialog.applySavedSettings(AppSettings.shared());
        openWindow(null, false);

        // An error that nobody expected shows a message and the game keeps running, see REL 1 in our SRS
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> showUnexpectedError(currentWindow, error));
        if (checkDataFolder(currentWindow)) {
            checkQuestionDatabase();
        }
    }

    // Makes the window with all its screens and controllers. When there is an old window, the new
    // one takes its place and size, the old one closes, and the settings window can open again.
    private static void openWindow(MainWindow oldWindow, boolean openSettingsAgain) {
        // One random source for the whole game. The tests use their own fake one instead.
        Random random = new Random();
        MainWindow mainWindow = new MainWindow("Ludo by Team Wolf");

        // The game controller is created first because the setup controller hands new games to it
        GameController gameController = new GameController(mainWindow);
        new GameSetupController(mainWindow, gameController, random);
        new MainMenuController(mainWindow);
        new HistoryController(mainWindow);
        QuestionManagementController questionManagementController = new QuestionManagementController(mainWindow);
        new AdminController(mainWindow, questionManagementController);
        SettingsController settingsController = new SettingsController(mainWindow,
                () -> openWindow(mainWindow, true));

        if (oldWindow != null) {
            mainWindow.setBounds(oldWindow.getBounds());
            mainWindow.setExtendedState(oldWindow.getExtendedState());
            oldWindow.dispose();
        }
        currentWindow = mainWindow;
        mainWindow.setVisible(true);
        if (openSettingsAgain) {
            // Opened a moment later, so the new window is fully shown first
            SwingUtilities.invokeLater(() -> settingsController.openSettings(false));
        }
    }

    // The question database and the history are saved in the data folder, so we make sure it exists
    // right at the start. When it cannot be created the player still sees the menu and a clear message.
    // Returns true when the folder is ready.
    private static boolean checkDataFolder(MainWindow mainWindow) {
        try {
            DataFolder.getFolder();
            return true;
        } catch (IllegalStateException noFolder) {
            mainWindow.showErrorMessage(noFolder.getMessage());
            return false;
        }
    }

    // Opens the question database once at the start. A broken file, or a file that another program
    // changed, is replaced by a new database. Then the administrator password is the default one again,
    // so the user must hear about it right away and not find out by chance. The same is true for a file
    // that breaks later while the game runs, so every replaced file is reported, see AVL 3.
    private static void checkQuestionDatabase() {
        QuestionDatabase.whenFileIsReplaced(keptCopy -> showReplacedDatabase(currentWindow, keptCopy));
        try {
            QuestionDatabase.openDefault();
        } catch (IllegalStateException databaseProblem) {
            currentWindow.showErrorMessage(databaseProblem.getMessage());
        }
    }

    // Tells the user that a new question database was started and where the old file is
    private static void showReplacedDatabase(MainWindow mainWindow, File keptCopy) {
        mainWindow.showInformationMessage("The question database was damaged or changed by another program, so the "
                + "game started a new one with the questions of the game. The administrator password is the default "
                + "password again. The old file was kept as " + keptCopy.getName() + ".");
    }

    // Shows the message of an unexpected error instead of letting the window freeze or close
    private static void showUnexpectedError(MainWindow mainWindow, Throwable error) {
        String message = error.getMessage();
        if (message == null || message.isBlank()) {
            message = error.getClass().getSimpleName();
        }
        String text = "Something went wrong, but the game is still running. " + message;
        if (SwingUtilities.isEventDispatchThread()) {
            mainWindow.showErrorMessage(text);
        } else {
            SwingUtilities.invokeLater(() -> mainWindow.showErrorMessage(text));
        }
    }

    // The system look makes the buttons look like normal Windows buttons.
    // If it is not available we simply keep the default look of Java, the game works the same.
    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
            // Keeping the default look is fine
        }
        // Labels and popups keep an English sentence with a Hebrew nickname in the right order
        TextDirection.useLeftToRightInLabels();
    }
}
