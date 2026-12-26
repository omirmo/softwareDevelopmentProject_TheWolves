package View;

import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

/**
 * The panel that holds all the screens of the main window and paints the chosen background
 * behind them, see Backdrop.
 *
 * A screen is made of panels, and every panel normally paints its own grey area, which would hide
 * the background. So before every paint the panels inside are told to be see through. Text areas,
 * lists and buttons keep their own background, so text on them stays easy to read. With the plain
 * background every panel paints itself again, exactly as before there were backgrounds.
 *
 * This happens in paint and not in paintComponent, because Swing skips paintComponent of a panel
 * that is fully covered by a panel that paints itself, and then the screens would never change.
 */
public class BackdropPanel extends JPanel {

    public BackdropPanel(LayoutManager layout) {
        super(layout);
    }

    @Override
    public void paint(Graphics graphics) {
        // Rows of a screen may have been added since the last paint, so all panels are checked again
        setPanelsSeeThrough(this, Backdrop.current() != Backdrop.PLAIN);
        super.paint(graphics);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Backdrop backdrop = Backdrop.current();
        if (backdrop == Backdrop.PLAIN) {
            super.paintComponent(graphics);
            return;
        }
        Graphics2D pen = (Graphics2D) graphics.create();
        backdrop.paint(pen, getWidth(), getHeight(), Look.isDark());
        pen.dispose();
    }

    /**
     * Makes every panel inside the given container see through, or paints them again.
     */
    static void setPanelsSeeThrough(Container container, boolean seeThrough) {
        for (Component inside : container.getComponents()) {
            if (inside instanceof JPanel) {
                ((JPanel) inside).setOpaque(!seeThrough);
            }
            if (inside instanceof Container) {
                setPanelsSeeThrough((Container) inside, seeThrough);
            }
        }
    }
}