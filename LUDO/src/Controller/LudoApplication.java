package Controller;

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

        mainWindow.setVisible(true);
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
