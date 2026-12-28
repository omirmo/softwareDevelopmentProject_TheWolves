package View;

import Model.AppSettings;
import Model.Texts;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * The small switch with a sun and a moon at the top of every screen. One click changes between
 * the light and the dark look, also in the middle of a game, and the choice is saved.
 * It is the same choice as the Dark mode switch in the Look tab of the settings window.
 */
public class ThemeSwitch extends JButton {

    private static final long serialVersionUID = 1L;

    private static final int WIDTH = 86;
    private static final int HEIGHT = 40;

    public ThemeSwitch() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setMaximumSize(new Dimension(WIDTH, HEIGHT));
        setMinimumSize(new Dimension(WIDTH, HEIGHT));
        // The tool tip is asked again every time, so any text here only turns the tool tip on
        setToolTipText(Texts.get("look.darkMode"));
        // The switch has no words, so a screen reader gets the name of the choice
        getAccessibleContext().setAccessibleName(Texts.get("look.darkMode"));
        addActionListener(event -> changeLook(AppSettings.shared()));
    }

    static void changeLook(AppSettings settings) {
        Look.choose(settings, !Look.isDark());
    }

    @Override
    public String getToolTipText() {
        return Texts.get(Look.isDark() ? "look.toLight" : "look.toDark");
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D pen = (Graphics2D) graphics.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean dark = Look.isDark();
        int width = getWidth();
        int height = getHeight();
        int corner = height / 2;
        pen.setColor(Shade.CARD.get());
        pen.fill(new RoundRectangle2D.Double(0.5, 0.5, width - 1.0, height - 1.0, corner, corner));
        pen.setColor(isFocusOwner() || getModel().isRollover() ? Shade.ACCENT_TEXT.get() : Shade.FIELD_BORDER.get());
        pen.draw(new RoundRectangle2D.Double(0.5, 0.5, width - 1.0, height - 1.0, corner, corner));
        // The half of the look that is used now is filled, yellow for the sun and blue for the moon
        double gap = height / 10.0;
        double half = width / 2.0 - gap;
        pen.setColor(dark ? Shade.ACCENT_TOP.get() : Shade.SUN.get());
        pen.fill(new RoundRectangle2D.Double(dark ? width / 2.0 : gap, gap, half, height - 2 * gap, corner, corner));
        double size = height * 0.46;
        double top = (height - size) / 2;
        LineIcon.draw(pen, LineIcon.Sign.SUN, gap + (half - size) / 2, top, size, Shade.TEXT.get(), false);
        LineIcon.draw(pen, LineIcon.Sign.MOON, width / 2.0 + (half - size) / 2, top, size,
                dark ? Color.WHITE : Shade.TEXT.get(), false);
        pen.dispose();
    }
}
