package View;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of WolfBrand, the logo of Team Wolf.
 *
 * The tests draw the badge into pictures in memory and read single pixels, no window is opened.
 * How the logo looks on the main menu, on the start screen and in the taskbar was checked by hand.
 * Every test method checks one thing only.
 */
public class WolfBrandTest {

    // BR01. The badge is a square picture of the size that was asked for
    @Test
    void badgeHasTheAskedSize() {
        BufferedImage badge = WolfBrand.badgeImage(200);

        assertEquals(200, badge.getWidth());
        assertEquals(200, badge.getHeight());
    }

    // BR02. The corner of the badge is clear, so the screen behind it shows around the round badge
    @Test
    void cornerOfBadgeIsClear() {
        assertEquals(0, WolfBrand.badgeImage(200).getRGB(0, 199) >>> 24);
    }

    // BR03. Inside the circle, away from the word, the badge has its night blue color
    @Test
    void insideOfBadgeIsNightBlue() {
        BufferedImage badge = WolfBrand.badgeImage(200);

        assertEquals(WolfBrand.BADGE_COLOR, new Color(badge.getRGB(100, 175), true));
    }

    // BR04. The window gets one icon for every size Windows may ask for
    @Test
    void windowIconsInEverySize() {
        List<Image> icons = WolfBrand.windowIcons();

        assertEquals(WolfBrand.ICON_SIZES.length, icons.size());
        for (int index = 0; index < icons.size(); index++) {
            assertEquals(WolfBrand.ICON_SIZES[index], icons.get(index).getWidth(null));
        }
    }

    // BR05. The logo is always there, with the file of the team or with the drawn badge
    @Test
    void logoIsAlwaysThere() {
        assertNotNull(WolfBrand.logoImage(64));
    }

    // BR06. A picture file that is missing gives null and no error, so the game draws its own picture
    @Test
    void missingPictureGivesNull() {
        assertNull(WolfBrand.readImage("/images/no_such_picture.png"));
    }

    // BR07. A logo needs a size of at least one pixel
    @Test
    void zeroSizeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> WolfBrand.badgeImage(0));
    }
}
