package View;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.TitledBorder;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of UiScale, the class that makes the screens grow with the window.
 *
 * Before every test there is a new label with a font of size 12 inside two panels,
 * the same way the labels of our screens sit inside panels.
 * Every test method checks one thing only.
 * The class is public so the suite in the Model package can run it.
 */
public class UiScaleTest {

    private static final Font FIRST_FONT = new Font("Dialog", Font.PLAIN, 12);

    private JPanel outerPanel;
    private JPanel innerPanel;
    private JLabel label;

    @BeforeEach
    void createLabelInsidePanels() {
        label = new JLabel("Roll the dice");
        label.setFont(FIRST_FONT);
        innerPanel = new JPanel();
        innerPanel.add(label);
        outerPanel = new JPanel();
        outerPanel.add(innerPanel);
    }

    // The factor of the main window is shared, so every test leaves it back at 1
    @AfterEach
    void putFactorBack() {
        UiScale.setCurrentFactor(1f);
    }

    // UI01. A window of the design size has the factor 1
    @Test
    void designSizeHasFactorOne() {
        assertEquals(1f, UiScale.factorFor(1200, 680));
    }

    // UI02. A window smaller than the design size also has the factor 1, so its text never gets smaller
    @Test
    void smallWindowIsNotMadeSmaller() {
        assertEquals(1f, UiScale.factorFor(600, 340));
    }

    // UI03. A window twice as wide and twice as high has the factor 2
    @Test
    void doubleWindowHasFactorTwo() {
        assertEquals(2f, UiScale.factorFor(2400, 1360));
    }

    // UI04. A wide but low window is decided by its height, so the screens do not overflow
    @Test
    void wideLowWindowIsDecidedByHeight() {
        assertEquals(1f, UiScale.factorFor(3600, 680));
    }

    // UI05. A very big window never has a factor above 3
    @Test
    void factorNeverPassesThree() {
        assertEquals(3f, UiScale.factorFor(10000, 10000));
    }

    // UI06. A 4K screen is twice a Full HD screen
    @Test
    void fourKScreenHasFactorTwo() {
        assertEquals(2f, UiScale.screenFactor(3840, 2160));
    }

    // UI07. On a Full HD screen the window starts with the design size
    @Test
    void fullHdStartsWithDesignSize() {
        assertEquals(new Dimension(1200, 680), UiScale.startSize(1920, 1080));
    }

    // UI08. On a 4K screen the window starts twice as big, so it looks the same as on Full HD
    @Test
    void fourKStartsTwiceAsBig() {
        assertEquals(new Dimension(2400, 1360), UiScale.startSize(3840, 2160));
    }

    // UI09. On a small screen the window starts at nine tenths of the screen and not bigger
    @Test
    void smallScreenStartsInsideTheScreen() {
        assertEquals(new Dimension(921, 540), UiScale.startSize(1024, 600));
    }

    // UI10. The factor 2 makes a font of size 12 into size 24
    @Test
    void fontGrowsWithTheFactor() {
        UiScale.apply(label, 2f);

        assertEquals(24f, label.getFont().getSize2D());
    }

    // UI11. Scaling twice with the same factor does not make the text grow twice
    @Test
    void sameFactorTwiceDoesNotGrowTwice() {
        UiScale.apply(label, 2f);
        UiScale.apply(label, 2f);

        assertEquals(24f, label.getFont().getSize2D());
    }

    // UI12. Going back to the factor 1 gives back the first font size
    @Test
    void factorOneGivesBackTheFirstSize() {
        UiScale.apply(label, 2f);
        UiScale.apply(label, 1f);

        assertEquals(12f, label.getFont().getSize2D());
    }

    // UI13. A label inside two panels is scaled too, when only the outer panel is given
    @Test
    void labelInsidePanelsIsScaled() {
        UiScale.apply(outerPanel, 2f);

        assertEquals(24f, label.getFont().getSize2D());
    }

    // UI14. A fixed preferred size grows with the factor
    @Test
    void preferredSizeGrows() {
        label.setPreferredSize(new Dimension(100, 40));
        UiScale.apply(label, 2f);

        assertEquals(new Dimension(200, 80), label.getPreferredSize());
    }

    // UI15. A component without a fixed preferred size still has no fixed size after scaling
    @Test
    void preferredSizeIsNotFixedWhenItWasNotFixed() {
        UiScale.apply(label, 2f);

        assertEquals(false, label.isPreferredSizeSet());
    }

    // UI16. A maximum size that means no limit stays without a limit
    @Test
    void maximumSizeWithoutLimitStays() {
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        UiScale.apply(label, 2f);

        assertEquals(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE), label.getMaximumSize());
    }

    // UI17. A small maximum size grows with the factor, so a button keeps its shape
    @Test
    void smallMaximumSizeGrows() {
        label.setMaximumSize(new Dimension(150, 30));
        UiScale.apply(label, 2f);

        assertEquals(new Dimension(300, 60), label.getMaximumSize());
    }

    // UI18. The rows of a table get higher with the factor, so the bigger text still fits
    @Test
    void tableRowsGetHigher() {
        JTable table = new JTable(3, 2);
        table.setRowHeight(20);
        UiScale.apply(table, 2f);

        assertEquals(40, table.getRowHeight());
    }

    // UI19. The title of a titled border grows with the factor
    @Test
    void borderTitleGrows() {
        TitledBorder border = BorderFactory.createTitledBorder("Players");
        border.setTitleFont(FIRST_FONT);
        innerPanel.setBorder(border);
        UiScale.apply(outerPanel, 2f);

        assertEquals(24f, border.getTitleFont().getSize2D());
    }

    // UI20. A fixed empty space between buttons grows with the factor
    @Test
    void emptySpaceGrows() {
        Component space = Box.createRigidArea(new Dimension(0, 10));
        UiScale.apply(space, 2f);

        assertEquals(new Dimension(0, 20), space.getPreferredSize());
    }

    // UI21. An empty space that may stretch keeps no limit on its stretching
    @Test
    void stretchingSpaceKeepsNoLimit() {
        Component space = Box.createVerticalGlue();
        Dimension firstMaximum = space.getMaximumSize();
        UiScale.apply(space, 2f);

        assertEquals(firstMaximum, space.getMaximumSize());
    }

    // UI22. Scaling an empty space twice with the same factor does not make it grow twice
    @Test
    void emptySpaceDoesNotGrowTwice() {
        Component space = Box.createRigidArea(new Dimension(0, 10));
        UiScale.apply(space, 2f);
        UiScale.apply(space, 2f);

        assertEquals(new Dimension(0, 20), space.getPreferredSize());
    }

    // UI23. The factor of the main window is kept for the small windows that open later
    @Test
    void currentFactorIsKept() {
        UiScale.setCurrentFactor(2f);

        assertEquals(2f, UiScale.getCurrentFactor());
    }

    // UI24. A tall empty space keeps its largest height equal to its height when it grows
    @Test
    void tallSpaceKeepsItsSizesInOrder() {
        Component space = Box.createVerticalStrut(10);

        UiScale.apply(space, 2f);

        assertEquals(20, space.getMaximumSize().height);
    }

    // UI25. A table column with a fixed largest width grows with the factor, so its words are not cut
    @Test
    void tableColumnWidthGrows() {
        JTable table = new JTable(1, 2);
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        UiScale.apply(table, 2f);

        assertEquals(100, table.getColumnModel().getColumn(0).getMaxWidth());
    }
}
