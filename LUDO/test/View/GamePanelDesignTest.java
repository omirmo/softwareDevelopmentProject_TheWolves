package View;

import Model.DifficultyLevel;
import Model.GameSession;
import Model.Player;
import Model.PlayerColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the card next to the board in our design, with the player whose turn it is, the
 * dice, the list of the players and the list of the squares.
 *
 * No window is opened. Every test method checks one thing only.
 */
public class GamePanelDesignTest {

    private GameSession game;
    private GamePanel gamePanel;

    @BeforeEach
    void showAGame() {
        game = new GameSession(DifficultyLevel.MEDIUM, List.of(new Player("Dana", PlayerColor.GREEN),
                new Player("WWWWWWWWWWWWWWW", PlayerColor.YELLOW)), new Random(3));
        gamePanel = new GamePanel();
        gamePanel.showGameState(game);
        gamePanel.setSize(1184, 641);
        layOut(gamePanel);
    }

    // Without a window nobody asks the panels to place their parts, so the test does it
    private static void layOut(Container container) {
        container.doLayout();
        for (Component part : container.getComponents()) {
            if (part instanceof Container) {
                layOut((Container) part);
            }
        }
    }

    private static <C extends Component> List<C> partsOf(Container container, Class<C> kind) {
        List<C> parts = new ArrayList<>();
        for (Component part : container.getComponents()) {
            if (kind.isInstance(part)) {
                parts.add(kind.cast(part));
            }
            if (part instanceof Container) {
                parts.addAll(partsOf((Container) part, kind));
            }
        }
        return parts;
    }

    private PlayersList playersList() {
        return partsOf(gamePanel, PlayersList.class).get(0);
    }

    // PL01. Every player has a row with the avatar, the name and the color
    @Test
    void everyPlayerHasARow() {
        List<Component> rows = playersList().getRows();
        assertEquals(2, rows.size());
        List<String> words = new ArrayList<>();
        for (JLabel label : partsOf((Container) rows.get(0), JLabel.class)) {
            words.add(label.getText());
        }
        assertTrue(words.contains("Dana"));
        assertTrue(words.contains(PlayerColor.GREEN.getDisplayName()));
        assertEquals(1, partsOf((Container) rows.get(0), AvatarView.class).size());
    }

    // PL02. Only the row of the player whose turn it is has the background of the turn
    @Test
    void rowOfTheTurnIsMarked() {
        for (int index = 0; index < 2; index++) {
            Component row = playersList().getRows().get(index);
            BufferedImage picture = new BufferedImage(row.getWidth(), row.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D pen = picture.createGraphics();
            ((JPanel) row).setOpaque(false);
            row.paint(pen);
            pen.dispose();
            boolean marked = picture.getRGB(row.getWidth() / 2, 1) == Shade.TURN_ROW.get().getRGB();
            assertEquals(game.getPlayers().get(index) == game.getCurrentPlayer(), marked);
        }
    }

    // PL03. A long name never pushes the rows out of the card
    @Test
    void longNameStaysInTheCard() {
        CardPanel card = partsOf(gamePanel, CardPanel.class).get(0);
        assertTrue(playersList().getWidth() <= card.getWidth() - 44);
    }

    // PL04. The same players keep their rows, so the list does not flicker after every move
    @Test
    void rowsStayForTheSamePlayers() {
        List<Component> before = playersList().getRows();
        gamePanel.showGameState(game);
        assertEquals(before, playersList().getRows());
    }

    // PL05. No button of the card takes the keyboard, because Space must always roll the dice
    @Test
    void buttonsLeaveTheKeyboardToTheGame() {
        for (JButton button : partsOf(partsOf(gamePanel, CardPanel.class).get(0), JButton.class)) {
            // The bare arrow buttons of a scroll bar have no words, no icon and no size
            if (button.getWidth() > 0) {
                assertFalse(button.isFocusable());
            }
        }
    }

    // PL06. The dice need more room in a level with two dice than in a level with one
    @Test
    void twoDiceAreWider() {
        DicePanel dice = new DicePanel();
        int one = dice.getPreferredSize().width;
        game.rollDice();
        dice.showRoll(game.getLastRoll());
        assertTrue(dice.getPreferredSize().width >= 2 * one);
    }
}
