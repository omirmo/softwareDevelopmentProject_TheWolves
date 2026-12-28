package View;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollBar;
import javax.swing.JSlider;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the drawing of the text fields, the lists, the switches, the tabs, the scroll bars
 * and the sliders of our design.
 *
 * The tests paint into a picture in memory, no window is opened. Every test method checks one thing
 * only, and every test puts back the look that Java had before it.
 */
public class FieldsLookTest {

    private LookAndFeel lookBefore;

    @BeforeEach
    void useOurLook() {
        lookBefore = UIManager.getLookAndFeel();
        Look.useDark(false);
    }

    @AfterEach
    void backToTheOldLook() throws UnsupportedLookAndFeelException {
        Look.setDarkColors(false);
        UIManager.setLookAndFeel(lookBefore);
    }

    private static BufferedImage painted(JComponent component, int width, int height) {
        component.setSize(width, height);
        component.doLayout();
        BufferedImage picture = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        component.paint(pen);
        pen.dispose();
        return picture;
    }

    // FL01. Text fields and password fields have the soft box with clear corners
    @Test
    void fieldsHaveRoundCorners() {
        for (JTextField field : new JTextField[] {new JTextField(), new JPasswordField()}) {
            BufferedImage picture = painted(field, 160, 40);
            assertEquals(0, picture.getRGB(0, 0) >>> 24);
            assertEquals(Shade.FIELD.get().getRGB(), picture.getRGB(80, 20));
        }
    }

    // FL02. A list has the same box, and it also shows the item that is chosen
    @Test
    void listShowsItsItemInTheBox() {
        JComboBox<String> empty = new JComboBox<>(new String[] {" "});
        JComboBox<String> full = new JComboBox<>(new String[] {"MMMMMMM"});

        assertEquals(Shade.FIELD.get().getRGB(), painted(empty, 200, 40).getRGB(60, 20));
        assertTrue(darkPoints(painted(full, 200, 40)) > darkPoints(painted(empty, 200, 40)) + 100);
    }

    private static int darkPoints(BufferedImage picture) {
        int count = 0;
        for (int y = 0; y < picture.getHeight(); y++) {
            for (int x = 0; x < picture.getWidth(); x++) {
                Color color = new Color(picture.getRGB(x, y), true);
                if (color.getAlpha() == 255 && color.getRed() < 90) {
                    count++;
                }
            }
        }
        return count;
    }

    // FL03. After a list is painted, the rows of the open list can still show which row is chosen
    @Test
    void openListKeepsTheColorOfTheChosenRow() {
        JComboBox<String> list = new JComboBox<>(new String[] {"one", "two"});
        painted(list, 200, 40);

        JLabel row = (JLabel) list.getRenderer().getListCellRendererComponent(new JList<>(), "two", 1, true, false);
        assertTrue(row.isOpaque());
        assertTrue(row.isEnabled());
    }

    // FL04. A switch that is on is blue with its knob at the end, and off it is grey with the knob at the start
    @Test
    void switchShowsItsState() {
        JCheckBox box = new JCheckBox();
        box.setSelected(true);
        assertEquals(Color.WHITE.getRGB(), switchPicture(box).getRGB(30, 12));
        assertEquals(Shade.ACCENT_TOP.get().getRGB(), switchPicture(box).getRGB(12, 12));
        box.setSelected(false);
        assertEquals(Color.WHITE.getRGB(), switchPicture(box).getRGB(12, 12));
        assertEquals(Shade.SWITCH_OFF.get().getRGB(), switchPicture(box).getRGB(30, 12));
    }

    // FL05. In Hebrew and Arabic the knob of a switch that is on goes to the left
    @Test
    void switchTurnsAround() {
        JCheckBox box = new JCheckBox();
        box.setSelected(true);
        box.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        assertEquals(Color.WHITE.getRGB(), switchPicture(box).getRGB(12, 12));
    }

    private static BufferedImage switchPicture(JCheckBox box) {
        BufferedImage picture = new BufferedImage(42, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        UIManager.getIcon("CheckBox.icon").paintIcon(box, pen, 0, 0);
        pen.dispose();
        return picture;
    }

    // FL06. The round button of an answer is empty until it is chosen
    @Test
    void roundButtonFillsWhenChosen() {
        JRadioButton button = new JRadioButton();
        BufferedImage picture = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        UIManager.getIcon("RadioButton.icon").paintIcon(button, pen, 0, 0);
        assertEquals(Shade.CARD.get().getRGB(), picture.getRGB(5, 10));
        button.setSelected(true);
        UIManager.getIcon("RadioButton.icon").paintIcon(button, pen, 0, 0);
        pen.dispose();
        assertEquals(Shade.ACCENT_TOP.get().getRGB(), picture.getRGB(5, 10));
    }

    // FL07. All the tabs have the same width, and the chosen one is blue
    @Test
    void tabsHaveTheSameWidth() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("A", new JLabel("first"));
        tabs.addTab("A much longer name", new JLabel("second"));
        tabs.setSelectedIndex(1);
        BufferedImage picture = painted(tabs, 600, 200);

        assertEquals(tabs.getBoundsAt(0).width, tabs.getBoundsAt(1).width);
        assertTrue(tabs.getBoundsAt(0).width + tabs.getBoundsAt(1).width > 580);
        Color chosen = new Color(picture.getRGB(tabs.getBoundsAt(1).x + 8, tabs.getBoundsAt(1).y + 12));
        assertTrue(chosen.getBlue() > 180 && chosen.getRed() < 60);
    }

    // FL08. The scroll bar is thin and has no arrow buttons
    @Test
    void scrollBarIsThin() {
        assertEquals(12, new JScrollBar().getPreferredSize().width);
    }

    // FL09. The slider is blue on the side of the quiet end, on the left in English and on the right in Hebrew
    @Test
    void sliderIsBlueUpToItsKnob() {
        JSlider slider = new JSlider(0, 100, 50);
        BufferedImage english = painted(slider, 200, 40);
        slider.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        BufferedImage hebrew = painted(slider, 200, 40);

        int row = 20;
        assertEquals(Shade.ACCENT_TOP.get().getRGB(), english.getRGB(40, row));
        assertEquals(Shade.SWITCH_OFF.get().getRGB(), english.getRGB(160, row));
        assertEquals(Shade.SWITCH_OFF.get().getRGB(), hebrew.getRGB(40, row));
        assertEquals(Shade.ACCENT_TOP.get().getRGB(), hebrew.getRGB(160, row));
    }

    // FL10. In Hebrew and Arabic the tabs have the same space on both sides, like in English
    @Test
    void tabsStandInTheMiddleInHebrew() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        tabs.addTab("A", new JLabel("first"));
        tabs.addTab("B", new JLabel("second"));
        painted(tabs, 600, 200);

        // The first tab is on the right in Hebrew
        int spaceOnTheLeft = tabs.getBoundsAt(1).x;
        int spaceOnTheRight = 600 - tabs.getBoundsAt(0).x - tabs.getBoundsAt(0).width;
        assertEquals(spaceOnTheLeft, spaceOnTheRight);
    }
}