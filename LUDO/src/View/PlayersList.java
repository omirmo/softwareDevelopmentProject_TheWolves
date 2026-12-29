package View;

import Model.GameSession;
import Model.Player;
import Model.Texts;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * The players next to the board, one row for each. A row shows the avatar, the name, the color and
 * how many pieces are home, as four small circles and in words. The row of the player whose turn
 * it is has its own background.
 */
public class PlayersList extends JPanel {

    private static final long serialVersionUID = 1L;

    private final List<PlayerRow> rows = new ArrayList<>();
    private transient List<Player> shownPlayers = List.of();

    public PlayersList() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    /**
     * Shows the players of this game as they are now. New rows are made only for new players.
     */
    public void showPlayers(GameSession game) {
        if (!shownPlayers.equals(game.getPlayers())) {
            shownPlayers = List.copyOf(game.getPlayers());
            removeAll();
            rows.clear();
            for (Player player : shownPlayers) {
                PlayerRow row = new PlayerRow(player);
                rows.add(row);
                add(row);
            }
            // The rows are new, so they get the size and the direction of the screens now
            UiScale.apply(this, UiScale.getCurrentFactor());
            TextDirection.applyTo(this);
            revalidate();
        }
        for (int index = 0; index < rows.size(); index++) {
            Player player = shownPlayers.get(index);
            rows.get(index).showState(!game.isGameOver() && player == game.getCurrentPlayer(),
                    game.getRanking().indexOf(player) + 1);
        }
        repaint();
    }

    /**
     * One player.
     */
    private static final class PlayerRow extends JPanel {

        private static final long serialVersionUID = 1L;

        private final transient Player player;
        private final JLabel stateLabel = new ShadeLabel("", Shade.MUTED);
        private boolean hasTurn = false;

        PlayerRow(Player player) {
            super(new BorderLayout());
            this.player = player;
            setBorder(new Padding(2, 6, 2, 6));
            AvatarView avatar = new AvatarView(26);
            avatar.showAvatar(player.getAvatarNumber());
            JLabel name = new ShadeLabel(player.getNickname(), Shade.TEXT);
            name.setFont(name.getFont().deriveFont(Font.BOLD, 13f));
            name.setBorder(new Padding(0, 7, 0, 5));
            // A long name can be cut in a narrow window, and the tool tip shows all of it
            name.setToolTipText(player.getNickname());
            add(avatar, BorderLayout.LINE_START);
            add(name, BorderLayout.CENTER);

            JLabel color = new ShadeLabel(player.getColor().getDisplayName(), Shade.TEXT);
            color.setFont(color.getFont().deriveFont(12f));
            color.setIcon(new ColorDot(player.getColor(), 10));
            color.setIconTextGap(6);
            stateLabel.setFont(stateLabel.getFont().deriveFont(12f));
            JPanel end = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
            end.add(inTheMiddle(color));
            end.add(Box.createHorizontalStrut(8));
            end.add(inTheMiddle(new HomeCircles(player)));
            end.add(Box.createHorizontalStrut(6));
            end.add(inTheMiddle(stateLabel));
            add(end, BorderLayout.LINE_END);
        }

        // Every part gets the full height of the row, so all of them stand on one line
        private static JComponent inTheMiddle(JComponent part) {
            JPanel holder = new JPanel(new BorderLayout()) {
                private static final long serialVersionUID = 1L;

                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(super.getPreferredSize().width, UiScale.px(26));
                }
            };
            holder.add(part);
            return holder;
        }

        void showState(boolean turn, int place) {
            hasTurn = turn;
            String state = Texts.get("gp.atHome", player.countFinishedPieces(), Player.PIECES_PER_PLAYER);
            if (place > 0) {
                state = Texts.get("gp.placeShort", place);
            } else if (player.missesNextTurn()) {
                state = Texts.get("gp.missesShort");
            }
            stateLabel.setText(state);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Short.MAX_VALUE, getPreferredSize().height);
        }

        // The background of the row whose turn it is
        @Override
        protected void paintComponent(Graphics graphics) {
            if (hasTurn) {
                Graphics2D pen = (Graphics2D) graphics.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(Shade.TURN_ROW.get());
                int corner = UiScale.px(14);
                pen.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), corner, corner));
                pen.dispose();
            }
        }
    }

    /**
     * Four small circles, one for each piece. The circles of the pieces that are home are full.
     */
    private static final class HomeCircles extends JComponent {

        private static final long serialVersionUID = 1L;
        private static final int SIZE = 8;
        private static final int GAP = 3;

        private final transient Player player;

        HomeCircles(Player player) {
            this.player = player;
            setPreferredSize(new Dimension(Player.PIECES_PER_PLAYER * (SIZE + GAP), SIZE + 2));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double size = UiScale.px(SIZE);
            double step = size + UiScale.px(GAP);
            double top = (getHeight() - size) / 2;
            pen.setStroke(new BasicStroke(1.2f));
            for (int index = 0; index < Player.PIECES_PER_PLAYER; index++) {
                // In Hebrew and Arabic the circles fill up from the right
                double left = getComponentOrientation().isLeftToRight() ? 1 + index * step
                        : getWidth() - 1 - size - index * step;
                Ellipse2D circle = new Ellipse2D.Double(left, top, size, size);
                Color color = ColorPalette.colorFor(player.getColor());
                if (index < player.countFinishedPieces()) {
                    pen.setColor(color);
                    pen.fill(circle);
                }
                pen.setColor(index < player.countFinishedPieces() ? color : Shade.MUTED.get());
                pen.draw(circle);
            }
            pen.dispose();
        }
    }

    // The rows of the list, used by the tests
    List<Component> getRows() {
        return List.copyOf(rows);
    }
}
