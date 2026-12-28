package View;

import Model.Player;
import Model.Texts;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

import javax.swing.Box;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;

/**
 * The avatars the players choose on the setup screen, small round pictures of wolf heads.
 *
 * The game draws eight avatars itself, each with its own fur and its own background color, so
 * the game needs no picture files. When the team adds a picture file for an avatar, the game
 * shows the file instead of the drawing. The files are src/images/avatars/avatar1.png up to
 * avatar8.png, and a missing file simply keeps the drawing.
 *
 * Avatars are counted from 1, the same number that the player keeps in the model.
 */
public final class Avatars {

    public static final int COUNT = 8;
    // The start of the path of the picture files, the number and .png come after it
    public static final String IMAGE_PATH = "/images/avatars/avatar";
    // The size of the avatar next to the name of the player whose turn it is
    public static final int TURN_SIZE = 46;
    // The size of the avatars in the ranking at the end of the game
    public static final int RESULT_SIZE = 36;
    // The size of the avatars in the list of the setup screen
    static final int CHOICE_SIZE = 28;

    // The fur of each avatar, the first color belongs to avatar 1
    private static final Color[] FUR = {
        new Color(120, 126, 136), new Color(240, 242, 246), new Color(132, 92, 60), new Color(48, 50, 56),
        new Color(214, 164, 64), new Color(186, 84, 48), new Color(84, 110, 170), new Color(176, 184, 196)
    };
    // The lighter face around the nose and inside the ears
    private static final Color[] FACE = {
        new Color(214, 218, 224), new Color(206, 218, 234), new Color(222, 196, 164), new Color(150, 154, 162),
        new Color(250, 232, 190), new Color(246, 214, 190), new Color(200, 214, 240), new Color(240, 242, 246)
    };
    // The round background behind the head
    static final Color[] BACKGROUND = {
        new Color(64, 104, 160), new Color(46, 64, 96), new Color(92, 140, 80), new Color(196, 150, 60),
        new Color(150, 70, 60), new Color(60, 120, 120), new Color(214, 184, 90), new Color(120, 80, 150)
    };
    private static final Color EYE_COLOR = new Color(240, 190, 60);
    private static final Color DARK_COLOR = new Color(30, 30, 34);

    // The picture files, read once. A file that is missing stays null.
    private static final BufferedImage[] FILES = new BufferedImage[COUNT + 1];
    private static boolean filesChecked = false;

    // Nobody creates an object of this class, it only holds the methods below
    private Avatars() {
    }

    /**
     * Returns the number when it is a real avatar, and avatar 1 for any other number.
     */
    static int checked(int number) {
        if (number < 1 || number > COUNT) {
            return 1;
        }
        return number;
    }

    /**
     * The avatar a row of the setup screen starts with. The first row is 0, and every row starts
     * with a different avatar, so every player has a default without choosing.
     */
    public static int defaultFor(int rowIndex) {
        return rowIndex % COUNT + 1;
    }

    /**
     * The name of the avatar in the language of the game, for example Grey wolf.
     */
    public static String name(int number) {
        return Texts.get("look.avatar." + checked(number));
    }

    /**
     * The avatar as a square picture of the given size, from its file when the team added one.
     */
    public static BufferedImage image(int number, int size) {
        BufferedImage file = fileOf(checked(number));
        if (file != null) {
            return WolfBrand.fitInSquare(file, size);
        }
        return drawnImage(number, size);
    }

    /**
     * The avatar as an icon that a label or a list can show.
     */
    public static ImageIcon icon(int number, int size) {
        return new ImageIcon(image(number, size));
    }

    /**
     * The same picture in pale colors, for the row of a player who does not play.
     */
    static BufferedImage pale(BufferedImage picture) {
        BufferedImage pale = WolfBrand.newSquareImage(picture.getWidth());
        Graphics2D pen = pale.createGraphics();
        pen.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        pen.drawImage(picture, 0, 0, null);
        pen.dispose();
        return pale;
    }

    // Reads all the picture files the first time an avatar is needed
    private static synchronized BufferedImage fileOf(int number) {
        if (!filesChecked) {
            for (int avatar = 1; avatar <= COUNT; avatar++) {
                FILES[avatar] = WolfBrand.readImage(IMAGE_PATH + avatar + ".png");
            }
            filesChecked = true;
        }
        return FILES[number];
    }

