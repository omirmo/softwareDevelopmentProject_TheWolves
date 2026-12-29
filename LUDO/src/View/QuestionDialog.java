package View;

import Model.Question;
import Model.Texts;

import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.util.ArrayList;
import java.util.List;

/**
 * The question window, screen S4 of the SRS and of our prototype.
 *
 * It shows the question, its level and the four answers. The window is modal, so the game
 * waits until the player who landed on the question square chooses one answer, see FR QST 2.
 * It cannot be closed without an answer. The window only collects the choice, the model
 * decides if it was correct.
 */
public class QuestionDialog extends JDialog {

    private final List<JRadioButton> optionButtons = new ArrayList<>();
    private final JButton answerButton = ButtonLook.style(new JButton(Texts.get("qd.answer")),
            ButtonLook.Kind.IMPORTANT, LineIcon.Sign.CHECK);
    // Stays minus one until the player chose an answer
    private int chosenOptionIndex = -1;

    public QuestionDialog(JFrame owner, String playerNickname, Question question) {
        super(owner, Texts.get("qd.title"), true);
        // Closing the window with the X does nothing, the player must answer
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        NoteText header = new NoteText(Texts.get("qd.header", playerNickname,
                question.getDifficulty().getDisplayName(), question.getDifficulty().getStepsForAnswer()),
                Shade.MUTED, 600);
        content.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        // BoxLayout lines components up by their alignment value, so every item gets the same one
        JTextArea questionText = createWrappedText(question.getText());
        questionText.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(questionText);
        ButtonGroup group = new ButtonGroup();
        for (int index = 0; index < question.getOptions().size(); index++) {
            JRadioButton optionButton = new JRadioButton((index + 1) + ". " + question.getOptions().get(index));
            optionButton.addActionListener(event -> answerButton.setEnabled(true));
            optionButton.setFont(optionButton.getFont().deriveFont(15f));
            optionButton.setBorder(new Padding(6, 0, 6, 0));
            optionButton.setIconTextGap(10);
            optionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            applyTextDirection(optionButton, question.getOptions().get(index));
            group.add(optionButton);
            optionButtons.add(optionButton);
            center.add(optionButton);
        }
        // A very long answer must never push the Answer button off the screen, so the answers sit in an
        // area that scrolls when the window is not big enough for them
        content.add(new ClearScroll(center, true), BorderLayout.CENTER);

        // The button stays off until an answer is chosen, so an empty answer is impossible
        answerButton.setEnabled(false);
        answerButton.addActionListener(event -> rememberChoiceAndClose());
        JPanel buttonArea = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        buttonArea.add(answerButton);
        content.add(buttonArea, BorderLayout.SOUTH);

        // The player must answer, so the card of this window has no close button
        DialogCard.dress(this, Texts.get("qd.title"), content, false);
        getRootPane().setDefaultButton(answerButton);
        // The panels inside show the card behind them
        BackdropPanel.setPanelsSeeThrough(content, true);
        setMinimumSize(new Dimension(520, 300));
        // The window grows with the main window, so its text is as easy to read as the screens
        UiScale.apply(getContentPane(), UiScale.getCurrentFactor());
        // In Hebrew and Arabic the window starts on the right, but the questions are written in English,
        // so the question and its answers are turned back to left to right, see FR UI 5
        TextDirection.applyTo(getRootPane());
        center.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        applyTextDirection(questionText, question.getText());
        for (int index = 0; index < optionButtons.size(); index++) {
            applyTextDirection(optionButtons.get(index), question.getOptions().get(index));
        }
        pack();
        // The window is never bigger than nine tenths of the screen, so the Answer button stays in sight
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(getWidth(), screen.width * 9 / 10), Math.min(getHeight(), screen.height * 9 / 10));
        setLocationRelativeTo(owner);
    }

    private static JTextArea createWrappedText(String text) {
        JTextArea textArea = new JTextArea(text, 2, 40);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFocusable(false);
        textArea.setOpaque(false);
        textArea.setBorder(new Padding(0, 0, NoteText.UNDER_LAST_LINE, 0));
        textArea.setFont(textArea.getFont().deriveFont(Font.BOLD, 17f));
        applyTextDirection(textArea, text);
        return textArea;
    }

    // Hebrew text is read from right to left, so we turn the component around when the text has Hebrew letters,
    // and any other text runs from left to right in every language of the game, see FR UI 5
    private static void applyTextDirection(Component component, String text) {
        for (char letter : text.toCharArray()) {
            if (Character.UnicodeBlock.of(letter) == Character.UnicodeBlock.HEBREW) {
                component.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
                return;
            }
        }
        component.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
    }

    private void rememberChoiceAndClose() {
        // The buttons are kept in the order of the answers, so the place of a button is the number of its answer
        for (int index = 0; index < optionButtons.size(); index++) {
            if (optionButtons.get(index).isSelected()) {
                chosenOptionIndex = index;
            }
        }
        if (chosenOptionIndex >= 0) {
            dispose();
        }
    }

    /**
     * Shows the window, waits for the answer and returns the chosen answer, counted from 0.
     */
    public int askForAnswer() {
        setVisible(true);
        return chosenOptionIndex;
    }
}
