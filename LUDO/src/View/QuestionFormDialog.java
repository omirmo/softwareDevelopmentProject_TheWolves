package View;

import Model.Question;
import Model.QuestionDifficulty;
import Model.Texts;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.ComponentOrientation;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen S9, the window to add a new question or to edit one.
 *
 * It has the question text, four answers, a round button that marks the correct answer and the level.
 * The window only collects what the administrator typed. The rules of a complete question are
 * checked by the model, and when they fail, the controller shows the message and opens this
 * window again with everything that was typed, so nothing has to be typed twice. The fields that
 * were left empty have a red frame then, so the administrator sees at once what is missing.
 */
public class QuestionFormDialog extends JDialog {

    private final JTextArea questionTextArea = new JTextArea(3, 40);
    // The box around the question text, it gets the red frame when the text is missing
    private final TextBox questionBox = new TextBox(questionTextArea);
    private final JTextField[] answerFields = new JTextField[Question.OPTION_COUNT];
    private final JRadioButton[] correctButtons = new JRadioButton[Question.OPTION_COUNT];
    private final JComboBox<QuestionDifficulty> levelChoice = new JComboBox<>(QuestionDifficulty.values());
    // True only when the window was closed with the Save button
    private boolean saved;
    // The first field that was empty when Save was pressed, null when nothing was missing
    private JTextComponent firstMissing;

    /**
     * Creates the window. The question is null for a new question, or the question to edit.
     */
    public QuestionFormDialog(JFrame owner, Question question) {
        super(owner, question == null ? Texts.get("form.addTitle") : Texts.get("form.editTitle", question.getId()), true);
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints place = new GridBagConstraints();
        place.insets = new Insets(4, 4, 4, 4);
        place.anchor = GridBagConstraints.LINE_START;
        place.fill = GridBagConstraints.HORIZONTAL;

        place.gridx = 0;
        place.gridy = 0;
        form.add(new JLabel(Texts.get("form.question")), place);
        place.gridx = 1;
        questionTextArea.setLineWrap(true);
        questionTextArea.setWrapStyleWord(true);
        form.add(questionBox, place);
        MissingMark.clearWhenTyping(questionTextArea, questionBox);

        // One round button for every answer, and the group lets only one of them be chosen
        ButtonGroup correctGroup = new ButtonGroup();
        for (int answer = 0; answer < Question.OPTION_COUNT; answer++) {
            answerFields[answer] = new JTextField(40);
            correctButtons[answer] = new JRadioButton(Texts.get("form.correct"));
            correctGroup.add(correctButtons[answer]);
            MissingMark.clearWhenTyping(answerFields[answer], answerFields[answer]);
            correctButtons[answer].addActionListener(event -> colorCorrectButtons(false));
            JPanel answerRow = new JPanel(new BorderLayout(6, 0));
            answerRow.add(answerFields[answer], BorderLayout.CENTER);
            answerRow.add(correctButtons[answer], BorderLayout.LINE_END);
            place.gridx = 0;
            place.gridy = answer + 1;
            form.add(new JLabel(Texts.get("form.answer", answer + 1)), place);
            place.gridx = 1;
            form.add(answerRow, place);
        }

        place.gridx = 0;
        place.gridy = Question.OPTION_COUNT + 1;
        form.add(new JLabel(Texts.get("form.level")), place);
        place.gridx = 1;
        place.fill = GridBagConstraints.NONE;
        form.add(levelChoice, place);

        if (question != null) {
            fillWith(question);
        }

        JButton saveButton = ButtonLook.style(new JButton(Texts.get("form.save")),
                ButtonLook.Kind.IMPORTANT, null);
        JButton cancelButton = new JButton(Texts.get("common.cancel"));
        saveButton.addActionListener(event -> {
            saved = true;
            markMissing();
            setVisible(false);
        });
        cancelButton.addActionListener(event -> setVisible(false));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        buttons.add(saveButton);
        buttons.add(cancelButton);

        JPanel content = new JPanel(new BorderLayout());
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        DialogCard.dress(this, getTitle(), content, true);
        // The panels inside show the card behind them
        BackdropPanel.setPanelsSeeThrough(content, true);
        // The window grows with the main window, so its text is as easy to read as the screens
        UiScale.apply(getContentPane(), UiScale.getCurrentFactor());
        // In Hebrew and Arabic the window starts on the right, but the questions are written in English,
        // so the question and the answers are still typed from left to right
        TextDirection.applyTo(getRootPane());
        questionTextArea.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        for (JTextField field : answerFields) {
            field.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        }
        pack();
        setLocationRelativeTo(owner);
    }

    // Puts the question that is being edited into the fields
    private void fillWith(Question question) {
        questionTextArea.setText(question.getText());
        for (int answer = 0; answer < Question.OPTION_COUNT; answer++) {
            answerFields[answer].setText(question.getOptions().get(answer));
        }
        correctButtons[question.getCorrectOptionIndex()].setSelected(true);
        levelChoice.setSelectedItem(question.getDifficulty());
    }

    // Gives every empty field a red frame. The next time the window opens the player can type in the
    // first of them at once. When no answer is marked as correct the words next to the buttons are red.
    private void markMissing() {
        firstMissing = null;
        if (MissingMark.update(questionTextArea, questionBox)) {
            firstMissing = questionTextArea;
        }
        for (JTextField field : answerFields) {
            if (MissingMark.update(field, field) && firstMissing == null) {
                firstMissing = field;
            }
        }
        colorCorrectButtons(getCorrectAnswerIndex() < 0);
    }

    private void colorCorrectButtons(boolean missing) {
        for (JRadioButton button : correctButtons) {
            button.setForeground(missing ? Shade.DANGER.get() : Shade.TEXT.get());
        }
    }

    /**
     * Opens the window and waits. Returns true when Save was pressed and false for Cancel.
     * The window keeps what was typed, so it can be opened again after a problem.
     */
    public boolean askToSave() {
        saved = false;
        if (firstMissing != null) {
            // This runs only after the window is on the screen
            SwingUtilities.invokeLater(firstMissing::requestFocusInWindow);
        }
        setVisible(true);
        return saved;
    }

    public String getQuestionText() {
        return questionTextArea.getText();
    }

    public List<String> getAnswers() {
        List<String> answers = new ArrayList<>();
        for (JTextField field : answerFields) {
            answers.add(field.getText().trim());
        }
        return answers;
    }

    /**
     * The index of the answer marked as correct, from 0 to 3, or minus 1 when none is marked.
     */
    public int getCorrectAnswerIndex() {
        for (int answer = 0; answer < Question.OPTION_COUNT; answer++) {
            if (correctButtons[answer].isSelected()) {
                return answer;
            }
        }
        return -1;
    }

    public QuestionDifficulty getLevel() {
        return (QuestionDifficulty) levelChoice.getSelectedItem();
    }
}
