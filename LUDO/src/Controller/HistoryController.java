package Controller;

import Model.GameHistory;
import Model.GameRecord;
import Model.GameStats;
import View.GameHistoryPanel;
import View.MainWindow;

import java.util.List;

/**
 * Opens the game history screen S6 with the games saved in the history file.
 *
 * The history can be opened from the main menu and from the results screen of a finished game.
 * The file is read again every time, so the newest game is always in the list.
 * The statistics tab is counted again from the same games, so it always agrees with the table.
 */
public class HistoryController {

    private final MainWindow mainWindow;
    private final GameHistoryPanel historyPanel;
    // The games that are shown now, kept for the summary of a chosen nickname
    private List<GameRecord> shownGames = List.of();

    public HistoryController(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.historyPanel = mainWindow.getGameHistoryPanel();
        mainWindow.getMainMenuPanel().addGameHistoryListener(event -> openHistory());
        mainWindow.getResultsPanel().addGameHistoryListener(event -> openHistory());
        historyPanel.addNicknameChoiceListener(event -> showChosenPlayer());
    }

    private void openHistory() {
        try {
            GameHistory history = GameHistory.openDefault();
            List<GameRecord> games = history.loadGames();
            shownGames = games;
            historyPanel.showGames(games, history.getSkippedRowCount());
            historyPanel.showNicknames(GameHistory.findNicknames(games));
            historyPanel.showStatistics(GameStats.of(games));
            mainWindow.showGameHistoryScreen();
        } catch (IllegalStateException readProblem) {
            mainWindow.showErrorMessage(readProblem.getMessage());
        }
    }

    // The list of nicknames changed, so the summary of the chosen nickname is shown
    private void showChosenPlayer() {
        String nickname = historyPanel.getChosenNickname();
        if (nickname != null) {
            historyPanel.showSummary(GameHistory.summarize(shownGames, nickname));
        }
    }
}
