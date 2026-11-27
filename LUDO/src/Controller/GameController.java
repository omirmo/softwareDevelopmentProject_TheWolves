package Controller;

import Model.DiceRollResult;
import Model.GamePiece;
import Model.GameSession;
import Model.MoveResult;
import Model.Player;
import View.GamePanel;
import View.MainWindow;

import javax.swing.Timer;

/**
 * Runs the game screen while a game is being played.
 *
 * When the player rolls or clicks a piece, this controller asks the model to do it, then
 * tells the game screen to show the new state. The controller makes no game decisions.
 * If the model refuses an action, its message is shown to the players and nothing changes.
 *
 * A Swing timer updates the game time on the screen once every second.
 */
public class GameController {

    private static final int CLOCK_REFRESH_MILLIS = 1000;

    private final MainWindow mainWindow;
    private final GamePanel gamePanel;
    private final Timer clockTimer;
    // Null while no game is running, for example while the main menu is shown
    private GameSession currentGame;

    public GameController(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        this.gamePanel = mainWindow.getGamePanel();
        this.clockTimer = new Timer(CLOCK_REFRESH_MILLIS, event -> refreshClock());

        gamePanel.addRollDiceListener(event -> rollDiceForCurrentPlayer());
        gamePanel.addExitGameListener(event -> askToLeaveGame());
        gamePanel.getBoardPanel().addPieceClickListener(this::moveChosenPiece);
    }

    /**
     * Takes over a game that the setup controller just created and shows the game screen.
     */
    public void startGame(GameSession newGame) {
        currentGame = newGame;
        gamePanel.clearForNewGame();
        gamePanel.showMessage("The game started. " + newGame.getFirstPlayer().getNickname()
                + " was chosen at random to play first.");
        refreshGameScreen();
        clockTimer.start();
        mainWindow.showGameScreen();
    }

    private void rollDiceForCurrentPlayer() {
        // The button is only on the game screen, but we check anyway to be safe
        if (currentGame == null) {
            return;
        }
        // We remember who rolled, because the turn may pass to the next player during the roll
        Player rollingPlayer = currentGame.getCurrentPlayer();
        try {
            DiceRollResult roll = currentGame.rollDice();
            if (currentGame.getLegalPieces().isEmpty()) {
                gamePanel.showMessage(rollingPlayer.getNickname() + " rolled " + roll.getStepDiceValue()
                        + " and no piece can move. The turn passes to " + currentGame.getCurrentPlayer().getNickname() + ".");
            } else {
                gamePanel.showMessage(rollingPlayer.getNickname() + " rolled " + roll.getStepDiceValue()
                        + ". Click one of the pieces with a black ring.");
            }
        } catch (IllegalStateException wrongMoment) {
            gamePanel.showMessage(wrongMoment.getMessage());
        }
        refreshGameScreen();
    }

    private void moveChosenPiece(GamePiece chosenPiece) {
        if (currentGame == null) {
            return;
        }
        Player movingPlayer = currentGame.getCurrentPlayer();
        try {
            MoveResult result = currentGame.movePiece(chosenPiece);
            gamePanel.showMessage(movingPlayer.getNickname() + " moved " + chosenPiece + "." + describeMove(result)
                    + " Now it is the turn of " + currentGame.getCurrentPlayer().getNickname() + ".");
        } catch (IllegalArgumentException | IllegalStateException wrongChoice) {
            // The model already made sure nothing changed, so we only explain why
            gamePanel.showMessage(wrongChoice.getMessage());
        }
        refreshGameScreen();
    }

    // Adds what happened on the way, so the players see captures and blocks
    private static String describeMove(MoveResult result) {
        String text = "";
        if (result.stoppedBeforeBlock()) {
            text += " A block stopped it early.";
        }
        if (result.capturedAPiece()) {
            text += " It captured " + result.getCapturedPiece() + ", which goes back to its castle.";
        }
        if (result.reachedFinish()) {
            text += " It reached the finish.";
        }
        return text;
    }

    private void refreshGameScreen() {
        gamePanel.showGameState(currentGame);
        refreshClock();
    }

    private void refreshClock() {
        if (currentGame != null) {
            gamePanel.showClock(currentGame.getElapsedTimeText());
        }
    }

    // The SRS warns that an unfinished game is not saved, so we ask before leaving
    private void askToLeaveGame() {
        boolean leave = mainWindow.askForConfirmation("Leave the game?",
                "The game is not finished. Unfinished games are not saved in the history.");
        if (leave) {
            clockTimer.stop();
            currentGame = null;
            mainWindow.showMainMenuScreen();
        }
    }
}