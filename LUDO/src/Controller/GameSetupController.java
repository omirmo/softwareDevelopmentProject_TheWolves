package Controller;

import Model.GameSession;
import Model.Player;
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
 *
 * The game screen comes in a later commit. Until then a valid setup only shows a short
 * message that says the game is ready and who plays first.
 */
public class GameSetupController {
    private final MainWindow mainWindow;
    private final Random random;

    public GameSetupController(MainWindow mainWindow, Random random) {
        this.mainWindow = mainWindow;
        this.random = random;

        mainWindow.getGameSetupPanel().addStartGameListener(event -> startNewGameFromSetupForm());
    }

    private void startNewGameFromSetupForm() {
        GameSetupPanel setupForm = mainWindow.getGameSetupPanel();
        try {
            List<Player> players = new ArrayList<>(); //an empty players list
            for (int playerIndex = 0; playerIndex < setupForm.getSelectedPlayerCount(); playerIndex++) {
                players.add(new Player(setupForm.getNicknameForPlayer(playerIndex), setupForm.getColorForPlayer(playerIndex))); /**Adding each player 
                to the list (ordered by their index) with their chosen nickname and color**/
            }
            //create the new game session and display which player was randomly selected to start
            GameSession newGame = new GameSession(setupForm.getSelectedDifficultyLevel(), players, random);
            mainWindow.showInformationMessage("The game is ready. " + newGame.getFirstPlayer().getNickname()
                    + " was chosen at random to play first.");
        } catch (IllegalArgumentException invalidSetup) {
            // The model messages are written for the user, so we can show them as they are
            mainWindow.showErrorMessage(invalidSetup.getMessage());
        }
    }
}