package View;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicHTML;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Draws every button of the game like in our design, with round ends and calm colors.
 *
 * Swing asks the look for the class that draws its buttons, and Look gives it this class. So every
 * button has the new look, also the buttons of the popups, and the screens still use the normal JButton.
 * An important button, like Start game, is blue. A button that deletes or stops something has red words.
 */
public class ButtonLook extends BasicButtonUI {

    /**
     * The kinds of buttons in our design.
     */
    public enum Kind {
        NORMAL, IMPORTANT, DANGER
    }

    // The name under which a button remembers its kind
    private static final String KIND = "wolf.buttonKind";

    // Swing calls this method by its name when it needs the class that draws a button
    public static ComponentUI createUI(JComponent component) {
        return new ButtonLook();
    }

    /**
     * Gives a button its kind and its icon, and returns the same button.
     */
    public static <B extends AbstractButton> B style(B button, Kind kind, LineIcon.Sign sign) {
        button.putClientProperty(KIND, kind);
        if (sign != null) {
            button.setIcon(new LineIcon(sign, 16));
            button.setIconTextGap(8);
        }
        return button;
    }

    static Kind kindOf(Component component) {
        Object kind = component instanceof JComponent ? ((JComponent) component).getClientProperty(KIND) : null;
        if (kind != null) {
            return (Kind) kind;
        }
        // The button that Enter presses is the important one of a popup
        if (component instanceof JButton && ((JButton) component).isDefaultButton()) {
            return Kind.IMPORTANT;
        }
        return Kind.NORMAL;
    }

    /**
     * The color of the words of a component, the icon next to them has the same color.
     */
    static Color wordsColor(Component component) {
        if (!(component instanceof AbstractButton)) {
            return component.isEnabled() ? component.getForeground() : withAlpha(component.getForeground(), 110);
        }
        Color color = Shade.TEXT.get();
        if (kindOf(component) == Kind.IMPORTANT) {
            color = Color.WHITE;
        } else if (kindOf(component) == Kind.DANGER) {
            color = Shade.DANGER.get();
        }
        // The words of a button that cannot be used now are pale
        return component.isEnabled() ? color : withAlpha(color, kindOf(component) == Kind.IMPORTANT ? 200 : 110);
    }

    static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    @Override
    protected void installDefaults(AbstractButton button) {
        super.installDefaults(button);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        Padding.useUnlessChosen(button, 8, 18, 8, 18);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void paint(Graphics graphics, JComponent component) {
        paintShape(graphics, (AbstractButton) component, component.getHeight());
        super.paint(graphics, component);
    }

    // The round shape behind the words. A button under the mouse is a little stronger, a pressed one is darker.
    static void paintShape(Graphics graphics, AbstractButton button, int corner) {
        Graphics2D pen = (Graphics2D) graphics.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = button.getWidth();
        int height = button.getHeight();
        RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, width - 1.0, height - 1.0, corner, corner);
        boolean under = button.isEnabled() && button.getModel().isRollover();
        boolean pressed = button.getModel().isArmed() && button.getModel().isPressed();
        if (kindOf(button) == Kind.IMPORTANT) {
            Color top = Shade.ACCENT_TOP.get();
            Color bottom = Shade.ACCENT_BOTTOM.get();
            if (!button.isEnabled()) {
                top = withAlpha(top, 120);
                bottom = withAlpha(bottom, 120);
            } else if (pressed) {
                top = bottom;
            }
            pen.setPaint(new GradientPaint(0, 0, under && !pressed ? bottom : top, 0, height, bottom));
            pen.fill(shape);
        } else {
            pen.setColor(under || pressed ? Shade.FIELD.get() : Shade.CARD.get());
            pen.fill(shape);
            pen.setColor(under ? Shade.ACCENT_TEXT.get() : Shade.FIELD_BORDER.get());
            pen.draw(shape);
        }
        // A thin line inside shows which button the keyboard would press
        if (button.isFocusOwner() && button.isFocusPainted()) {
            pen.setColor(kindOf(button) == Kind.IMPORTANT ? Color.WHITE : Shade.ACCENT_TEXT.get());
            pen.setStroke(new BasicStroke(1.5f));
            pen.draw(new RoundRectangle2D.Double(3, 3, width - 6.0, height - 6.0, corner, corner));
        }
        pen.dispose();
    }

    @Override
    protected void paintText(Graphics graphics, JComponent component, Rectangle place, String text) {
        paintWords(graphics, (AbstractButton) component, place, text);
    }

    // Writes the words of a button in the color of its kind
    static void paintWords(Graphics graphics, AbstractButton button, Rectangle place, String text) {
        if (button.getClientProperty(BasicHTML.propertyKey) != null) {
            return;
        }
        graphics.setColor(wordsColor(button));
        BasicGraphicsUtils.drawString(button, (Graphics2D) graphics, text, place.x,
                place.y + graphics.getFontMetrics().getAscent());
    }

    // The frame of the focus is drawn with the shape above
    @Override
    protected void paintFocus(Graphics graphics, AbstractButton button, Rectangle view, Rectangle text, Rectangle icon) {
    }

    // The pressed color is drawn with the shape above
    @Override
    protected void paintButtonPressed(Graphics graphics, AbstractButton button) {
    }

    // The icon of a button that cannot be used now is drawn pale by LineIcon and not grey by Swing
    @Override
    protected void paintIcon(Graphics graphics, JComponent component, Rectangle place) {
        Icon icon = ((AbstractButton) component).getIcon();
        if (icon instanceof LineIcon) {
            icon.paintIcon(component, graphics, place.x, place.y);
        } else {
            super.paintIcon(graphics, component, place);
        }
    }
}
