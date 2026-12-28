package View;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * The card of our design, a calm area with round corners and a soft shadow that holds the content
 * of a screen. It stands on the background picture, so the text on it is always easy to read.
 */
public class CardPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // How far the soft shadow goes around the card
    static final int SHADOW = 10;
    private static final int CORNER = 40;

    /**
     * Makes a card with this empty space between its edge and its content.
     */
    public CardPanel(LayoutManager layout, int space) {
        super(layout);
        int all = space + SHADOW;
        setBorder(new Padding(all, all, all, all));
        // The corners are clear, so the panel must never paint its whole area by itself
        setOpaque(false);
    }

    /**
     * A thin quiet line that separates two parts of a card.
     */
    public static JComponent newLine() {
        return new ThinLine();
    }

    private static final class ThinLine extends JComponent {

        private static final long serialVersionUID = 1L;

        ThinLine() {
            setPreferredSize(new Dimension(1, 1));
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Short.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            graphics.setColor(Shade.CARD_BORDER.get());
            graphics.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        paintCard(graphics, 0, 0, getWidth(), getHeight());
    }

    /**
     * Draws a card with its soft shadow inside this area. The board draws its own card with it.
     */
    static void paintCard(Graphics graphics, int x, int y, int fullWidth, int fullHeight) {
        Graphics2D pen = (Graphics2D) graphics.create();
        pen.translate(x, y);
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int shadow = UiScale.px(SHADOW);
        int corner = UiScale.px(CORNER);
        int width = fullWidth - 2 * shadow;
        int height = fullHeight - 2 * shadow;
        // The shadow is made of many pale shapes, each a little smaller than the one before it
        pen.setColor(ButtonLook.withAlpha(Color.BLACK, 3));
        for (int step = shadow; step > 0; step--) {
            pen.fill(new RoundRectangle2D.Double(shadow - step, shadow - step + shadow / 4.0, width + 2.0 * step,
                    height + 2.0 * step - shadow / 4.0, corner + 2.0 * step, corner + 2.0 * step));
        }
        RoundRectangle2D card = new RoundRectangle2D.Double(shadow + 0.5, shadow + 0.5, width - 1.0, height - 1.0,
                corner, corner);
        pen.setColor(Shade.CARD.get());
        pen.fill(card);
        pen.setColor(Shade.CARD_BORDER.get());
        pen.draw(card);
        pen.dispose();
    }
}