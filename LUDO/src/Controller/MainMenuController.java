package Controller;

import View.MainMenuPanel;
import View.MainWindow;

/**
 * Handles moving between the screens that are not the game itself.
 *
 * That means the buttons of the main menu and the Back buttons of the other screens.
 * The Question Management button belongs to the AdminController, because it needs a login first,
 * and the Game History button belongs to the HistoryController, because it reads the history file.
 * Every screen except a running game can go back to the main menu, as FR MENU 2 asks.
 */
public class MainMenuController {

    public MainMenuController(MainWindow mainWindow) {
        // The controller attaches itself to the buttons of the view. The view never calls the
        // controller directly, which keeps the dependency going in one direction only.
        MainMenuPanel mainMenuPanel = mainWindow.getMainMenuPanel();
        mainMenuPanel.addNewGameListener(event -> mainWindow.showGameSetupScreen());
        // The rules of the game are on their own screen. They open from the menu and from a running game,
        // and the Back button leads to the place they were opened from.
        mainMenuPanel.addHowToPlayListener(event -> mainWindow.showHowToPlayScreen());
        mainWindow.getGamePanel().addRulesListener(event -> mainWindow.showHowToPlayScreen());
        mainWindow.getHowToPlayPanel().addBackListener(event -> mainWindow.closeHowToPlayScreen());
        mainMenuPanel.addExitListener(event -> mainWindow.closeWindow());

        mainWindow.getGameSetupPanel().addBackListener(event -> mainWindow.showMainMenuScreen());
        // The results screen leads to a new game with the same setup or back to the menu
        mainWindow.getResultsPanel().addNewGameListener(event -> mainWindow.showGameSetupScreen());
        mainWindow.getResultsPanel().addMainMenuListener(event -> mainWindow.showMainMenuScreen());
        mainWindow.getGameHistoryPanel().addBackListener(event -> mainWindow.showMainMenuScreen());
    }
}
