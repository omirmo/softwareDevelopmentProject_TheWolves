package Controller;

import Model.AppSettings;
import View.MainWindow;
import View.SettingsContext;
import View.SettingsDialog;

/**
 * Opens the settings window from the main menu and from the game screen.
 *
 * It also gives every tab of the window what it may use, see SettingsContext. When a tab needs
 * every screen made again, for example after a new language was chosen, the controller closes
 * the window and asks the application to make the screens again, see LudoApplication.
 */
public class SettingsController {

    private final MainWindow mainWindow;
    // Makes a new main window with all its screens in place of this one
    private final Runnable rebuildScreens;
    // The settings window that is open right now, or null
    private SettingsDialog openDialog;

    public SettingsController(MainWindow mainWindow, Runnable rebuildScreens) {
        this.mainWindow = mainWindow;
        this.rebuildScreens = rebuildScreens;
        mainWindow.getMainMenuPanel().addSettingsListener(event -> openSettings(false));
        mainWindow.getGamePanel().addSettingsListener(event -> openSettings(true));
    }

    /**
     * Opens the settings window and waits until the player closes it.
     */
    public void openSettings(boolean gameRunning) {
        openDialog = new SettingsDialog(mainWindow, createContext(gameRunning));
        openDialog.setVisible(true);
        openDialog = null;
    }

    private SettingsContext createContext(boolean gameRunning) {
        return new SettingsContext() {
            @Override
            public AppSettings getSettings() {
                return AppSettings.shared();
            }

            @Override
            public boolean isGameRunning() {
                return gameRunning;
            }

            @Override
            public void rebuildScreens() {
                // A running game would be lost, so the tabs never ask for it during a game
                if (gameRunning) {
                    throw new IllegalStateException("The screens cannot be made again during a game.");
                }
                if (openDialog != null) {
                    openDialog.dispose();
                }
                rebuildScreens.run();
            }
        };
    }
}
