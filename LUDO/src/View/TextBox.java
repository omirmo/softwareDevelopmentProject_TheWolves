package View;

import javax.swing.JTextArea;
import java.awt.Graphics;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * The box of a text with a few lines, like the text of a question. It looks like the other text
 * fields of our design, and a long text moves up and down inside it.
 */
public class TextBox extends ClearScroll {

    private static final long serialVersionUID = 1L;

    private final JTextArea textArea;

    public TextBox(JTextArea textArea) {
        super(textArea, false);
        this.textArea = textArea;
        textArea.setOpaque(false);
        textArea.setBorder(new Padding(0, 0, 0, 0));
        setBorder(new Padding(8, 12, 8, 12));
        // The edge of the box is blue only while the player types in it
        textArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent event) {
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        FieldLook.paintBox(graphics, this, textArea.isFocusOwner());
    }
}
