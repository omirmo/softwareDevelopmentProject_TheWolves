package Controller;

import Model.GameHistory;
import Model.GameRecord;
import View.GameHistoryPanel;
import View.MainWindow;

import java.util.List;

/**
 * Opens the game history screen S6 with the games saved in the history file.
 *
 * The history can be opened from the main menu and from the results screen of a finished game.
 * The file is read again every time, so the newest game is always in the list.
 */
public class HistoryController {

    private final MainWindow mainWindow;
    private final GameHistoryPanel historyPanel;

    public HistoryController(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.historyPanel = mainWindow.getGameHistoryPanel();
        mainWindow.getMainMenuPanel().addGameHistoryListener(event -> openHistory());
        mainWindow.getResultsPanel().addGameHistoryListener(event -> openHistory());
    }

    private void openHistory() {
        try {
            GameHistory history = GameHistory.openDefault();
            List<GameRecord> games = history.loadGames();
            historyPanel.showGames(games, history.getSkippedRowCount());
            mainWindow.showGameHistoryScreen();
        } catch (IllegalStateException readProblem) {
            mainWindow.showErrorMessage(readProblem.getMessage());
        }
    }
}
