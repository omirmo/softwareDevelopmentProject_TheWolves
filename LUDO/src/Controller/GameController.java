package Controller;

import Model.GameEvent;
import Model.GameEventListener;
import Model.GameEventType;
import Model.GameHistory;
import Model.GameRecord;
import Model.GamePiece;
import Model.GameSession;
import Model.Player;
import Model.Question;
import Model.Texts;
import Model.TurnPhase;
import View.BoardOptions;
import View.EffectPlayer;
import View.GamePanel;
import View.GameSounds;
import View.MainWindow;
import View.SoundPlayer;
import javax.swing.Timer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs the game screen while a game is being played.
 *
 * When the player rolls or clicks a piece, this controller asks the model to do it, then
 * tells the game screen to show the new state. The controller makes no game decisions.
 * If the model refuses an action, its message is shown to the players and nothing changes.
 *
 * A Swing timer updates the game time on the screen once every second.
 *
 * The controller is also an observer of the game. Events the players must not miss, like a
 * surprise, are kept while the game works and then shown one by one in a popup, each one
 * before the next input, see FR UI 6 and FR SURP 8.
 */
public class GameController implements GameEventListener {

    private static final int CLOCK_REFRESH_MILLIS = 1000;

    private final MainWindow mainWindow;
    private final GamePanel gamePanel;
    private final Timer clockTimer;
    // Plays a sound for the events of the game and for every answer
    private final GameSounds gameSounds;
    // Null while no game is running, for example while the main menu is shown
    private GameSession currentGame;
    // Messages that wait to be shown in a popup, in the order the events happened
    private final List<String> popupMessages = new ArrayList<>();
    // Events whose sound waits until the pieces stand still
    private final List<GameEvent> waitingSoundEvents = new ArrayList<>();
    // The game time when the game ended. It stays null while the game is still running.
    private String finalGameTime;
    // True once the finished game is in the history, so it is never saved twice
    private boolean gameSaved;
    // True once the results screen of the finished game was opened
    private boolean resultsShown;

    public GameController(MainWindow mainWindow) {
        this(mainWindow, SoundPlayer.shared());
    }

    // The tests give a player that only writes down the sounds
    GameController(MainWindow mainWindow, EffectPlayer effectPlayer) {
        this.mainWindow = mainWindow;
        this.gameSounds = new GameSounds(effectPlayer);
        this.gamePanel = mainWindow.getGamePanel();
        this.clockTimer = new Timer(CLOCK_REFRESH_MILLIS, event -> refreshClock());

        gamePanel.addRollDiceListener(event -> rollDiceForCurrentPlayer());
        gamePanel.addExitGameListener(event -> askToLeaveGame());
        gamePanel.getBoardPanel().addPieceClickListener(this::moveChosenPiece);
        gamePanel.getBoardPanel().addPieceHoverListener(this::previewLanding);
        gamePanel.getBoardPanel().setStepListener(gameSounds::playStep);
        gamePanel.addPieceKeyListener(this::choosePieceByNumber);
        // The X of the window waits for the end of a movement too, like the Exit game button
        mainWindow.setCloseRequest(() -> gamePanel.whenStill(this::askToCloseWindow));
    }

    // The X of the window during a game asks the same question as the Exit game button.
    // When the players choose to stay, the window stays open.
    private void askToCloseWindow() {
        if (currentGame != null && !currentGame.isGameOver()) {
            askToLeaveGame();
            if (currentGame != null) {
                return;
            }
        }
        mainWindow.closeWindow();
    }

    /**
     * Takes over a game that the setup controller just created and shows the game screen.
     */
    public void startGame(GameSession newGame) {
        currentGame = newGame;
        gamePanel.clearForNewGame();
        // The game screen is an observer of the game, it writes every event into the message list
        newGame.addGameEventListener(gamePanel);
        newGame.addGameEventListener(this);
        newGame.addGameEventListener(this::playOrKeepSound);
        popupMessages.clear();
        waitingSoundEvents.clear();
        finalGameTime = null;
        gameSaved = false;
        resultsShown = false;
        gamePanel.showMessage(Texts.get("ctl.started", newGame.getFirstPlayer().getNickname()));
        refreshGameScreen();
        clockTimer.start();
        mainWindow.showGameScreen();
    }

