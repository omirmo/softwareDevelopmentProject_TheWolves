package View;

import javax.swing.AbstractButton;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/**
 * A choice between a few things that are all in sight, side by side in one soft box, like the
 * number of players. The chosen one is blue. One click chooses, so no list has to be opened.
 */
public class SegmentedChoice<T> extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient List<T> values;
    private final List<JToggleButton> buttons = new ArrayList<>();

    /**
     * Makes the choice from these values, every button shows the text of its value.
     * The first value is chosen at the start.
     */
    public SegmentedChoice(List<T> values) {
        super(new GridLayout(1, 0));
        if (values.isEmpty()) {
            throw new IllegalArgumentException("A choice needs at least one value.");
        }
        this.values = new ArrayList<>(values);
        setBorder(new Padding(3, 3, 3, 3));
        // The group makes sure that only one button is chosen at a time
        ButtonGroup group = new ButtonGroup();
        for (T value : values) {
            JToggleButton button = new Segment(String.valueOf(value));
            group.add(button);
            buttons.add(button);
            add(button);
        }
        buttons.get(0).setSelected(true);
    }

    /**
     * The value that is chosen now.
     */
    public T getSelected() {
        for (int index = 0; index < buttons.size(); index++) {
            if (buttons.get(index).isSelected()) {
                return values.get(index);
            }
        }
        return values.get(0);
    }

    /**
     * Explains one value when the mouse rests on its button.
     */
    public void setHelp(T value, String help) {
        buttons.get(values.indexOf(value)).setToolTipText(HoverHelp.of(help));
    }

    /**
     * Calls this listener after the player chose, with the mouse or with the keyboard.
     */
    public void addChoiceListener(Runnable listener) {
        for (JToggleButton button : buttons) {
            button.addActionListener(event -> listener.run());
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        FieldLook.paintBox(graphics, this, false);
    }

    /**
     * One button of the choice. Only the chosen one has a shape of its own.
     */
    private static final class Segment extends JToggleButton {

        private static final long serialVersionUID = 1L;

        Segment(String text) {
            super(text);
            setFont(getFont().deriveFont(Font.BOLD, 14f));
            setBorder(new Padding(0, 14, 0, 14));
            setPreferredSize(new Dimension(super.getPreferredSize().width + 8, 32));
            setOpaque(false);
        }

        // The look of the buttons in a choice stays the same when the look changes
        @Override
        public void updateUI() {
            setUI(new SegmentLook());
        }
    }

    private static final class SegmentLook extends BasicToggleButtonUI {

        @Override
        public void paint(Graphics graphics, JComponent component) {
            JToggleButton button = (JToggleButton) component;
            // A chosen button is drawn like the important button of a screen, the others only have words
            ButtonLook.style(button, button.isSelected() ? ButtonLook.Kind.IMPORTANT : ButtonLook.Kind.NORMAL, null);
            if (button.isSelected() || button.isFocusOwner()) {
                ButtonLook.paintShape(graphics, button, UiScale.px(FieldLook.CORNER - 4));
            }
            super.paint(graphics, component);
        }

        @Override
        protected void paintText(Graphics graphics, JComponent component, Rectangle place, String text) {
            ButtonLook.paintWords(graphics, (JToggleButton) component, place, text);
        }

        @Override
        protected void paintFocus(Graphics graphics, AbstractButton button, Rectangle view, Rectangle text,
                Rectangle icon) {
            // The shape behind the words already shows the focus
        }
    }
}
