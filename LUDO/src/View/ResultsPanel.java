package View;

import Model.DifficultyLevel;
import Model.Player;
import Model.Texts;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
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

    private final JLabel gameInfoLabel = new ShadeLabel(" ", Shade.MUTED);
    // The rows of the ranking are built again for every finished game
    private final JPanel rankingRows = new JPanel();
    private final JButton newGameButton = ButtonLook.style(new JButton(Texts.get("results.newGame")),
            ButtonLook.Kind.IMPORTANT, LineIcon.Sign.PLAY);
    private final JButton mainMenuButton = ButtonLook.style(new JButton(Texts.get("results.mainMenu")),
            ButtonLook.Kind.NORMAL, LineIcon.Sign.HOME);
    private final JButton gameHistoryButton = ButtonLook.style(new JButton(Texts.get("results.history")),
            ButtonLook.Kind.NORMAL, LineIcon.Sign.CALENDAR);

    public ResultsPanel() {
        super(new BorderLayout());
        setBorder(new Padding(10, 20, 8, 20));
        add(new ScreenHeader(Texts.get("results.title")), BorderLayout.NORTH);

        CardPanel card = new CardPanel(new BorderLayout(), 22);
        gameInfoLabel.setFont(gameInfoLabel.getFont().deriveFont(16f));
        gameInfoLabel.setHorizontalAlignment(JLabel.CENTER);
        gameInfoLabel.setBorder(new Padding(0, 0, 14, 0));
        card.add(gameInfoLabel, BorderLayout.NORTH);
        rankingRows.setLayout(new BoxLayout(rankingRows, BoxLayout.Y_AXIS));
        card.add(rankingRows, BorderLayout.CENTER);

        // After a game the players can start the next one or go back to the menu, see FR MENU 2
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        buttons.setBorder(new Padding(14, 0, 0, 0));
        buttons.add(newGameButton);
        buttons.add(gameHistoryButton);
        buttons.add(mainMenuButton);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(CardPanel.newLine(), BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        // GridBagLayout with one child keeps the card in the middle of the screen
        JPanel middle = new JPanel(new GridBagLayout());
        middle.add(card);
        add(new ClearScroll(middle, true), BorderLayout.CENTER);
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

    // One row of the ranking, the avatar with the color of the player, the place and the nickname
    private JPanel createRankingRow(int place, Player player) {
        JPanel row = place == 0 ? new WinnerRow() : new JPanel(new FlowLayout(FlowLayout.LEADING, 12, 0));
        row.setBorder(new Padding(8, 10, 8, 10));
        row.setOpaque(false);
        // The place name comes from the texts, place 0 is the key results.place1
        String placeName = Texts.get("results.place" + (place + 1));
        JLabel text = new JLabel(
                Texts.get("results.row", placeName, player.getNickname(), player.getColor().getDisplayName()));
        // The winner is written a little bigger
        float size = place == 0 ? 24f : 20f;
        text.setFont(text.getFont().deriveFont(place == 0 ? Font.BOLD : Font.PLAIN, size));
        // The avatar the player chose, then the color, which also has the sign of the color blind mode
        row.add(new JLabel(Avatars.icon(player.getAvatarNumber(), Avatars.RESULT_SIZE)));
        row.add(new JLabel(new ColorDot(player.getColor(), 20)));
        row.add(text);
        if (place == 0) {
            row.add(new JLabel(new LineIcon(LineIcon.Sign.STAR, 22, Shade.GOLD.get())));
        }
        return row;
    }

    /**
     * The row of the winner, on a soft gold box with round corners.
     */
    private static final class WinnerRow extends JPanel {

        private static final long serialVersionUID = 1L;

        WinnerRow() {
            super(new FlowLayout(FlowLayout.LEADING, 12, 0));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int corner = UiScale.px(20);
            pen.setColor(Shade.TURN_ROW.get());
            pen.fillRoundRect(0, 0, getWidth(), getHeight(), corner, corner);
            pen.dispose();
        }
    }
}
