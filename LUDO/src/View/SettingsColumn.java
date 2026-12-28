package View;

import Model.Texts;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

/**
 * The lines of one tab of the settings window, under each other. All the tabs use it, so their
 * names, notes and lines look the same.
 */
public class SettingsColumn extends JPanel {

    private static final long serialVersionUID = 1L;

    // The width of the content of the settings window
    static final int WIDTH = 540;

    public SettingsColumn() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    /**
     * Adds one line that is as wide as the window.
     */
    public void addLine(JComponent line) {
        // BoxLayout lines components up by their alignment value, so every line gets the same one.
        // In Hebrew and Arabic a line starts on the right, so the lines stand on the right side there
        line.setAlignmentX(Texts.isRightToLeft() ? Component.RIGHT_ALIGNMENT : Component.LEFT_ALIGNMENT);
        add(line);
    }

    /**
     * Adds a note in the quiet color, which explains the line above it.
     */
    public void addNote(String text) {
        addLine(new NoteText(text, Shade.MUTED, WIDTH));
    }

    /**
     * Adds the thin line between two choices, with the same space above and under it.
     */
    public void addSeparator() {
        addSpace(11);
        addLine(CardPanel.newLine());
        addSpace(11);
    }

    public void addSpace(int height) {
        add(Box.createVerticalStrut(height));
    }

    /**
     * Adds a choice with its name at the start of the line and the list or the slider at its end.
     */
    public void addChoice(JLabel name, JComponent choice) {
        JPanel line = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Short.MAX_VALUE, getPreferredSize().height);
            }
        };
        line.add(name, BorderLayout.LINE_START);
        line.add(choice, BorderLayout.LINE_END);
        // A screen reader says the name when the choice gets the focus
        name.setLabelFor(choice);
        addLine(line);
    }

    /**
     * Makes the name of a choice in the strong font of the tabs.
     */
    public static JLabel newName(String text) {
        JLabel name = new JLabel(text);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 15f));
        return name;
    }
}
