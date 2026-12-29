package View;

import Model.QuestionDifficulty;
import Model.Texts;

import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * The list of the special squares next to the board, each with the same sign as on the board. It
 * helps players who do not know the squares yet, see FR UI 4 in our SRS.
 */
public class SquaresLegend extends JPanel {

    private static final long serialVersionUID = 1L;

    public SquaresLegend() {
        super(new GridLayout(0, 1, 0, 1));
        add(line(entry(new LetterIcon("#"), Texts.get("gp.legendStart")),
                entry(new LineIcon(LineIcon.Sign.STAR, 14), Texts.get("gp.legendSafe"))));
        add(line(entry(new LetterIcon("?"), ""), level(QuestionDifficulty.EASY), level(QuestionDifficulty.MEDIUM),
                level(QuestionDifficulty.HARD)));
        add(line(entry(new GiftIcon(), Texts.get("gp.legendSurprise"))));
        add(line(entry(new LineIcon(LineIcon.Sign.PLAY, 12), Texts.get("gp.legendArrow"))));
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Short.MAX_VALUE, getPreferredSize().height);
    }

    // The signs of one line next to each other
    private static JPanel line(JLabel... entries) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        for (JLabel entry : entries) {
            line.add(entry);
            line.add(Box.createHorizontalStrut(entry.getText().isEmpty() ? 2 : 12));
        }
        return line;
    }

    private static JLabel entry(Icon sign, String text) {
        JLabel entry = new ShadeLabel(text, Shade.MUTED);
        entry.setFont(entry.getFont().deriveFont(12f));
        entry.setIcon(sign);
        entry.setIconTextGap(6);
        return entry;
    }

    // The name of a question level with a small square in the colors of its squares on the board
    private static JLabel level(QuestionDifficulty level) {
        return entry(new LevelIcon(level), level.getDisplayName());
    }

    /**
     * A letter in the place of an icon, as big as the other icons.
     */
    private static final class LetterIcon implements Icon {

        private final String letter;

        LetterIcon(String letter) {
            this.letter = letter;
        }

        @Override
        public int getIconWidth() {
            return UiScale.px(14);
        }

        @Override
        public int getIconHeight() {
            return UiScale.px(14);
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            pen.setFont(Look.font(Font.BOLD, UiScale.px(13)));
            pen.setColor(Shade.TEXT.get());
            FontMetrics metrics = pen.getFontMetrics();
            pen.drawString(letter, x + (getIconWidth() - metrics.stringWidth(letter)) / 2,
                    y + (getIconHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
            pen.dispose();
        }
    }

    /**
     * The gift in the same purple as on the board, which is brighter in the dark look.
     */
    private static final class GiftIcon extends LineIcon {

        GiftIcon() {
            super(Sign.GIFT, 14);
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            LineIcon.draw(graphics, Sign.GIFT, x, y, getIconWidth(), BoardPanel.surpriseColor(), false);
        }
    }

    /**
     * A small square with the light and the dark color of a question level.
     */
    private static final class LevelIcon implements Icon {

        private final QuestionDifficulty level;

        LevelIcon(QuestionDifficulty level) {
            this.level = level;
        }

        @Override
        public int getIconWidth() {
            return UiScale.px(12);
        }

        @Override
        public int getIconHeight() {
            return UiScale.px(12);
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color light = ColorPalette.lightColorFor(level);
            Color dark = ColorPalette.darkColorFor(level);
            RoundRectangle2D square = new RoundRectangle2D.Double(x + 0.5, y + 0.5, getIconWidth() - 1.0,
                    getIconHeight() - 1.0, UiScale.px(5), UiScale.px(5));
            pen.setColor(light);
            pen.fill(square);
            pen.setColor(dark);
            pen.draw(square);
            pen.dispose();
        }
    }
}
