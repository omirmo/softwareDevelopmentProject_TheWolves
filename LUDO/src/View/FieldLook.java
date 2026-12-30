package View;

import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Draws the text fields like in our design, a soft box with round corners. The field in which
 * the player types now has a blue frame, and a field that was left empty has a red one. The lists use the same box, see ListLook.
 */
public class FieldLook extends BasicTextFieldUI {

    // How round the corners of the boxes are
    static final int CORNER = 18;

    // Swing calls this method by its name when it needs the class that draws a text field
    public static ComponentUI createUI(JComponent component) {
        return new FieldLook();
    }

    /**
     * Draws the box of a field or a list with its frame.
     */
    static void paintBox(Graphics graphics, Component component, boolean chosen) {
        Graphics2D pen = (Graphics2D) graphics.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int corner = UiScale.px(CORNER);
        RoundRectangle2D box = new RoundRectangle2D.Double(0.5, 0.5, component.getWidth() - 1.0,
                component.getHeight() - 1.0, corner, corner);
        int alpha = component.isEnabled() ? 255 : 110;
        pen.setColor(ButtonLook.withAlpha(Shade.FIELD.get(), alpha));
        pen.fill(box);
        Color frame = chosen ? Shade.ACCENT_TEXT.get() : Shade.FIELD_BORDER.get();
        if (MissingMark.isOn(component)) {
            // A field that was left empty has a red and thicker frame, also while the player types in it
            frame = Shade.DANGER.get();
            float line = Math.max(2f, UiScale.px(2));
            // Without this hint Java moves the line by half a point, and the edge of the frame gets pale
            pen.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            pen.setStroke(new BasicStroke(line));
            box = new RoundRectangle2D.Double(line / 2, line / 2, component.getWidth() - line,
                    component.getHeight() - line, corner, corner);
        }
        pen.setColor(ButtonLook.withAlpha(frame, alpha));
        pen.draw(box);
        pen.dispose();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        getComponent().setOpaque(false);
        Padding.useUnlessChosen(getComponent(), 8, 12, 8, 12);
    }

    @Override
    protected void paintSafely(Graphics graphics) {
        paintBox(graphics, getComponent(), getComponent().isFocusOwner());
        super.paintSafely(graphics);
    }

    /**
     * The same box for the fields of the passwords.
     */
    public static class ForPasswords extends BasicPasswordFieldUI {

        public static ComponentUI createUI(JComponent component) {
            return new ForPasswords();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            getComponent().setOpaque(false);
            Padding.useUnlessChosen(getComponent(), 8, 12, 8, 12);
        }

        @Override
        protected void paintSafely(Graphics graphics) {
            paintBox(graphics, getComponent(), getComponent().isFocusOwner());
            super.paintSafely(graphics);
        }
    }
}
