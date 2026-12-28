package View;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JSlider;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Draws the scroll bars like in our design, a thin round bar without arrow buttons.
 */
public class BarLook extends BasicScrollBarUI {

    // Swing calls this method by its name when it needs the class that draws a scroll bar
    public static ComponentUI createUI(JComponent component) {
        return new BarLook();
    }

    private static void fill(Graphics graphics, double x, double y, double width, double height, Color color) {
        Graphics2D pen = (Graphics2D) graphics.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setColor(color);
        double corner = Math.min(width, height);
        pen.fill(new RoundRectangle2D.Double(x, y, width, height, corner, corner));
        pen.dispose();
    }

    @Override
    public Dimension getPreferredSize(JComponent component) {
        return new Dimension(UiScale.px(12), UiScale.px(12));
    }

    // Whatever is behind the bar shows around it, the card or the background picture
    @Override
    protected void installDefaults() {
        super.installDefaults();
        scrollbar.setOpaque(false);
    }

    @Override
    protected void paintTrack(Graphics graphics, JComponent component, Rectangle place) {
    }

    @Override
    protected void paintThumb(Graphics graphics, JComponent component, Rectangle place) {
        int gap = UiScale.px(2);
        Color color = isDragging || isThumbRollover() ? Shade.ACCENT_TEXT.get() : Shade.SWITCH_OFF.get();
        fill(graphics, place.x + gap, place.y + gap, place.width - 2.0 * gap, place.height - 2.0 * gap, color);
    }

    // The arrow buttons at the two ends have no size, so they are not seen
    private static JButton noButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        button.setMinimumSize(new Dimension(0, 0));
        button.setMaximumSize(new Dimension(0, 0));
        return button;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return noButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return noButton();
    }

    /**
     * The sliders of the sound volumes, a round line that is blue up to its white knob.
     */
    public static class ForSliders extends BasicSliderUI {

        public ForSliders(JSlider slider) {
            super(slider);
        }

        public static ComponentUI createUI(JComponent component) {
            return new ForSliders((JSlider) component);
        }

        @Override
        protected void installDefaults(JSlider slider) {
            super.installDefaults(slider);
            slider.setOpaque(false);
        }

        @Override
        protected Dimension getThumbSize() {
            return new Dimension(UiScale.px(18), UiScale.px(18));
        }

        @Override
        public void paintTrack(Graphics graphics) {
            double height = UiScale.px(6);
            double top = trackRect.y + (trackRect.height - height) / 2;
            fill(graphics, trackRect.x, top, trackRect.width, height, Shade.SWITCH_OFF.get());
            double knob = thumbRect.x + thumbRect.width / 2.0;
            // In Hebrew and Arabic the slider starts on the right, so its blue part is there
            boolean fromLeft = slider.getComponentOrientation().isLeftToRight() != slider.getInverted();
            double start = fromLeft ? trackRect.x : knob;
            double end = fromLeft ? knob : trackRect.x + trackRect.width;
            fill(graphics, start, top, Math.max(0, end - start), height, Shade.ACCENT_TOP.get());
        }

        @Override
        public void paintThumb(Graphics graphics) {
            Color edge = slider.isEnabled() ? Shade.ACCENT_TOP.get() : Shade.SWITCH_OFF.get();
            fill(graphics, thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height, edge);
            int gap = Math.max(2, UiScale.px(3));
            fill(graphics, thumbRect.x + gap, thumbRect.y + gap, thumbRect.width - 2.0 * gap, thumbRect.height - 2.0 * gap,
                    Color.WHITE);
        }

        @Override
        public void paintFocus(Graphics graphics) {
        }
    }
}