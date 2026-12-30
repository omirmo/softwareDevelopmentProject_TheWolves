package View;

import javax.swing.JComponent;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.Component;

/**
 * The red frame around a field that was left empty when the player pressed Save.
 *
 * The mark is remembered on the box of the field itself, and FieldLook draws the frame in red as long
 * as the mark is there. The red frame goes away as soon as something is typed in the field.
 */
final class MissingMark {

    // The name under which the mark is kept on the box
    private static final String NAME = "ludo.missing";

    // Nobody creates an object of this class, it only holds the methods below
    private MissingMark() {
    }

    /**
     * Takes the red frame away by itself when the player types in the field. The box is what the player
     * sees around the text. For a short field it is the field itself.
     */
    static void clearWhenTyping(JTextComponent field, JComponent box) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                clearIfFilled();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                clearIfFilled();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                clearIfFilled();
            }

            private void clearIfFilled() {
                if (!isEmpty(field)) {
                    set(box, false);
                }
            }
        });
    }

    /**
     * Gives the box a red frame when nothing is typed in the field, and takes it away when something is.
     * Returns true when the field is empty.
     */
    static boolean update(JTextComponent field, JComponent box) {
        boolean empty = isEmpty(field);
        set(box, empty);
        return empty;
    }

    /**
     * True when this box has a red frame now.
     */
    static boolean isOn(Component box) {
        return box instanceof JComponent && Boolean.TRUE.equals(((JComponent) box).getClientProperty(NAME));
    }

    private static void set(JComponent box, boolean missing) {
        box.putClientProperty(NAME, missing);
        box.repaint();
    }

    // Only spaces are the same as nothing, like in the rules of a question
    private static boolean isEmpty(JTextComponent field) {
        return field.getText().isBlank();
    }
}
