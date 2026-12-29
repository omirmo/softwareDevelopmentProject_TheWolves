package View;

import Model.Texts;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.Consumer;

/**
 * The content of a message, a sign, the words and the buttons.
 *
 * A question has the buttons Yes and No, and every other message has only the button OK.
 */
public class MessagePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Yes or OK, the button that the Enter key presses
    private final JButton firstButton;

    /**
     * Makes the content. The listener gets true after a click on Yes or OK and false after No.
     */
    public MessagePanel(String message, LineIcon.Sign sign, Consumer<Boolean> answerListener) {
        super(new BorderLayout());
        // A warning is gold, and the other signs are blue
        Shade color = sign == LineIcon.Sign.WARNING ? Shade.GOLD : Shade.ACCENT_TEXT;
        JLabel signLabel = new JLabel(new LineIcon(sign, 34, color.get()));
        signLabel.setVerticalAlignment(JLabel.TOP);
        signLabel.setBorder(new Padding(0, 8, 0, 8));
        add(signLabel, BorderLayout.LINE_START);
        NoteText text = new NoteText(message, Shade.TEXT, 340);
        text.setFont(text.getFont().deriveFont(14f));
        add(text, BorderLayout.CENTER);

        boolean question = sign == LineIcon.Sign.QUESTION;
        firstButton = ButtonLook.style(new JButton(Texts.get(question ? "popup.yes" : "popup.ok")),
                ButtonLook.Kind.IMPORTANT, null);
        firstButton.addActionListener(event -> answerListener.accept(true));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        buttons.setBorder(new Padding(16, 0, 0, 0));
        buttons.add(firstButton);
        if (question) {
            JButton noButton = new JButton(Texts.get("popup.no"));
            noButton.addActionListener(event -> answerListener.accept(false));
            buttons.add(noButton);
        }
        add(buttons, BorderLayout.SOUTH);
    }

    JButton getFirstButton() {
        return firstButton;
    }
}
