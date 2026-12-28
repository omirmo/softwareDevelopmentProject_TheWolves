package View;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JToggleButton;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * One background in the Look tab, a small picture of it with its name. The chosen one has a blue
 * frame and a check mark, so the color is not the only clue. The picture follows the look, so a
 * player who changes to dark sees the dark backgrounds.
 */
public class BackdropCard extends JToggleButton {

    private static final long serialVersionUID = 1L;

    private static final int CARD_WIDTH = 172;
    private static final int CARD_HEIGHT = 96;
    private static final int NAME_HEIGHT = 24;

    private final Backdrop backdrop;
    // The small pictures of the light and of the dark look, read when they are needed
    private transient BufferedImage lightPicture;
    private transient BufferedImage darkPicture;

    public BackdropCard(Backdrop backdrop) {
        super(backdrop.toString());
        this.backdrop = backdrop;
        setFont(getFont().deriveFont(Font.BOLD, 13f));
        setBorder(new Padding(0, 0, 0, 0));
        setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));
        setOpaque(false);
        setRolloverEnabled(true);
    }

    public Backdrop getBackdrop() {
        return backdrop;
    }

    // The card keeps its own drawing when the look changes
    @Override
    public void updateUI() {
        setUI(new CardLook());
    }

    // The small picture of the look that is used now, null for the plain background
    private BufferedImage picture() {
        if (Look.isDark()) {
            if (darkPicture == null) {
                darkPicture = backdrop.smallPicture(true);
            }
            return darkPicture;
        }
        if (lightPicture == null) {
            lightPicture = backdrop.smallPicture(false);
        }
        return lightPicture;
    }

    private static final class CardLook extends BasicToggleButtonUI {

        @Override
        public void paint(Graphics graphics, JComponent component) {
            BackdropCard card = (BackdropCard) component;
            Graphics2D pen = (Graphics2D) graphics.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            boolean chosen = card.isSelected();
            int corner = UiScale.px(20);
            Shape frame = new RoundRectangle2D.Double(1, 1, card.getWidth() - 2.0, card.getHeight() - 2.0, corner, corner);
            pen.setColor(Shade.CARD.get());
            pen.fill(frame);
            paintPicture(pen, card);
            paintName(pen, card, chosen);
            pen.setColor(chosen || card.getModel().isRollover() ? Shade.ACCENT_TEXT.get() : Shade.FIELD_BORDER.get());
            pen.setStroke(new BasicStroke(chosen ? 2f : 1f));
            pen.draw(frame);
            if (chosen) {
                paintCheck(pen, card);
            }
            // A second line inside shows which card the keyboard would choose
            if (((AbstractButton) component).isFocusOwner()) {
                pen.setStroke(new BasicStroke(1f));
                pen.setColor(Shade.TEXT.get());
                pen.draw(new RoundRectangle2D.Double(3.5, 3.5, card.getWidth() - 7.0, card.getHeight() - 7.0, corner - 4.0,
                        corner - 4.0));
            }
            pen.dispose();
        }

        // The picture fills the place above the name, and what does not fit is cut at its sides
        private static void paintPicture(Graphics2D pen, BackdropCard card) {
            int edge = UiScale.px(5);
            int width = card.getWidth() - 2 * edge;
            int height = card.getHeight() - 2 * edge - UiScale.px(NAME_HEIGHT - 4);
            int corner = UiScale.px(14);
            Graphics2D inside = (Graphics2D) pen.create();
            inside.clip(new RoundRectangle2D.Double(edge, edge, width, height, corner, corner));
            inside.setColor(Look.colors().getPanel());
            inside.fillRect(edge, edge, width, height);
            BufferedImage picture = card.picture();
            if (picture != null) {
                double scale = Math.max(width / (double) picture.getWidth(), height / (double) picture.getHeight());
                int pictureWidth = (int) Math.ceil(picture.getWidth() * scale);
                int pictureHeight = (int) Math.ceil(picture.getHeight() * scale);
                inside.drawImage(picture, edge + (width - pictureWidth) / 2, edge + (height - pictureHeight) / 2,
                        pictureWidth, pictureHeight, null);
            }
            inside.dispose();
        }

        private static void paintName(Graphics2D pen, BackdropCard card, boolean chosen) {
            pen.setFont(card.getFont());
            pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            FontMetrics metrics = pen.getFontMetrics();
            int nameHeight = UiScale.px(NAME_HEIGHT);
            int x = (card.getWidth() - metrics.stringWidth(card.getText())) / 2;
            int y = card.getHeight() - nameHeight + (nameHeight - metrics.getHeight()) / 2 + metrics.getAscent() - 1;
            pen.setColor(chosen ? Shade.ACCENT_TEXT.get() : Shade.TEXT.get());
            pen.drawString(card.getText(), x, y);
        }

        // A round blue check mark in the top corner at the end of the card
        private static void paintCheck(Graphics2D pen, BackdropCard card) {
            int size = UiScale.px(20);
            int gap = UiScale.px(9);
            int x = card.getComponentOrientation().isLeftToRight() ? card.getWidth() - gap - size : gap;
            pen.setColor(Color.WHITE);
            pen.fill(new Ellipse2D.Double(x - 1.5, gap - 1.5, size + 3.0, size + 3.0));
            pen.setColor(Shade.ACCENT_TOP.get());
            pen.fill(new Ellipse2D.Double(x, gap, size, size));
            double sign = size * 0.7;
            LineIcon.draw(pen, LineIcon.Sign.CHECK, x + (size - sign) / 2, gap + (size - sign) / 2, sign, Color.WHITE, false);
        }
    }
}
