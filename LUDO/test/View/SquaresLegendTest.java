package View;

import Model.QuestionDifficulty;
import Model.Texts;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the list of the special squares next to the board.
 *
 * No window is opened. Every test method checks one thing only.
 */
public class SquaresLegendTest {

    private final SquaresLegend legend = new SquaresLegend();

    private static List<JLabel> labelsOf(Container container) {
        List<JLabel> labels = new ArrayList<>();
        for (Component part : container.getComponents()) {
            if (part instanceof JLabel) {
                labels.add((JLabel) part);
            } else if (part instanceof Container) {
                labels.addAll(labelsOf((Container) part));
            }
        }
        return labels;
    }

    private JLabel entryOf(String text) {
        for (JLabel label : labelsOf(legend)) {
            if (label.getText().equals(text)) {
                return label;
            }
        }
        return null;
    }

    // SQ01. Every square of the list has a sign next to its words
    @Test
    void everySquareHasASign() {
        List<String> withoutSign = new ArrayList<>();
        for (JLabel label : labelsOf(legend)) {
            if (label.getIcon() == null) {
                withoutSign.add(label.getText());
            }
        }
        assertEquals(List.of(), withoutSign);
    }

    // SQ02. The list explains the start square, the safe square, the surprise square and the arrow
    @Test
    void listExplainsTheSpecialSquares() {
        List<String> words = new ArrayList<>();
        labelsOf(legend).forEach(label -> words.add(label.getText()));
        assertTrue(words.containsAll(List.of(Texts.get("gp.legendStart"), Texts.get("gp.legendSafe"),
                Texts.get("gp.legendSurprise"), Texts.get("gp.legendArrow"))));
    }

    // SQ03. The sign of a question level has the same color as its squares on the board
    @Test
    void levelHasTheColorOfItsSquares() {
        BufferedImage picture = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        entryOf(QuestionDifficulty.HARD.getDisplayName()).getIcon().paintIcon(legend, pen, 0, 0);
        pen.dispose();
        assertEquals(ColorPalette.lightColorFor(QuestionDifficulty.HARD).getRGB(), picture.getRGB(6, 6));
    }
}
