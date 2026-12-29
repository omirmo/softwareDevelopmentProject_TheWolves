package View;

import Model.Texts;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.UIManager;
import javax.swing.text.DefaultCaret;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * The How to play screen, opened from the main menu and from a running game.
 *
 * It explains the rules of the game in short parts, the goal, the dice, leaving the castle,
 * the squares, the question squares, the surprise squares, the Double Block and winning.
 * Every part has a title and a text in the texts files, so the rules are shown in the
 * language the player chose. The parts are inside a scroll area, so a small window can
 * still show all of them, and the Back button leads to the place the rules were opened from.
 */
public class HowToPlayPanel extends JPanel {

    // The parts of the rules in the order they are shown.
    // Part goal has its title under howTo.goal.title and its text under howTo.goal.text.
    static final String[] PARTS = {"goal", "dice", "castle", "squares", "questions", "surprises", "block", "winning"};

    // The icon next to the title of every part, in the same order
    private static final LineIcon.Sign[] SIGNS = {LineIcon.Sign.HOME, LineIcon.Sign.DIE, LineIcon.Sign.PLAY,
            LineIcon.Sign.GRID, LineIcon.Sign.QUESTION, LineIcon.Sign.GIFT, LineIcon.Sign.LAYERS, LineIcon.Sign.STAR};

    private final JButton backButton = ButtonLook.style(new JButton(Texts.get("common.back")),
            ButtonLook.Kind.NORMAL, LineIcon.Sign.BACK);
    private final JScrollPane scrollArea;
    // The texts of the parts, kept so the tests can read them
    private final List<JTextArea> partTexts = new ArrayList<>();

    public HowToPlayPanel() {
        super(new BorderLayout());
        setBorder(new Padding(10, 20, 8, 20));
        add(new ScreenHeader(Texts.get("howTo.title")), BorderLayout.NORTH);

        // One column with a title line and a text for every part of the rules
        JPanel column = new RulesColumn();
        column.setBorder(new Padding(0, 6, 6, 14));
        GridBagConstraints place = new GridBagConstraints();
        place.gridx = 0;
        place.weightx = 1;
        place.fill = GridBagConstraints.HORIZONTAL;
        place.anchor = GridBagConstraints.FIRST_LINE_START;
        int row = 0;
        for (int number = 0; number < PARTS.length; number++) {
            String part = PARTS[number];
            JLabel partTitle = new JLabel(Texts.get("howTo." + part + ".title"));
            partTitle.setIcon(new LineIcon(SIGNS[number], 20));
            partTitle.setIconTextGap(10);
            partTitle.setFont(partTitle.getFont().deriveFont(Font.BOLD, 17f));
            // The title starts where a line of the language starts, on the left or on the right
            partTitle.setHorizontalAlignment(JLabel.LEADING);
            place.gridy = row++;
            place.insets = new Insets(row == 1 ? 0 : 14, 0, 4, 0);
            column.add(partTitle, place);

            JTextArea partText = createPartText(Texts.get("howTo." + part + ".text"));
            partTexts.add(partText);
            place.gridy = row++;
            place.insets = new Insets(0, 0, 0, 0);
            column.add(partText, place);
        }
        // An empty space under the last part takes the height that is left, so the parts stay at the top
        place.gridy = row;
        place.weighty = 1;
        column.add(new JPanel(), place);

        scrollArea = new ClearScroll(column, false);
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setBorder(new Padding(10, 0, 0, 0));
        buttons.add(backButton, BorderLayout.LINE_START);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(CardPanel.newLine(), BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);

        CardPanel card = new CardPanel(new BorderLayout(), 20);
        card.add(scrollArea, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        JPanel cardPlace = new JPanel(new BorderLayout());
        cardPlace.setBorder(new Padding(0, 30, 0, 30));
        cardPlace.add(card);
        add(cardPlace, BorderLayout.CENTER);
    }

    // A text that cannot be typed in, which breaks its lines between words to fit the width of the screen
    private static JTextArea createPartText(String text) {
        JTextArea textArea = new JTextArea(text, 0, 30);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFocusable(false);
        // The text has no background of its own, it stands on the background of the scroll area
        textArea.setOpaque(false);
        textArea.setBorder(new Padding(0, 0, NoteText.UNDER_LAST_LINE, 0));
        // A text area normally uses a font where every letter has the same width, which looks like a
        // typewriter and breaks the joined Arabic letters apart. The font of the labels reads better,
        // and it already knows the direction of the language.
        textArea.setFont(UIManager.getFont("Label.font").deriveFont(Font.PLAIN, 15f));
        // The text never moves the scroll area by itself, so the rules always open at the first part
        ((DefaultCaret) textArea.getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        return textArea;
    }

    /**
     * Scrolls back to the first part of the rules, so the screen always opens at the goal of the game.
     */
    public void showFromTheTop() {
        scrollArea.getVerticalScrollBar().setValue(0);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }

    /**
     * The texts of the parts of the rules, in the order they are shown.
     */
    List<JTextArea> getPartTexts() {
        return List.copyOf(partTexts);
    }

    JButton getBackButton() {
        return backButton;
    }

    /**
     * The column of the rules inside the scroll area. It is always as wide as the scroll area,
     * so the texts break their lines to fit, and only the height can scroll.
     */
    private static class RulesColumn extends JPanel implements Scrollable {

        RulesColumn() {
            super(new GridBagLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        // One turn of the mouse wheel moves the rules a few lines
        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        // A click on the empty part of the scroll bar moves one screen of rules
        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