    /**
     * The avatar the game draws itself, a wolf head with two ears, a lighter face, a dark nose
     * and two amber eyes on a round background.
     */
    static BufferedImage drawnImage(int number, int size) {
        int index = checked(number) - 1;
        BufferedImage image = WolfBrand.newSquareImage(size);
        Graphics2D pen = WolfBrand.smoothPen(image);
        double s = size;

        pen.setColor(BACKGROUND[index]);
        pen.fill(new Ellipse2D.Double(0, 0, s, s));

        // The two ears, the fur outside and the lighter face inside
        pen.setColor(FUR[index]);
        pen.fillPolygon(triangle(s, 0.20, 0.46, 0.26, 0.12, 0.47, 0.30));
        pen.fillPolygon(triangle(s, 0.80, 0.46, 0.74, 0.12, 0.53, 0.30));
        pen.setColor(FACE[index]);
        pen.fillPolygon(triangle(s, 0.26, 0.40, 0.29, 0.21, 0.41, 0.31));
        pen.fillPolygon(triangle(s, 0.74, 0.40, 0.71, 0.21, 0.59, 0.31));

        // The head and the face around the nose
        pen.setColor(FUR[index]);
        pen.fill(new Ellipse2D.Double(0.20 * s, 0.26 * s, 0.60 * s, 0.56 * s));
        pen.setColor(FACE[index]);
        pen.fill(new Ellipse2D.Double(0.34 * s, 0.52 * s, 0.32 * s, 0.30 * s));

        // The nose
        pen.setColor(DARK_COLOR);
        pen.fill(new Ellipse2D.Double(0.44 * s, 0.55 * s, 0.12 * s, 0.08 * s));

        // The eyes, amber with a dark middle
        drawEye(pen, 0.38 * s, 0.45 * s, s);
        drawEye(pen, 0.62 * s, 0.45 * s, s);
        pen.dispose();
        return image;
    }

    // A triangle with its three corners given as parts of the size of the picture
    private static Polygon triangle(double s, double x1, double y1, double x2, double y2, double x3, double y3) {
        Polygon shape = new Polygon();
        shape.addPoint((int) Math.round(x1 * s), (int) Math.round(y1 * s));
        shape.addPoint((int) Math.round(x2 * s), (int) Math.round(y2 * s));
        shape.addPoint((int) Math.round(x3 * s), (int) Math.round(y3 * s));
        return shape;
    }

    // One eye around the given middle point
    private static void drawEye(Graphics2D pen, double middleX, double middleY, double s) {
        double eye = 0.10 * s;
        double pupil = 0.05 * s;
        pen.setColor(EYE_COLOR);
        pen.fill(new Ellipse2D.Double(middleX - eye / 2, middleY - eye / 2, eye, eye));
        pen.setColor(DARK_COLOR);
        pen.fill(new Ellipse2D.Double(middleX - pupil / 2, middleY - pupil / 2, pupil, pupil));
    }

    /**
     * A list to choose an avatar from, with every avatar shown as a picture and its name. The
     * list holds the numbers 1 to 8 and starts on the given avatar.
     */
    public static JComboBox<Integer> newChoiceBox(int startNumber) {
        JComboBox<Integer> box = new JComboBox<>();
        for (int avatar = 1; avatar <= COUNT; avatar++) {
            box.addItem(avatar);
        }
        box.setSelectedItem(checked(startNumber));
        box.setRenderer(new ChoiceRenderer());
        box.setToolTipText(Texts.get("look.avatar"));
        return box;
    }

    /**
     * Puts the color list and the avatar list of a setup row next to each other in one small
     * row, so the avatar stays close to the color it belongs with.
     */
    public static JPanel sideBySide(JComponent colorBox, JComponent avatarBox) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        row.add(colorBox);
        row.add(Box.createHorizontalStrut(8));
        row.add(avatarBox);
        return row;
    }

    /**
     * Shows the avatar of the player at the start of a label, or no picture when there is no
     * player, for example after the end of the game.
     */
    public static void showOn(JLabel label, Player player) {
        if (player == null) {
            label.setIcon(null);
        } else {
            label.setIcon(icon(player.getAvatarNumber(), UiScale.px(TURN_SIZE)));
        }
    }

    /**
     * Draws each line of the avatar list as the picture of the avatar and its name.
     */
    static final class ChoiceRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            JLabel line = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Integer) {
                int number = (Integer) value;
                line.setIcon(icon(number, UiScale.px(CHOICE_SIZE)));
                line.setDisabledIcon(new ImageIcon(pale(image(number, UiScale.px(CHOICE_SIZE)))));
                line.setIconTextGap(UiScale.px(8));
                line.setText(name(number));
            }
            return line;
        }
    }
}
