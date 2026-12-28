package View;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * The brand of Team Wolf. It is the logo on the main menu, on the start screen and the icon of the window.
 *
 * The team can put its own logo in the file logo.png in the images folder inside src. When that
 * file is there, every place uses it. Until then the game draws a round badge with two ears and
 * the word WOLF, so the brand is always shown and the game never needs the file.
 */
public final class WolfBrand {

    // Where the game looks for the logo of the team, inside the src folder
    public static final String LOGO_FILE = "/images/logo.png";
    // The deep night blue of the badge and the silver of its ring and ears
    static final Color BADGE_COLOR = new Color(38, 50, 72);
    static final Color RING_COLOR = new Color(176, 190, 205);
    // The sizes of the window icon. Windows picks the one that fits the title bar and the taskbar.
    static final int[] ICON_SIZES = {16, 24, 32, 48, 64, 128};
    // Below this size the word WOLF cannot be read, so the badge shows only the letter W
    private static final int SMALLEST_SIZE_FOR_WORD = 40;

    // The logo file is read once. These two remember the result, also when the file is missing.
    private static BufferedImage logoFromFile;
    private static boolean logoFileChecked = false;

    // Nobody creates an object of this class, it only holds the methods below
    private WolfBrand() {
    }

    /**
     * Reads an image from the src folder, or returns null when the file is missing or broken.
     * A missing image is never an error, the game then draws its own picture instead.
     */
    static BufferedImage readImage(String path) {
        try (InputStream input = WolfBrand.class.getResourceAsStream(path)) {
            if (input == null) {
                return null;
            }
            return ImageIO.read(input);
        } catch (IOException | IllegalArgumentException brokenFile) {
            return null;
        }
    }

    // The logo of the team, or null while the team has not added the file yet
    private static synchronized BufferedImage logoFromFile() {
        if (!logoFileChecked) {
            logoFromFile = readImage(LOGO_FILE);
            logoFileChecked = true;
        }
        return logoFromFile;
    }

    /**
     * The logo as a square picture of the given size. It is the file of the team when there is
     * one, and the drawn badge otherwise. A logo that is not square keeps its shape in the middle.
     */
    public static BufferedImage logoImage(int size) {
        BufferedImage file = logoFromFile();
        if (file == null) {
            return badgeImage(size);
        }
        return fitInSquare(file, size);
    }

    /**
     * Makes a square picture of the given size from a picture file. A picture that is not square
     * keeps its shape in the middle, and the rest of the square stays clear.
     */
    static BufferedImage fitInSquare(BufferedImage file, int size) {
        BufferedImage image = newSquareImage(size);
        Graphics2D pen = smoothPen(image);
        // A big picture that gets small in one step loses points and looks rough. So it is made
        // half as big again and again, and only the last small step brings it to its size.
        while (file.getWidth() > 2 * size && file.getHeight() > 2 * size) {
            file = halfOf(file);
        }
        double scale = Math.min(size / (double) file.getWidth(), size / (double) file.getHeight());
        int width = (int) Math.round(file.getWidth() * scale);
        int height = (int) Math.round(file.getHeight() * scale);
        pen.drawImage(file, (size - width) / 2, (size - height) / 2, width, height, null);
        pen.dispose();
        return image;
    }

    // The same picture in half of its size
    private static BufferedImage halfOf(BufferedImage picture) {
        int width = Math.max(1, picture.getWidth() / 2);
        int height = Math.max(1, picture.getHeight() / 2);
        BufferedImage half = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = half.createGraphics();
        pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        pen.drawImage(picture, 0, 0, width, height, null);
        pen.dispose();
        return half;
    }

    /**
     * The badge the game draws itself, a round night blue badge with a silver ring, two ears on
     * top like the head of a wolf, and the word WOLF in the middle.
     */
    static BufferedImage badgeImage(int size) {
        BufferedImage image = newSquareImage(size);
        Graphics2D pen = smoothPen(image);
        // The circle sits a little low, so the two ears fit above it inside the picture
        double diameter = size * 0.84;
        double left = (size - diameter) / 2;
        double top = size - diameter - size * 0.02;
        drawEar(pen, left + diameter * 0.12, top + diameter * 0.32, left + diameter * 0.22, top - size * 0.10,
                left + diameter * 0.44, top + diameter * 0.10);
        drawEar(pen, left + diameter * 0.88, top + diameter * 0.32, left + diameter * 0.78, top - size * 0.10,
                left + diameter * 0.56, top + diameter * 0.10);
        pen.setColor(BADGE_COLOR);
        pen.fillOval((int) left, (int) top, (int) diameter, (int) diameter);
        pen.setColor(RING_COLOR);
        float ringWidth = Math.max(1f, size / 22f);
        pen.setStroke(new BasicStroke(ringWidth));
        pen.drawOval((int) (left + ringWidth), (int) (top + ringWidth), (int) (diameter - 2 * ringWidth),
                (int) (diameter - 2 * ringWidth));

        String word = size < SMALLEST_SIZE_FOR_WORD ? "W" : "WOLF";
        // The word fills about two thirds of the badge, whatever the size of the picture
        int fontSize = Math.max(6, (int) (diameter * (word.length() == 1 ? 0.6 : 0.25)));
        pen.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        FontMetrics metrics = pen.getFontMetrics();
        int textX = (int) (left + (diameter - metrics.stringWidth(word)) / 2);
        int textY = (int) (top + (diameter - metrics.getHeight()) / 2 + metrics.getAscent());
        pen.setColor(Color.WHITE);
        pen.drawString(word, textX, textY);
        pen.dispose();
        return image;
    }

    // One silver ear, a triangle with its tip pointing up
    private static void drawEar(Graphics2D pen, double x1, double y1, double tipX, double tipY, double x2, double y2) {
        Polygon ear = new Polygon();
        ear.addPoint((int) x1, (int) y1);
        ear.addPoint((int) tipX, (int) tipY);
        ear.addPoint((int) x2, (int) y2);
        pen.setColor(RING_COLOR);
        pen.fillPolygon(ear);
    }

    /**
     * The icon of the window in a few sizes, so it looks sharp in the title bar and in the taskbar.
     */
    public static List<Image> windowIcons() {
        List<Image> icons = new ArrayList<>();
        for (int size : ICON_SIZES) {
            icons.add(logoImage(size));
        }
        return icons;
    }

    // A clear square picture. Clear means that whatever is behind the logo shows around it.
    static BufferedImage newSquareImage(int size) {
        if (size < 1) {
            throw new IllegalArgumentException("A logo needs a size of at least 1 pixel.");
        }
        return new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    }

    // A pen with smooth edges for circles and letters
    static Graphics2D smoothPen(BufferedImage image) {
        Graphics2D pen = image.createGraphics();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        pen.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return pen;
    }
}