    private void rollDiceForCurrentPlayer() {
        // The button is only on the game screen, but we check anyway to be safe
        if (currentGame == null || gamePanel.isBusy()) {
            return;
        }
        Player roller = currentGame.getCurrentPlayer();
        // The game sends its own events to the screen, so we only show the errors here
        try {
            currentGame.rollDice();
        } catch (IllegalStateException wrongMoment) {
            gamePanel.showWarning(wrongMoment.getMessage());
        }
        showMovementAndGoOn(roller);
    }

    private void moveChosenPiece(GamePiece chosenPiece) {
        // While the dice or a piece still move, the turn is not over and a click does nothing
        if (currentGame == null || gamePanel.isBusy()) {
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
            gamePanel.showWarning(wrongChoice.getMessage());
        }
        showMovementAndGoOn(null);
    }

    // The model finishes an action at once, and a roll without a move even passes the turn at once. The
    // players still have to see it happen. So first only the dice and the pieces move, and the name, the
    // avatar, the messages and the popups wait until everything stands still. Only then the turn ends on
    // the screen. The roller is the player who rolled, or null when the action was not a roll.
    private void showMovementAndGoOn(Player roller) {
        gamePanel.showMovement(currentGame);
        gamePanel.whenStill(() -> finishAction(roller));
    }

    private void finishAction(Player roller) {
        // The players may have left the game while the pieces still moved
        if (currentGame == null) {
            return;
        }
        playWaitingSounds();
        refreshGameScreen();
        showWaitingPopups();
        // When the roll had no move the turn already passed, so the button rests for a moment
        // and a double click does not roll for the next player too
        if (roller != null && !currentGame.isGameOver() && currentGame.getCurrentPlayer() != roller) {
            gamePanel.restRollButton();
        }
        if (currentGame.getTurnPhase() == TurnPhase.WAITING_FOR_ANSWER) {
            // The answer is a new action, and it goes on by itself when its own movement is over
            askWaitingQuestion();
            return;
        }
        finishGameIfOver();
    }

    // A key from 1 to 4 chooses that piece of the current player, the same as a click on it, so the
    // question, the sounds and the walk all happen too. It works only while the game waits for a piece.
    private void choosePieceByNumber(int pieceNumber) {
        if (currentGame == null || currentGame.getTurnPhase() != TurnPhase.WAITING_FOR_PIECE_CHOICE) {
            return;
        }
        for (GamePiece piece : currentGame.getCurrentPlayer().getPieces()) {
            if (piece.getPieceNumber() == pieceNumber) {
                moveChosenPiece(piece);
                return;
            }
        }
    }

    // The mouse points at a piece. The game says where that piece would land with the roll, and the
    // board glows that square. A piece that cannot move, or no piece at all, removes the glow.
    private void previewLanding(GamePiece pointedPiece) {
        if (currentGame == null || pointedPiece == null || gamePanel.isBusy()) {
            gamePanel.getBoardPanel().clearLandingPreview();
            return;
        }
        gamePanel.getBoardPanel().showLandingPreview(pointedPiece, currentGame.getLandingPositionOf(pointedPiece));
    }

    /**
     * Called by the game for every event. A popup cannot open in the middle of a move, so we
     * only remember the message here and show it when the game finished its work.
     */
    @Override
    public void onGameEvent(GameEvent event) {
        GameEventType type = event.getType();
        boolean mustNotBeMissed = type == GameEventType.SURPRISE_DRAWN || type == GameEventType.CHOOSE_OPPONENT_PIECE
                || type == GameEventType.BONUS_ROLL || type == GameEventType.TURN_SKIPPED
                || type == GameEventType.THIRD_SIX_CANCELLED || type == GameEventType.PLAYER_FINISHED
                || type == GameEventType.GAME_OVER;
        // At the end the clock stops and we keep the final time for the history
        if (type == GameEventType.GAME_OVER) {
            clockTimer.stop();
            finalGameTime = currentGame.getElapsedTimeText();
        }
        if (mustNotBeMissed) {
            popupMessages.add(event.getMessage());
        }
    }

    // The sound of the dice starts together with the throw. A piece that jumps is heard on every square,
    // see playStep, so its event needs a sound only when the animations are off. Every other sound, like
    // a capture or a surprise, tells what happened at the end of the movement, so it waits for the end.
    private void playOrKeepSound(GameEvent event) {
        if (event.getType() == GameEventType.PIECE_MOVED) {
            if (!BoardOptions.isAnimations()) {
                gameSounds.onGameEvent(event);
            }
        } else if (event.getType() == GameEventType.DICE_ROLLED) {
            gameSounds.onGameEvent(event);
        } else {
            waitingSoundEvents.add(event);
        }
    }

