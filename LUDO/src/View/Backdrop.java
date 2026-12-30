package View;

import Model.AppSettings;
import Model.Texts;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * The backgrounds the player can choose in the Look tab of the settings window. A background
 * shows behind every screen and around the cards and the board.
 *
 * Every background is a picture of our design, with a light kind for the light look and a dark
 * kind for the dark look. The pictures are in src/images/backgrounds, in the folders light and dark,
 * and the folder small has little ones for the settings window. Plain is one calm color without a picture,
 * and it is also shown when a picture file is missing, so a missing file never stops the game.
 */
public enum Backdrop {
    PLAIN("plain"),
    // The picture shows game pieces and dice, so the player sees the name Game Pieces. The short name
    // stays wood, because the saved choices of the players already use it.
    WOOD("wood"),
    MOUNTAIN("mountain"),
    SEA("sea"),
    STARS("stars"),
    SUMMIT("summit");

    // The name of the saved choice in AppSettings
    public static final String SETTING = "look.background";
    // The background of our design, used until the player chooses another one
    public static final Backdrop FIRST = WOOD;
    private static final String FOLDER = "/images/backgrounds/";

    // The background used now. The start of the game sets the saved one.
    private static Backdrop current = FIRST;

    // The last painted picture in the size of the window, so moving the mouse does not scale it again
    private static BufferedImage fitted;
    private static String fittedName = "";

    private final String code;
    // The pictures are read from their files only when they are needed for the first time
    private BufferedImage lightPicture;
    private BufferedImage darkPicture;

    Backdrop(String code) {
        this.code = code;
    }

    /**
     * The short name that is saved, like wood.
     */
    public String getCode() {
        return code;
    }

    /**
     * The name of the background in the language of the screens.
     */
    @Override
    public String toString() {
        return Texts.get("look.background." + code);
    }

    public static Backdrop current() {
        return current;
    }

    public static void setCurrent(Backdrop backdrop) {
        if (backdrop == null) {
            throw new IllegalArgumentException("Please choose a background.");
        }
        current = backdrop;
    }

    /**
     * The background of a saved short name. A missing or unknown name gives the first background.
     */
    public static Backdrop fromCode(String code) {
        for (Backdrop backdrop : values()) {
            if (backdrop.code.equals(code)) {
                return backdrop;
            }
        }
        return FIRST;
    }

    /**
     * The background the player chose last time.
     */
    public static Backdrop saved(AppSettings settings) {
        return fromCode(settings.get(SETTING, FIRST.code));
    }

    /**
     * Paints this background over the whole area, in its light or its dark kind.
     */
    public void paint(Graphics2D pen, int width, int height, boolean dark) {
        pen.setColor(dark ? Look.DARK.getPanel() : Look.LIGHT.getPanel());
        pen.fillRect(0, 0, width, height);
        BufferedImage picture = picture(dark);
        if (picture != null && width > 0 && height > 0) {
            pen.drawImage(fit(picture, width, height, code + dark), 0, 0, null);
        }
    }

    /**
     * The little picture of this background for the settings window, or null for the plain one.
     */
    BufferedImage smallPicture(boolean dark) {
        return this == PLAIN ? null : WolfBrand.readImage(FOLDER + "small/" + (dark ? "dark/" : "light/") + code + ".jpg");
    }

    // The picture of one look, read from its file the first time
    private BufferedImage picture(boolean dark) {
        if (this == PLAIN) {
            return null;
        }
        if (dark && darkPicture == null) {
            darkPicture = WolfBrand.readImage(FOLDER + "dark/" + code + ".jpg");
        }
        if (!dark && lightPicture == null) {
            lightPicture = WolfBrand.readImage(FOLDER + "light/" + code + ".jpg");
        }
        return dark ? darkPicture : lightPicture;
    }

    // Makes the picture cover the whole area without changing its shape. What does not fit is cut from
    // the top and evenly from the two sides, because the drawings of our backgrounds stand at the bottom.
    private static BufferedImage fit(BufferedImage picture, int width, int height, String name) {
        String wanted = name + " " + width + " " + height;
        if (wanted.equals(fittedName)) {
            return fitted;
        }
        double scale = Math.max(width / (double) picture.getWidth(), height / (double) picture.getHeight());
        int drawnWidth = (int) Math.ceil(picture.getWidth() * scale);
        int drawnHeight = (int) Math.ceil(picture.getHeight() * scale);
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D pen = result.createGraphics();
        pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        pen.drawImage(picture, (width - drawnWidth) / 2, height - drawnHeight, drawnWidth, drawnHeight, null);
        pen.dispose();
        fitted = result;
        fittedName = wanted;
        return result;
    }
}
