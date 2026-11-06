package Controller;

import View.MainWindow;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * The entry point of the application. Running the JAR starts here.
 *
 * Its only job is to create the window and, in the next commits, the controllers, and to
 * connect them. It sits in the Controller package because connecting the Model and the
 * View is the job of a controller.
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
        MainWindow mainWindow = new MainWindow("Ludo by Team Wolf");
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
