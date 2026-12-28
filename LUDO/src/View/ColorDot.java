package View;

import Model.PlayerColor;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/**
 * A small dot in the color of a player, next to the name of the color. The color comes from
 * ColorPalette, so in the colorblind mode the dot has the colors that are easy to tell apart.
 */
public class ColorDot implements Icon {

    private final PlayerColor color;
    private final int size;

    public ColorDot(PlayerColor color, int size) {
        this.color = color;
        this.size = size;
    }

    @Override
    public int getIconWidth() {
        return UiScale.px(size);
    }

    @Override
    public int getIconHeight() {
        return UiScale.px(size);
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D pen = (Graphics2D) graphics.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // A row that is not used now is pale, and so is its dot
        pen.setColor(ButtonLook.withAlpha(ColorPalette.colorFor(color), component.isEnabled() ? 255 : 110));
        pen.fill(new Ellipse2D.Double(x, y, getIconWidth(), getIconHeight()));
        pen.dispose();
    }
}