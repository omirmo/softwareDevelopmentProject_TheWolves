package View;

import Model.Texts;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests of the messages of our design.
 *
 * Only the content of a message is made, no window is opened. Every test method checks one thing only.
 */
public class MessageDesignTest {

    // The answers the content gave, in their order
    private final List<Boolean> answers = new ArrayList<>();

    private MessagePanel message(LineIcon.Sign sign) {
        return new MessagePanel("Leave the game?", sign, answers::add);
    }

    private static <C extends Component> List<C> partsOf(Container container, Class<C> kind) {
        List<C> parts = new ArrayList<>();
        for (Component part : container.getComponents()) {
            if (kind.isInstance(part)) {
                parts.add(kind.cast(part));
            }
            if (part instanceof Container) {
                parts.addAll(partsOf((Container) part, kind));
            }
        }
        return parts;
    }

    // MD01. A question has the buttons Yes and No
    @Test
    void questionHasYesAndNo() {
        List<String> words = new ArrayList<>();
        for (JButton button : partsOf(message(LineIcon.Sign.QUESTION), JButton.class)) {
            words.add(button.getText());
        }
        assertEquals(List.of(Texts.get("popup.yes"), Texts.get("popup.no")), words);
    }

    // MD02. A warning has only the button OK
    @Test
    void warningHasOnlyOk() {
        List<JButton> buttons = partsOf(message(LineIcon.Sign.WARNING), JButton.class);
        assertEquals(1, buttons.size());
        assertEquals(Texts.get("popup.ok"), buttons.get(0).getText());
    }

    // MD03. A click on Yes answers true
    @Test
    void yesAnswersTrue() {
        partsOf(message(LineIcon.Sign.QUESTION), JButton.class).get(0).doClick();
        assertEquals(List.of(true), answers);
    }

    // MD04. A click on No answers false
    @Test
    void noAnswersFalse() {
        partsOf(message(LineIcon.Sign.QUESTION), JButton.class).get(1).doClick();
        assertEquals(List.of(false), answers);
    }

    // MD05. The Enter key presses Yes, the first button
    @Test
    void enterMeansYes() {
        MessagePanel question = message(LineIcon.Sign.QUESTION);
        assertSame(partsOf(question, JButton.class).get(0), question.getFirstButton());
    }

    // MD06. The words of the message are shown as they are
    @Test
    void messageShowsItsWords() {
        assertEquals("Leave the game?", partsOf(message(LineIcon.Sign.WARNING), NoteText.class).get(0).getText());
    }
}
