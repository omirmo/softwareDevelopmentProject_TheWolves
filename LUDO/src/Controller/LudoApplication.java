package Controller;

import Model.DataFolder;
import View.MainWindow;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.Random;

/**
 * The entry point of the application. Running the JAR starts here.
 *
 * Its only job is to create the window, the controllers and the source of random numbers,
 * and to connect them. It sits in the Controller package because connecting the Model and
 * the View is the job of a controller. Keeping all of this wiring in one place makes it easy
 * to see how the three parts fit together.
 */
public final class LudoApplication {

    // Nobody should create an object of this class, it only has the static main method
    private LudoApplication() {
    }

    public static void main(String[] args) {
        // Swing is not thread safe, so every GUI object must be created on the Swing event thread
        SwingUtilities.invokeLater(LudoApplication::startApplication);
    }

    private static void startApplication() {
        useSystemLookAndFeel();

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

        mainWindow.setVisible(true);

        // An error that nobody expected shows a message and the game keeps running, see REL 1 in our SRS
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> showUnexpectedError(mainWindow, error));
        checkDataFolder(mainWindow);
    }

    // The question database and the history are saved in the data folder, so we make sure it exists
    // right at the start. When it cannot be created the player still sees the menu and a clear message.
    private static void checkDataFolder(MainWindow mainWindow) {
        try {
            DataFolder.getFolder();
        } catch (IllegalStateException noFolder) {
            mainWindow.showErrorMessage(noFolder.getMessage());
        }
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
    }
}
