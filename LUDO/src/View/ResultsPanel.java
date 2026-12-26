package View;

import Model.DifficultyLevel;
import Model.Player;
import Model.Texts;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Screen S5, the results of a finished game.
 *
 * It shows the ranking with the place, the nickname and the color of every player,
 * the level of the game and the game time, see FR END 3 in our SRS.
 * The screen only shows what it gets, the game controller decides when to open it.
 */
public class ResultsPanel extends JPanel {

    private final JLabel titleLabel = new JLabel(Texts.get("results.title"));
    private final JLabel gameInfoLabel = new JLabel(" ");
    // The rows of the ranking are built again for every finished game
    private final JPanel rankingRows = new JPanel();
    private final JButton newGameButton = new JButton(Texts.get("results.newGame"));
    private final JButton mainMenuButton = new JButton(Texts.get("results.mainMenu"));
    private final JButton gameHistoryButton = new JButton(Texts.get("results.history"));

    public ResultsPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 32f));
        gameInfoLabel.setFont(gameInfoLabel.getFont().deriveFont(18f));
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        gameInfoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(titleLabel);
        top.add(Box.createVerticalStrut(8));
        top.add(gameInfoLabel);
        add(top, BorderLayout.NORTH);

        // GridBagLayout with one child keeps the ranking in the middle of the screen
        rankingRows.setLayout(new BoxLayout(rankingRows, BoxLayout.Y_AXIS));
        JPanel middle = new JPanel(new GridBagLayout());
        middle.add(rankingRows);
        add(middle, BorderLayout.CENTER);

        // After a game the players can start the next one or go back to the menu, see FR MENU 2
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        buttons.add(newGameButton);
        buttons.add(gameHistoryButton);
        buttons.add(mainMenuButton);
        add(buttons, BorderLayout.SOUTH);
    }

    public void addNewGameListener(ActionListener listener) {
        newGameButton.addActionListener(listener);
    }

    public void addMainMenuListener(ActionListener listener) {
        mainMenuButton.addActionListener(listener);
    }

    public void addGameHistoryListener(ActionListener listener) {
        gameHistoryButton.addActionListener(listener);
    }

    /**
     * Fills the screen with the result of a finished game. The ranking starts with place 1.
     */
    public void showResults(DifficultyLevel level, String gameTime, List<Player> ranking) {
        gameInfoLabel.setText(Texts.get("results.info", level.getDisplayName(), gameTime));
        rankingRows.removeAll();
        for (int place = 0; place < ranking.size(); place++) {
            rankingRows.add(createRankingRow(place, ranking.get(place)));
            rankingRows.add(Box.createVerticalStrut(6));
        }
        rankingRows.revalidate();
        rankingRows.repaint();
    }

    // One row of the ranking, a small square in the color of the player, the place and the nickname
    private JPanel createRankingRow(int place, Player player) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEADING, 12, 0));
        JLabel colorSquare = new JLabel();
        colorSquare.setOpaque(true);
        colorSquare.setBackground(ColorPalette.colorFor(player.getColor()));
        colorSquare.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        colorSquare.setPreferredSize(new Dimension(22, 22));
        // The place name comes from the texts, place 0 is the key results.place1
        String placeName = Texts.get("results.place" + (place + 1));
        JLabel text = new JLabel(
                Texts.get("results.row", placeName, player.getNickname(), player.getColor().getDisplayName()));
        // The winner is written a little bigger
        float size = place == 0 ? 24f : 20f;
        text.setFont(text.getFont().deriveFont(place == 0 ? Font.BOLD : Font.PLAIN, size));
        row.add(colorSquare);
        // The avatar the player chose, between the color and the place
        row.add(new JLabel(Avatars.icon(player.getAvatarNumber(), Avatars.RESULT_SIZE)));
        row.add(text);
        return row;
    }
}
