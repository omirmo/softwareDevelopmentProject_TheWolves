package View;

import Model.Texts;

import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyleContext;
import javax.swing.text.StyledDocument;
import java.awt.Graphics;

/**
 * The list of the short messages next to the board. The newest message is at the bottom, and every
 * message has the color of its kind, see MessageTone.
 *
 * Every kind is a style of the text with its own name. When the player changes between the light look
 * and the dark look, only the colors of the styles change, and all the old messages follow them at once.
 */
class MessageList extends JTextPane {

    private static final long serialVersionUID = 1L;

    // Old messages are dropped after this many, so a long game does not fill the memory
    static final int MAX_MESSAGES = 200;

    private int messageCount = 0;
    // The look the colors of the styles belong to now
    private boolean colorsAreDark;

    MessageList() {
        setEditable(false);
        setFocusable(false);
        // The card behind the list is seen, the list has no background of its own
        setOpaque(false);
        setBorder(new Padding(0, 0, NoteText.UNDER_LAST_LINE, 0));
        setFont(getFont().deriveFont(12f));
        Style normal = getStyle(StyleContext.DEFAULT_STYLE);
        for (MessageTone tone : MessageTone.values()) {
            addStyle(tone.name(), normal);
        }
        // In Hebrew and Arabic every line starts on the right side
        if (Texts.isRightToLeft()) {
            StyleConstants.setAlignment(normal, StyleConstants.ALIGN_RIGHT);
        }
        useColorsOfLook();
    }

    /**
     * Adds a message under the last one and scrolls down to it.
     */
    void addMessage(String message, MessageTone tone) {
        if (messageCount >= MAX_MESSAGES) {
            clear();
        }
        StyledDocument document = getStyledDocument();
        String line = messageCount == 0 ? message : "\n" + message;
        try {
            document.insertString(document.getLength(), line, SimpleAttributeSet.EMPTY);
            // The style belongs to the whole line. So the line asks its style for the color every time, and
            // a new color of the style also reaches the messages that are already in the list.
            document.setLogicalStyle(document.getLength(), getStyle(tone.name()));
        } catch (BadLocationException impossible) {
            // The end of the text is always a legal place, so this never happens
            throw new IllegalStateException(impossible);
        }
        messageCount++;
        setCaretPosition(document.getLength());
    }

    /**
     * Removes all the messages, before a new game starts.
     */
    void clear() {
        setText("");
        messageCount = 0;
    }

    int getMessageCount() {
        return messageCount;
    }

    private void useColorsOfLook() {
        colorsAreDark = Look.isDark();
        for (MessageTone tone : MessageTone.values()) {
            StyleConstants.setForeground(getStyle(tone.name()), tone.getColor(colorsAreDark));
        }
    }

    // The look can change in the middle of a game, so every paint checks that the colors still fit it
    @Override
    protected void paintComponent(Graphics graphics) {
        if (colorsAreDark != Look.isDark()) {
            useColorsOfLook();
        }
        super.paintComponent(graphics);
    }
}
