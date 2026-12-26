package View;

import Model.AppSettings;
import Model.Texts;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Random;

/**
 * The backgrounds the player can choose in the Look tab of the settings window. A background
 * shows behind every screen and around the board.
 *
 * Every background is drawn by the game itself, so it fits any window size and needs no picture
 * file. Each one has a light kind for the light look and a dark kind for the dark look. The light
 * kinds are pale, so black text on them is easy to read, and the dark kinds are dark for light text.
 * Plain is the normal look of the screens, it draws nothing special.
 */
public enum Backdrop {
    PLAIN("plain"),
    WOOD("wood"),
    SEA("sea"),
    STARS("stars");

    // The name of the saved choice in AppSettings
    public static final String SETTING = "look.background";
    // The stars always stand in the same places, so the sky does not jump when the window repaints
    private static final int STAR_COUNT = 90;
    private static final long STAR_PLACES_SEED = 7L;

    // The background used now. The start of the game sets the saved one.
    private static Backdrop current = PLAIN;

    private final String code;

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
     * The background of a saved short name. A missing or unknown name gives the plain background.
     */
    public static Backdrop fromCode(String code) {
        for (Backdrop backdrop : values()) {
            if (backdrop.code.equals(code)) {
                return backdrop;
            }
        }
        return PLAIN;
    }

    /**
     * The background the player chose last time.
     */
    public static Backdrop saved(AppSettings settings) {
        return fromCode(settings.get(SETTING, PLAIN.code));
    }

    /**
     * Paints this background over the whole area, in its light or its dark kind.
     */
    public void paint(Graphics2D pen, int width, int height, boolean dark) {
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        switch (this) {
            case WOOD:
                paintWood(pen, width, height, dark);
                break;
            case SEA:
                paintSea(pen, width, height, dark);
                break;
            case STARS:
                paintStars(pen, width, height, dark);
                break;
            default:
                pen.setColor(dark ? Look.DARK.getPanel() : Look.LIGHT.getPanel());
                pen.fillRect(0, 0, width, height);
        }
    }

    // Wide planks side by side, each a little lighter or darker, with thin wavy grain lines
    private static void paintWood(Graphics2D pen, int width, int height, boolean dark) {
        Color plank = dark ? new Color(66, 50, 38) : new Color(236, 222, 198);
        Color grain = dark ? new Color(54, 40, 30) : new Color(222, 204, 174);
        int plankWidth = Math.max(60, width / 9);
        for (int left = 0, number = 0; left < width; left += plankWidth, number++) {
            // Every second plank is a little darker, so the planks can be told apart
            pen.setColor(number % 2 == 0 ? plank : mix(plank, grain, 0.35));
            pen.fillRect(left, 0, plankWidth, height);
            pen.setColor(grain);
            pen.setStroke(new BasicStroke(1.2f));
            for (int line = 1; line <= 3; line++) {
                double x = left + plankWidth * line / 4.0;
                Path2D.Double grainLine = new Path2D.Double();
                grainLine.moveTo(x, 0);
                for (int y = 0; y <= height; y += 40) {
                    grainLine.lineTo(x + Math.sin((y + number * 70 + line * 25) / 60.0) * 4, y);
                }
                pen.draw(grainLine);
            }
            // A thin gap between two planks
            pen.drawLine(left, 0, left, height);
        }
    }

    // A calm sea, lighter at the top and deeper at the bottom, with soft waves
    private static void paintSea(Graphics2D pen, int width, int height, boolean dark) {
        Color top = dark ? new Color(18, 40, 62) : new Color(222, 239, 250);
        Color bottom = dark ? new Color(10, 26, 44) : new Color(196, 224, 244);
        pen.setPaint(new GradientPaint(0, 0, top, 0, height, bottom));
        pen.fillRect(0, 0, width, height);
        pen.setColor(dark ? new Color(30, 60, 88) : new Color(176, 210, 236));
        pen.setStroke(new BasicStroke(1.5f));
        for (int y = 30; y < height; y += 46) {
            Path2D.Double wave = new Path2D.Double();
            wave.moveTo(0, y);
            for (int x = 0; x <= width; x += 12) {
                wave.lineTo(x, y + Math.sin((x + y * 3) / 38.0) * 5);
            }
            pen.draw(wave);
        }
    }

    // A sky with small stars. At night the sky is dark blue with white stars, by day pale with soft stars.
    private static void paintStars(Graphics2D pen, int width, int height, boolean dark) {
        pen.setColor(dark ? new Color(16, 18, 38) : new Color(238, 235, 250));
        pen.fillRect(0, 0, width, height);
        Random places = new Random(STAR_PLACES_SEED);
        for (int star = 0; star < STAR_COUNT; star++) {
            int x = (int) (places.nextDouble() * width);
            int y = (int) (places.nextDouble() * height);
            int size = 2 + places.nextInt(3);
            boolean bright = places.nextInt(4) == 0;
            if (dark) {
                pen.setColor(bright ? new Color(214, 218, 244) : new Color(128, 134, 170));
            } else {
                pen.setColor(bright ? new Color(196, 186, 232) : new Color(216, 210, 240));
            }
            pen.fillOval(x, y, size, size);
        }
    }

    // A color between two colors. Part 0 gives the first color and part 1 the second.
    private static Color mix(Color first, Color second, double part) {
        return new Color((int) Math.round(first.getRed() + (second.getRed() - first.getRed()) * part),
                (int) Math.round(first.getGreen() + (second.getGreen() - first.getGreen()) * part),
                (int) Math.round(first.getBlue() + (second.getBlue() - first.getBlue()) * part));
    }
}