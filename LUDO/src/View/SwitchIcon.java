package View;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Draws a check box as the switch of our design, blue with its knob at the end when it is on and
 * grey with its knob at the start when it is off. The place of the knob shows the state too, so the
 * color is never the only clue. The round kind draws the round buttons of the answers of a question.
 */
public class SwitchIcon implements Icon {

    private final boolean round;

    public SwitchIcon(boolean round) {
        this.round = round;
    }

    @Override
    public int getIconWidth() {
        return UiScale.px(round ? 20 : 42);
    }

    @Override
    public int getIconHeight() {
        return UiScale.px(round ? 20 : 24);
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        boolean on = ((AbstractButton) component).isSelected();
        int alpha = component.isEnabled() ? 255 : 110;
        Graphics2D pen = (Graphics2D) graphics.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.translate(x, y);
        if (round) {
            paintRound(pen, on, alpha);
        } else {
            // In Hebrew and Arabic the start is on the right, so the knob of a switch that is on goes to the left
            paintSwitch(pen, on, on == component.getComponentOrientation().isLeftToRight(), alpha);
        }
        // A thin frame shows which switch the keyboard would change
        if (component.isFocusOwner()) {
            pen.setColor(Shade.TEXT.get());
            pen.setStroke(new BasicStroke(1.5f));
            int corner = getIconHeight();
            pen.draw(new RoundRectangle2D.Double(0.5, 0.5, getIconWidth() - 1.5, getIconHeight() - 1.5, corner, corner));
        }
        pen.dispose();
    }

    private void paintSwitch(Graphics2D pen, boolean on, boolean knobOnTheRight, int alpha) {
        int width = getIconWidth();
        int height = getIconHeight();
        Color color = on ? Shade.ACCENT_TOP.get() : Shade.SWITCH_OFF.get();
        pen.setColor(ButtonLook.withAlpha(color, alpha));
        pen.fill(new RoundRectangle2D.Double(0, 0, width, height, height, height));
        double gap = height / 8.0;
        double knob = height - 2 * gap;
        pen.setColor(ButtonLook.withAlpha(Color.WHITE, alpha));
        pen.fill(new Ellipse2D.Double(knobOnTheRight ? width - gap - knob : gap, gap, knob, knob));
    }

    private void paintRound(Graphics2D pen, boolean on, int alpha) {
        double size = getIconHeight();
        pen.setColor(ButtonLook.withAlpha(on ? Shade.ACCENT_TOP.get() : Shade.CARD.get(), alpha));
        pen.fill(new Ellipse2D.Double(1, 1, size - 2, size - 2));
        pen.setColor(ButtonLook.withAlpha(on ? Shade.ACCENT_TOP.get() : Shade.SWITCH_OFF.get(), alpha));
        pen.setStroke(new BasicStroke((float) size / 12));
        pen.draw(new Ellipse2D.Double(1.5, 1.5, size - 3, size - 3));
        if (on) {
            pen.setColor(ButtonLook.withAlpha(Color.WHITE, alpha));
            pen.fill(new Ellipse2D.Double(size * 0.32, size * 0.32, size * 0.36, size * 0.36));
        }
    }
}