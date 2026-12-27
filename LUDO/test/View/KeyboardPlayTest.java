package View;

import Model.AppSettings;
import Model.Board;
import Model.BoardFactory;
import Model.DifficultyLevel;
import Model.GamePiece;
import Model.GameSession;
import Model.Player;
import Model.PlayerColor;
import Model.Texts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.KeyStroke;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of playing the game with the keys. Space rolls the dice like the Roll dice button,
 * but only when the button works and no piece walks on the board.
 * The tests use the game screen without a window, the real key presses were checked by hand.
 * Every test method checks one thing only and has its own ID.
 */
class KeyboardPlayTest {

    private GamePanel gamePanel;
    private GameSession game;
    // How many times the Roll dice button was pressed, by a click or by a key
    private int rolls;
    // The numbers of the pieces chosen with the keys, in order
    private final List<Integer> chosenNumbers = new ArrayList<>();

    @BeforeEach
    void showNewGame() {
        BoardOptions.setAnimations(new AppSettings(null), true);
        game = new GameSession(DifficultyLevel.EASY,
                List.of(new Player("Dana", PlayerColor.GREEN), new Player("Omer", PlayerColor.BLUE)), new Random(1));
        gamePanel = new GamePanel();
        gamePanel.addRollDiceListener(event -> rolls++);
        gamePanel.addPieceKeyListener(chosenNumbers::add);
        gamePanel.showGameState(game);
        rolls = 0;
    }

    // The first button on the screen with this text
    private static AbstractButton buttonWithText(Container container, String text) {
        for (Component child : container.getComponents()) {
            if (child instanceof AbstractButton && text.equals(((AbstractButton) child).getText())) {
                return (AbstractButton) child;
            }
            if (child instanceof Container) {
                AbstractButton found = buttonWithText((Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // The first label on the screen with this text, or null when there is none
    private static JLabel labelWithText(Container container, String text) {
        for (Component child : container.getComponents()) {
            if (child instanceof JLabel && text.equals(((JLabel) child).getText())) {
                return (JLabel) child;
            }
            if (child instanceof Container) {
                JLabel found = labelWithText((Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // Starts a walk on the board of the game screen, as after a move
    private void startWalkOnTheBoard() {
        Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        Player dana = new Player("Dana", PlayerColor.GREEN);
        GamePiece piece = dana.getPieces().get(0);
        piece.moveFromCastleToStartTile();
        gamePanel.getBoardPanel().showBoard(board, List.of(dana));
        piece.moveForwardOnRoute(5);
        gamePanel.getBoardPanel().showBoard(board, List.of(dana));
    }

    // KB01. Space belongs to the roll action in the keys of the game window
    @Test
    void spaceIsTheRollKey() {
        Object action = gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .get(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0));

        assertEquals(GamePanel.ROLL_KEY_ACTION, action);
    }

    // KB02. The action of the Space key presses the Roll dice button once
    @Test
    void spaceActionRollsOnce() {
        gamePanel.getActionMap().get(GamePanel.ROLL_KEY_ACTION).actionPerformed(null);

        assertEquals(1, rolls);
    }

    // KB03. During the short rest after a passed turn the key does nothing, like the button
    @Test
    void keyRestsWithTheButton() {
        gamePanel.restRollButton();
        gamePanel.rollByKey();

        assertEquals(0, rolls);
    }

    // KB04. While a piece still walks on the board the key waits
    @Test
    void keyWaitsForTheWalk() {
        startWalkOnTheBoard();
        gamePanel.rollByKey();

        assertEquals(0, rolls);
    }

    // KB05. The game screen can take the focus, so the window always has a place for the keys
    @Test
    void gameScreenTakesTheFocus() {
        assertEquals(true, gamePanel.isFocusable());
    }

    // KB06. The Exit game button never takes the focus, so Space can never press it by mistake
    @Test
    void exitButtonNeverTakesTheFocus() {
        assertEquals(false, buttonWithText(gamePanel, Texts.get("gp.exit")).isFocusable());
    }

    // KB07. The Roll dice button never takes the focus, so Space does not roll twice
    @Test
    void rollButtonNeverTakesTheFocus() {
        assertEquals(false, buttonWithText(gamePanel, Texts.get("gp.roll")).isFocusable());
    }

    // KB08. The key 3 on the top row chooses piece 3
    @Test
    void keyThreeChoosesPieceThree() {
        Object action = gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .get(KeyStroke.getKeyStroke(KeyEvent.VK_3, 0));

        assertEquals(GamePanel.PIECE_KEY_ACTION + 3, action);
    }

    // KB09. The key 2 on the number pad chooses piece 2 too
    @Test
    void numberPadTwoChoosesPieceTwo() {
        Object action = gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .get(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0));

        assertEquals(GamePanel.PIECE_KEY_ACTION + 2, action);
    }

    // KB10. The action of the key 4 tells the controller the number 4
    @Test
    void keyFourTellsNumberFour() {
        gamePanel.getActionMap().get(GamePanel.PIECE_KEY_ACTION + 4).actionPerformed(null);

        assertEquals(List.of(4), chosenNumbers);
    }

    // KB11. While a piece still walks on the board the number keys wait too
    @Test
    void numberKeyWaitsForTheWalk() {
        startWalkOnTheBoard();
        gamePanel.chooseByKey(1);

        assertEquals(List.of(), chosenNumbers);
    }

    // KB12. The game screen shows a short line about the keys
    @Test
    void hintLineShows() {
        assertEquals(Texts.get("board.keysHint"), labelWithText(gamePanel, Texts.get("board.keysHint")).getText());
    }
}
