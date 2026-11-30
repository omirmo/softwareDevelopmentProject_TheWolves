package Controller;

import Model.GamePiece;
import Model.GameSession;
import Model.Question;
import Model.TurnPhase;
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
        // The game screen is an observer of the game, it writes every event into the message list
        newGame.addGameEventListener(gamePanel);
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
        // The game sends its own events to the screen, so we only show the errors here
        try {
            currentGame.rollDice();
        } catch (IllegalStateException wrongMoment) {
            gamePanel.showMessage(wrongMoment.getMessage());
        }
        refreshGameScreen();
    }

    private void moveChosenPiece(GamePiece chosenPiece) {
        if (currentGame == null) {
            return;
        }
        try {
            // During the surprise E2 the click chooses a piece of another player
            if (currentGame.getTurnPhase() == TurnPhase.WAITING_FOR_OPPONENT_PIECE) {
                currentGame.chooseOpponentPiece(chosenPiece);
            } else {
                currentGame.movePiece(chosenPiece);
            }
        } catch (IllegalArgumentException | IllegalStateException wrongChoice) {
            // The model already made sure nothing changed, so we only explain why
            gamePanel.showMessage(wrongChoice.getMessage());
        }
        refreshGameScreen();
        askWaitingQuestions();
    }

    // While the game waits for an answer we open the question window. An answer can move the
    // piece onto the next question square, so we keep asking until no question waits.
    private void askWaitingQuestions() {
        while (currentGame != null && currentGame.getTurnPhase() == TurnPhase.WAITING_FOR_ANSWER) {
            Question question = currentGame.getPendingQuestion();
            int chosenAnswer = mainWindow.askQuestion(currentGame.getCurrentPlayer().getNickname(), question);
            boolean correct = currentGame.answerQuestion(chosenAnswer);
            // The SRS asks to show if the answer was correct and what the correct answer is, see FR QST 4
            if (correct) {
                mainWindow.showInformationMessage("Correct answer.");
            } else {
                mainWindow.showInformationMessage("Wrong answer. The correct answer is " + question.getCorrectOption() + ".");
            }
            refreshGameScreen();
        }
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
