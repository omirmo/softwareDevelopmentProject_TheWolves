package View;

import Model.Language;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the short explanations that show when the mouse rests on something.
 *
 * No window is opened. Every test method checks one thing only, and every test puts back the look
 * that Java had before it and English.
 */
public class HoverHelpTest {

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

    // HH01. The words of the explanation are inside, and signs with a meaning of their own stay plain signs
    @Test
    void wordsStayTheSame() {
        assertTrue(HoverHelp.of("Boost & more").contains("Boost &amp; more"));
        assertTrue(HoverHelp.of("1 < 2").contains("1 &lt; 2"));
    }

    // HH02. In Hebrew the lines start on the right
    @Test
    void hebrewStartsOnTheRight() {
        Texts.setLanguage(Language.HEBREW);
        assertTrue(HoverHelp.of("שלום").contains("text-align:right"));
    }

    // HH03. Without words there is no explanation, and not an empty box
    @Test
    void noWordsNoBox() {
        assertNull(HoverHelp.of(""));
        assertNull(HoverHelp.of(null));
    }

    // HH04. The explanation is easy to read in the light look and in the dark look, also on a part that is turned off
    @Test
    void easyToReadInBothLooks() {
        for (boolean dark : new boolean[] {false, true}) {
            Look.useDark(dark);
            for (String kind : new String[] {"", "Inactive"}) {
                Color words = UIManager.getColor("ToolTip.foreground" + kind);
                Color box = UIManager.getColor("ToolTip.background" + kind);
                assertTrue(LookTest.contrast(words, box) >= 7, kind + " " + dark);
            }
        }
    }

    // HH05. The lines get wider when the window grows, like the letters
    @Test
    void linesGrowWithTheWindow() {
        float before = UiScale.getCurrentFactor();
        try {
            UiScale.setCurrentFactor(1f);
            String small = HoverHelp.of("text");
            UiScale.setCurrentFactor(2f);
            assertTrue(small.contains("width:250px"));
            assertTrue(HoverHelp.of("text").contains("width:500px"));
            assertEquals(2f, UiScale.getCurrentFactor());
        } finally {
            UiScale.setCurrentFactor(before);
        }
    }
}
