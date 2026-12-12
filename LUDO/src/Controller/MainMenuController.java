package Controller;

import View.MainMenuPanel;
import View.MainWindow;

/**
 * Handles moving between the screens that are not the game itself.
 *
 * That means the four buttons of the main menu and the Back buttons of the setup screen
 * and of the two placeholder screens. Every screen except a running game can go back to
 * the main menu, as FR MENU 2 asks.
 */
public class MainMenuController {

    public MainMenuController(MainWindow mainWindow) {
        // The controller attaches itself to the buttons of the view. The view never calls the
        // controller directly, which keeps the dependency going in one direction only.
        MainMenuPanel mainMenuPanel = mainWindow.getMainMenuPanel();
        mainMenuPanel.addNewGameListener(event -> mainWindow.showGameSetupScreen());
        mainMenuPanel.addGameHistoryListener(event -> mainWindow.showGameHistoryScreen());
        mainMenuPanel.addQuestionManagementListener(event -> mainWindow.showQuestionManagementScreen());
        mainMenuPanel.addExitListener(event -> mainWindow.closeWindow());

        mainWindow.getGameSetupPanel().addBackListener(event -> mainWindow.showMainMenuScreen());
        // The results screen leads to a new game with the same setup or back to the menu
        mainWindow.getResultsPanel().addNewGameListener(event -> mainWindow.showGameSetupScreen());
        mainWindow.getResultsPanel().addMainMenuListener(event -> mainWindow.showMainMenuScreen());
        mainWindow.getGameHistoryPanel().addBackListener(event -> mainWindow.showMainMenuScreen());
        mainWindow.getQuestionManagementPanel().addBackListener(event -> mainWindow.showMainMenuScreen());
    }
}
