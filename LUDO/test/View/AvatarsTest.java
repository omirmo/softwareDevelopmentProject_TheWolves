package View;

import Model.DifficultyLevel;
import Model.Language;
import Model.Player;
import Model.PlayerColor;
import Model.Texts;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of Avatars, the pictures the players choose on the setup screen, and of the avatar
 * the player keeps in the model.
 *
 * The tests draw the avatars into pictures in memory and read single pixels, no window is opened.
 * How the avatars look on the setup screen and in the game was checked by hand.
 * Every test method checks one thing only, and every test puts English back at the end.
 */
public class AvatarsTest {

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // AV01. A drawn avatar is a square of the asked size with clear corners, so it looks round
    @Test
    void drawnAvatarHasTheAskedSizeAndClearCorners() {
        BufferedImage avatar = Avatars.drawnImage(1, 100);

        assertEquals(100, avatar.getWidth());
        assertEquals(100, avatar.getHeight());
        assertEquals(0, avatar.getRGB(0, 0) >>> 24);
    }

    // AV02. Every avatar has its own background color low in the circle, below the head
    @Test
    void everyAvatarHasItsOwnBackground() {
        Set<Integer> colors = new HashSet<>();
        for (int number = 1; number <= Avatars.COUNT; number++) {
            int pixel = Avatars.drawnImage(number, 100).getRGB(50, 92);
            assertEquals(Avatars.BACKGROUND[number - 1], new Color(pixel));
            colors.add(pixel);
        }

        assertEquals(Avatars.COUNT, colors.size());
    }

    // AV03. The four rows of the setup screen start with four different avatars
    @Test
    void setupRowsStartWithDifferentAvatars() {
        Set<Integer> defaults = new HashSet<>();
        for (int row = 0; row < 4; row++) {
            defaults.add(Avatars.defaultFor(row));
        }

        assertEquals(4, defaults.size());
        assertEquals(1, Avatars.defaultFor(0));
    }

    // AV04. A number that is not an avatar is read as avatar 1, a real number stays as it is
    @Test
    void wrongNumberIsReadAsTheFirstAvatar() {
        assertEquals(1, Avatars.checked(0));
        assertEquals(1, Avatars.checked(Avatars.COUNT + 1));
        assertEquals(5, Avatars.checked(5));
    }

    // AV05. The avatar is the picture file of the team, or the drawing when the file is missing.
    // A wrong number shows avatar 1
    @Test
    void avatarIsTheFileOrTheDrawing() {
        BufferedImage file = WolfBrand.readImage(Avatars.IMAGE_PATH + "3.png");
        BufferedImage expected = file == null ? Avatars.drawnImage(3, 40) : WolfBrand.fitInSquare(file, 40);

        assertEquals(expected.getRGB(20, 37), Avatars.image(3, 40).getRGB(20, 37));
        assertEquals(Avatars.image(1, 40).getRGB(20, 37), Avatars.image(99, 40).getRGB(20, 37));
    }

    // AV06. A new player has the default avatar until another one is chosen
    @Test
    void newPlayerHasTheDefaultAvatar() {
        Player player = new Player("Dana", PlayerColor.GREEN);

        assertEquals(Player.DEFAULT_AVATAR, player.getAvatarNumber());
    }

    // AV07. The player keeps the chosen avatar, and a number below 1 gives the default avatar
    @Test
    void playerKeepsTheChosenAvatar() {
        Player player = new Player("Dana", PlayerColor.GREEN);
        player.setAvatarNumber(3);
        assertEquals(3, player.getAvatarNumber());

        player.setAvatarNumber(0);
        assertEquals(Player.DEFAULT_AVATAR, player.getAvatarNumber());
    }

    // AV08. Every avatar has its own name in English, in Hebrew and in Arabic
    @Test
    void everyAvatarHasANameInEveryLanguage() {
        for (Language language : Language.values()) {
            Texts.setLanguage(language);
            Set<String> names = new HashSet<>();
            for (int number = 1; number <= Avatars.COUNT; number++) {
                String name = Avatars.name(number);
                assertFalse(name.startsWith("look."), "no text for " + name);
                names.add(name);
            }
            assertEquals(Avatars.COUNT, names.size());
        }
    }

    // AV09. The list to choose from holds all the avatars and starts on the asked one
    @Test
    void choiceBoxHoldsAllAvatars() {
        JComboBox<Integer> box = Avatars.newChoiceBox(3);

        assertEquals(Avatars.COUNT, box.getItemCount());
        assertEquals(3, box.getSelectedItem());
    }

    // AV10. Every line of the list shows the picture of the avatar and its name
    @Test
    void choiceLineShowsPictureAndName() {
        JComboBox<Integer> box = Avatars.newChoiceBox(2);
        JLabel line = (JLabel) box.getRenderer().getListCellRendererComponent(new JList<>(), 2, 1, false, false);

        assertEquals("Snow wolf", line.getText());
        assertNotNull(line.getIcon());
        assertEquals(Avatars.CHOICE_SIZE, line.getIcon().getIconWidth());
    }

    // AV11. On the setup screen every row starts with its own avatar
    @Test
    void setupScreenGivesEveryRowAnAvatar() {
        GameSetupPanel setup = new GameSetupPanel();
        Set<Integer> chosen = new HashSet<>();
        for (int row = 0; row < 4; row++) {
            chosen.add(setup.getAvatarForPlayer(row));
        }

        assertEquals(4, chosen.size());
        assertTrue(chosen.contains(Avatars.defaultFor(0)));
    }

    // AV12. The avatar next to the board fills its place at every size of the window
    @Test
    void avatarViewShowsTheChosenAvatar() {
        AvatarView view = new AvatarView(40);
        view.showAvatar(4);
        view.setSize(40, 40);
        BufferedImage picture = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
        view.paint(picture.createGraphics());

        assertEquals(Avatars.image(4, 40).getRGB(20, 20), picture.getRGB(20, 20));
    }

    // AV13. Number 0, after the end of the game, shows no avatar
    @Test
    void numberZeroShowsNoAvatar() {
        AvatarView view = new AvatarView(40);
        view.showAvatar(4);
        view.showAvatar(0);
        view.setSize(40, 40);
        BufferedImage picture = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
        view.paint(picture.createGraphics());

        assertEquals(0, picture.getRGB(20, 20));
    }

    // AV14. Every row of the ranking at the end of the game shows the avatar of its player
    @Test
    void rankingShowsAnAvatarForEveryPlayer() {
        Player dana = new Player("Dana", PlayerColor.GREEN);
        Player omer = new Player("Omer", PlayerColor.YELLOW);
        omer.setAvatarNumber(2);
        ResultsPanel results = new ResultsPanel();
        results.showResults(DifficultyLevel.EASY, "00:05:00", List.of(dana, omer));

        assertEquals(2, countAvatars(results));
    }

    // Counts the labels inside the screen that show a picture of the size of a ranking avatar
    private static int countAvatars(Container container) {
        int found = 0;
        for (Component part : container.getComponents()) {
            if (part instanceof JLabel && ((JLabel) part).getIcon() != null
                    && ((JLabel) part).getIcon().getIconWidth() == Avatars.RESULT_SIZE) {
                found++;
            }
            if (part instanceof Container) {
                found += countAvatars((Container) part);
            }
        }
        return found;
    }
}
