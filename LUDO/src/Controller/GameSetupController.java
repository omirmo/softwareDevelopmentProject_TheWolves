package Controller;

import Model.GameSession;
import Model.Player;
import Model.Texts;
import View.GameSetupPanel;
import View.MainWindow;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Turns the input of the setup screen into a new game.
 *
 * The controller does not check the setup rules itself. It builds the model objects from
 * the form, and the model throws an exception with a clear message if something is wrong,
 * for example a missing nickname or a repeated color. That keeps every game rule inside
 * the model, where we can test it without opening a window.
 */
public class GameSetupController {

    private final MainWindow mainWindow;
    private final GameController gameController;
    private final Random random;

    public GameSetupController(MainWindow mainWindow, GameController gameController, Random random) {
        this.mainWindow = mainWindow;
        this.gameController = gameController;
        this.random = random;

        mainWindow.getGameSetupPanel().addStartGameListener(event -> startNewGameFromSetupForm());
    }

    private void startNewGameFromSetupForm() {
        GameSetupPanel setupForm = mainWindow.getGameSetupPanel();
        try {
            List<Player> players = new ArrayList<>();
            for (int playerIndex = 0; playerIndex < setupForm.getSelectedPlayerCount(); playerIndex++) {
                players.add(new Player(setupForm.getNicknameForPlayer(playerIndex), setupForm.getColorForPlayer(playerIndex)));
                // The avatar chosen in the same row goes with the new player
                players.get(playerIndex).setAvatarNumber(setupForm.getAvatarForPlayer(playerIndex));
            }
            GameSession newGame = new GameSession(setupForm.getSelectedDifficultyLevel(), players, random);
            gameController.startGame(newGame);
        } catch (IllegalArgumentException invalidSetup) {
            // The model messages are written for the user, so we can show them as they are
            mainWindow.showErrorMessage(invalidSetup.getMessage());
        } catch (IllegalStateException noQuestions) {
            // The data folder or the question database could not be opened, so the game cannot start.
            // The message of the model says why, and the setup form stays as it was.
            mainWindow.showErrorMessage(Texts.get("setup.couldNotStart", noQuestions.getMessage()));
        }
    }
}
