package View;

import Model.GameEventType;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the colored messages next to the board.
 *
 * The main thing we check is that every color is easy to read in the light look and in the dark look.
 * No window is opened. Every test method checks one thing only.
 */
public class MessageListTest {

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
}
