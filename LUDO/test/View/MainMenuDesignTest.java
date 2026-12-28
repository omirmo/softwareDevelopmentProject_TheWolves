package View;

import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the main menu of our design, the big logo, the buttons with their icons and the
 * switch between light and dark in the corner.
 *
 * No window is opened, the menu only gets a size. Every test method checks one thing only.
 */
public class MainMenuDesignTest {

    // The factor of the window goes back to normal, so the other tests get the sizes they expect
    @AfterEach
    void backToTheNormalSize() {
        UiScale.setCurrentFactor(1f);
    }

    private static MainMenuPanel menuOfSize(int width, int height) {
        MainMenuPanel menu = new MainMenuPanel();
        menu.setSize(width, height);
        layOut(menu);
        return menu;
    }

    // Without a window nobody asks the panels to place their parts, so the test does it
    private static void layOut(Container container) {
        container.doLayout();
        for (Component part : container.getComponents()) {
            if (part instanceof Container) {
                layOut((Container) part);
            }
        }
    }

    private static <C extends Component> List<C> partsOf(Container container, Class<C> kind) {
        List<C> parts = new ArrayList<>();
        for (Component part : container.getComponents()) {
            if (kind.isInstance(part)) {
                parts.add(kind.cast(part));
            }
            if (part instanceof Container) {
                parts.addAll(partsOf((Container) part, kind));
            }
        }
        return parts;
    }

    private static List<JButton> wordButtonsOf(MainMenuPanel menu) {
        List<JButton> buttons = partsOf(menu, JButton.class);
        buttons.removeIf(button -> button.getText().isEmpty());
        return buttons;
    }

    // MM01. Every button of the menu has its own icon, no icon is used twice
    @Test
    void everyButtonHasItsOwnIcon() {
        List<LineIcon.Sign> signs = new ArrayList<>();
        for (JButton button : wordButtonsOf(new MainMenuPanel())) {
            LineIcon.Sign sign = ((LineIcon) button.getIcon()).getSign();
            assertFalse(signs.contains(sign));
            signs.add(sign);
        }
        assertEquals(6, signs.size());
    }

    // MM02. Only New Game is blue, because it is the important button
    @Test
    void onlyNewGameIsImportant() {
        for (JButton button : wordButtonsOf(new MainMenuPanel())) {
            boolean isNewGame = button.getText().equals(Texts.get("menu.newGame"));
            assertEquals(isNewGame, ButtonLook.kindOf(button) == ButtonLook.Kind.IMPORTANT);
        }
    }

    // MM03. In the smallest window the logo gets smaller and all the buttons still fit
    @Test
    void everythingFitsInTheSmallestWindow() {
        MainMenuPanel menu = menuOfSize(884, 561);
        for (JButton button : wordButtonsOf(menu)) {
            Point place = SwingUtilities.convertPoint(button, 0, 0, menu);
            assertTrue(place.y >= 0 && place.y + button.getHeight() <= 561);
            assertEquals(46, button.getHeight());
        }
        assertTrue(partsOf(menu, BrandMark.class).get(0).getHeight() >= 80);
    }

    // MM04. The switch is in the top corner and does not cover a button or the logo
    @Test
    void switchIsInTheTopCorner() {
        MainMenuPanel menu = menuOfSize(1184, 641);
        ThemeSwitch themeSwitch = partsOf(menu, ThemeSwitch.class).get(0);
        Point place = SwingUtilities.convertPoint(themeSwitch, 0, 0, menu);

        assertEquals(14, place.y);
        assertEquals(1184 - 18, place.x + themeSwitch.getWidth());
        // A click in the middle of the switch really reaches it
        assertEquals(themeSwitch, menu.findComponentAt(place.x + 40, place.y + 20));
    }

    // MM05. A big picture that is made small keeps its thin lines as a soft grey and does not lose them
    @Test
    void smallPicturesStaySmooth() {
        BufferedImage stripes = new BufferedImage(640, 640, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = stripes.createGraphics();
        pen.setColor(Color.WHITE);
        pen.fillRect(0, 0, 640, 640);
        pen.setColor(Color.BLACK);
        // Every second column is black, so every point of the small picture must be about half as bright
        for (int x = 0; x < 640; x += 2) {
            pen.fillRect(x, 0, 1, 640);
        }
        pen.dispose();

        BufferedImage small = WolfBrand.fitInSquare(stripes, 40);
        for (int x = 2; x < 38; x++) {
            int bright = small.getRGB(x, 20) & 0xFF;
            assertTrue(bright > 100 && bright < 155, "point " + x + " has " + bright);
        }
    }
}
