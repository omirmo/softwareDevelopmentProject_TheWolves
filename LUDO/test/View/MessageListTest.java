package View;

import Model.GameEventType;
import Model.Language;
import Model.Texts;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.text.StyleConstants;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the colored messages next to the board.
 *
 * The main thing we check is that every color is easy to read in the light look and in the dark look.
 * No window is opened. Every test method checks one thing only, and every test puts back the look
 * that Java had before it and English.
 */
public class MessageListTest {

    private LookAndFeel lookBefore;

    @BeforeEach
    void rememberTheLook() {
        lookBefore = UIManager.getLookAndFeel();
    }

    @AfterEach
    void backToTheUsualLook() throws UnsupportedLookAndFeelException {
        Look.setDarkColors(false);
        UIManager.setLookAndFeel(lookBefore);
        Texts.setLanguage(Language.ENGLISH);
    }

    // The color of the words at this place of the text
    private static Color colorAt(MessageList list, int place) {
        return StyleConstants.getForeground(list.getStyledDocument().getCharacterElement(place).getAttributes());
    }

    private static void paint(MessageList list) {
        list.setSize(300, 200);
        BufferedImage picture = new BufferedImage(300, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        list.paint(pen);
        pen.dispose();
    }

    // ML01. Every message color is easy to read on the card, in the light look and in the dark look
    @Test
    void everyColorIsEasyToRead() {
        for (boolean dark : new boolean[] {false, true}) {
            for (MessageTone tone : MessageTone.values()) {
                double contrast = LookTest.contrast(tone.getColor(dark), Shade.CARD.get(dark));
                assertTrue(contrast >= 4.5, tone + " in the " + (dark ? "dark" : "light") + " look has only " + contrast);
            }
        }
    }

    // ML02. No two kinds have the same color
    @Test
    void everyKindHasItsOwnColor() {
        for (boolean dark : new boolean[] {false, true}) {
            Set<Color> colors = new HashSet<>();
            for (MessageTone tone : MessageTone.values()) {
                colors.add(tone.getColor(dark));
            }
            assertEquals(MessageTone.values().length, colors.size());
        }
    }

    // ML03. The card behind the messages is solid, so no background picture can come through and hide the words
    @Test
    void cardBehindTheMessagesIsSolid() {
        assertEquals(255, Shade.CARD.get(false).getAlpha());
        assertEquals(255, Shade.CARD.get(true).getAlpha());
    }

    // ML04. A capture is a bad thing, a piece at home is a good one, and a simple move is quiet
    @Test
    void eventsHaveTheirKind() {
        assertEquals(MessageTone.BAD, MessageTone.of(GameEventType.PIECE_CAPTURED));
        assertEquals(MessageTone.GOOD, MessageTone.of(GameEventType.PIECE_FINISHED));
        assertEquals(MessageTone.SURPRISE, MessageTone.of(GameEventType.SURPRISE_DRAWN));
        assertEquals(MessageTone.QUESTION, MessageTone.of(GameEventType.QUESTION_ASKED));
        assertEquals(MessageTone.TURN, MessageTone.of(GameEventType.TURN_PASSED));
        assertEquals(MessageTone.QUIET, MessageTone.of(GameEventType.PIECE_MOVED));
    }

    // ML05. Every message keeps its own color and stands on its own line
    @Test
    void messagesKeepTheirColors() {
        MessageList list = new MessageList();
        list.addMessage("one", MessageTone.BAD);
        list.addMessage("two", MessageTone.GOOD);

        assertEquals("one\ntwo", list.getText().replace("\r", ""));
        assertEquals(MessageTone.BAD.getColor(false), colorAt(list, 0));
        assertEquals(MessageTone.GOOD.getColor(false), colorAt(list, 5));
    }

    // ML06. After a change to the dark look the old messages get the dark colors too
    @Test
    void oldMessagesFollowTheLook() {
        MessageList list = new MessageList();
        list.addMessage("one", MessageTone.SURPRISE);
        Look.useDark(true);
        paint(list);

        assertEquals(MessageTone.SURPRISE.getColor(true), colorAt(list, 0));
    }

    // ML07. In Hebrew the lines start on the right side
    @Test
    void hebrewStartsOnTheRight() {
        Texts.setLanguage(Language.HEBREW);
        MessageList list = new MessageList();
        list.addMessage("שלום", MessageTone.QUIET);

        assertEquals(StyleConstants.ALIGN_RIGHT, StyleConstants.getAlignment(
                list.getStyledDocument().getParagraphElement(0).getAttributes()));
    }

    // ML08. A very long game does not fill the memory with old messages
    @Test
    void oldMessagesAreDropped() {
        MessageList list = new MessageList();
        for (int number = 0; number <= MessageList.MAX_MESSAGES; number++) {
            list.addMessage("message " + number, MessageTone.QUIET);
        }

        assertEquals(1, list.getMessageCount());
        assertEquals("message " + MessageList.MAX_MESSAGES, list.getText());
    }
}