    private void playWaitingSounds() {
        for (GameEvent event : waitingSoundEvents) {
            gameSounds.onGameEvent(event);
        }
        waitingSoundEvents.clear();
    }

    // Each popup waits for OK, so every message is read before the next one and before the next click
    private void showWaitingPopups() {
        while (!popupMessages.isEmpty()) {
            mainWindow.showInformationMessage(popupMessages.remove(0));
        }
    }

    // While the game waits for an answer we open the question window. An answer can move the piece, and
    // it can land on the next question square. So after the answer the movement is shown like after every
    // other action, and at its end the next question opens if there is one.
    private void askWaitingQuestion() {
        Question question = currentGame.getPendingQuestion();
        int chosenAnswer = mainWindow.askQuestion(currentGame.getCurrentPlayer().getNickname(), question);
        boolean correct = currentGame.answerQuestion(chosenAnswer);
        gameSounds.playAnswer(correct);
        // The SRS asks to show if the answer was correct and what the correct answer is, see FR QST 4
        if (correct) {
            mainWindow.showInformationMessage(Texts.get("ctl.correct"));
        } else {
            mainWindow.showInformationMessage(Texts.get("ctl.wrong", question.getCorrectOption()));
        }
        showMovementAndGoOn(null);
    }

    private void refreshGameScreen() {
        gamePanel.showGameState(currentGame);
        refreshClock();
    }

    private void refreshClock() {
        if (finalGameTime != null) {
            gamePanel.showClock(finalGameTime);
        } else if (currentGame != null) {
            gamePanel.showClock(currentGame.getElapsedTimeText());
        }
    }

    // When the game is over and the players read every popup, the game is saved and the results
    // screen S5 opens, see FR END 3. This happens only once for every game.
    private void finishGameIfOver() {
        if (currentGame == null || !currentGame.isGameOver() || resultsShown) {
            return;
        }
        saveFinishedGame();
        resultsShown = true;
        mainWindow.getResultsPanel().showResults(currentGame.getDifficultyLevel(), finalGameTime,
                currentGame.getRanking());
        mainWindow.showResultsScreen();
    }

    // A finished game is saved once in the history, see FR END 4. When saving fails, for example
    // because the file is open in Excel, the players may try again, see FR END 5. The row is
    // written only when saving works, so trying again never saves the game twice.
    private void saveFinishedGame() {
        if (currentGame == null || !currentGame.isGameOver() || gameSaved) {
            return;
        }
        boolean tryAgain = true;
        while (tryAgain) {
            try {
                GameRecord saved = GameHistory.openDefault().saveFinishedGame(currentGame.getDifficultyLevel(),
                        currentGame.getRanking(), finalGameTime, LocalDateTime.now());
                gameSaved = true;
                tryAgain = false;
                gamePanel.showMessage(Texts.get("ctl.saved", saved.getGameId()));
            } catch (IllegalStateException saveFailed) {
                tryAgain = mainWindow.askForConfirmation(Texts.get("ctl.notSavedTitle"),
                        Texts.get("ctl.tryAgain", saveFailed.getMessage()));
            }
        }
    }

    // Saves a game that the players stopped, with the players who finished first and the others by how
    // far they got. When saving fails the players may try again, like at the end of a game.
    private void saveStoppedGame() {
        boolean tryAgain = true;
        while (tryAgain) {
            try {
                GameHistory.openDefault().saveFinishedGame(currentGame.getDifficultyLevel(), currentGame.getStandingNow(),
                        currentGame.getElapsedTimeText(), LocalDateTime.now());
                tryAgain = false;
            } catch (IllegalStateException saveFailed) {
                tryAgain = mainWindow.askForConfirmation(Texts.get("ctl.notSavedTitle"),
                        Texts.get("ctl.tryAgain", saveFailed.getMessage()));
            }
        }
    }

    // A game that is stopped is saved in the history too, with the places as they are now, as the
    // course staff answered, see FR END 4. We ask before leaving, because the game cannot go on later.
    private void askToLeaveGame() {
        boolean leave = mainWindow.askForConfirmation(Texts.get("ctl.leaveTitle"), Texts.get("ctl.leaveQuestion"));
        if (leave) {
            clockTimer.stop();
            saveStoppedGame();
            currentGame = null;
            mainWindow.showMainMenuScreen();
        }
    }
}
