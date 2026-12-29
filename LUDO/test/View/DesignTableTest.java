package View;

import Model.QuestionDifficulty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JViewport;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the table of our design, with its badges, its long texts and its chosen row.
 *
 * The table is painted into a picture in memory, no window is opened. Every test method checks one
 * thing only.
 */
public class DesignTableTest {

    private static final String LONG_TEXT = "A fixed time box in which the team builds a usable increment, and it is "
            + "never longer than one month, so the team learns from every one of them";

    private DefaultTableModel model;
    private DesignTable table;

    @BeforeEach
    void makeATable() {
        model = new DefaultTableModel(new String[] {"ID", "Level", "Question"}, 0);
        model.addRow(new Object[] {1, QuestionDifficulty.EASY, "Short"});
        model.addRow(new Object[] {2, QuestionDifficulty.HARD, LONG_TEXT});
        model.addRow(new Object[] {3, null, "Short"});
        table = new DesignTable(model, 32, 2);
        table.setSize(400, 300);
        table.doLayout();
    }

    private Component cell(int row, int column) {
        return table.prepareRenderer(table.getCellRenderer(row, column), row, column);
    }

    private BufferedImage painted() {
        BufferedImage picture = new BufferedImage(400, 300, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        table.paint(pen);
        pen.dispose();
        return picture;
    }

    // True when this color is found somewhere in the given row of the picture
    private boolean hasColor(BufferedImage picture, int row, Color color) {
        int top = table.getCellRect(row, 0, true).y;
        for (int y = top; y < top + table.getRowHeight(row); y++) {
            for (int x = 0; x < picture.getWidth(); x++) {
                if (picture.getRGB(x, y) == color.getRGB()) {
                    return true;
                }
            }
        }
        return false;
    }

    // DT01. A row with a long text is higher than the other rows, so the whole text is seen
    @Test
    void longTextMakesItsRowHigher() {
        assertTrue(table.getRowHeight(1) > 2 * table.getRowHeight(0));
    }

    // DT02. A row with short texts has the height the table was made with
    @Test
    void shortTextKeepsTheRowHeight() {
        assertEquals(32, table.getRowHeight(0));
    }

    // DT03. In a wider table the long text needs fewer lines, so its row gets lower again
    @Test
    void widerTableHasLowerRows() {
        int before = table.getRowHeight(1);
        table.setSize(1200, 300);
        table.doLayout();
        assertTrue(table.getRowHeight(1) < before);
    }

    // DT04. The easy level is a badge in the light green of the easy question squares
    @Test
    void levelIsABadge() {
        assertTrue(hasColor(painted(), 0, ColorPalette.lightColorFor(QuestionDifficulty.EASY)));
    }

    // DT05. The words of a level are the name of the level
    @Test
    void badgeHasTheNameOfTheLevel() {
        assertEquals(QuestionDifficulty.HARD.getDisplayName(), ((JLabel) cell(1, 1)).getText());
    }

    // DT06. A cell without a value shows a dash
    @Test
    void emptyCellShowsADash() {
        assertEquals("\u2014", ((JLabel) cell(2, 1)).getText());
    }

    // DT07. The chosen row gets its own background
    @Test
    void chosenRowHasItsOwnColor() {
        assertFalse(hasColor(painted(), 0, Shade.CHOSEN_ROW.get()));
        table.setRowSelectionInterval(0, 0);
        assertTrue(hasColor(painted(), 0, Shade.CHOSEN_ROW.get()));
    }

    // DT08. The values of the gold column are bold and the values of the others are not
    @Test
    void goldColumnIsBold() {
        assertFalse(cell(0, 0).getFont().isBold());
        table.setGoldColumn(0);
        assertTrue(cell(0, 0).getFont().isBold());
    }

    // DT09. A narrow column stays as wide as its values, also in a very wide table
    @Test
    void narrowColumnDoesNotGrow() {
        table.setSize(1200, 300);
        table.doLayout();
        int before = table.getColumnModel().getColumn(0).getWidth();
        table.setNarrowColumns(0);
        table.doLayout();
        assertNotEquals(before, table.getColumnModel().getColumn(0).getWidth());
        assertEquals(table.getColumnModel().getColumn(0).getMinWidth(), table.getColumnModel().getColumn(0).getWidth());
    }

    // DT10. In a place that is too narrow the table keeps the width of its values and can move to the sides
    @Test
    void narrowPlaceDoesNotCutValues() {
        JViewport place = new JViewport();
        place.setView(table);
        place.setSize(60, 300);
        assertFalse(table.getScrollableTracksViewportWidth());
        place.setSize(900, 300);
        assertTrue(table.getScrollableTracksViewportWidth());
    }
}
