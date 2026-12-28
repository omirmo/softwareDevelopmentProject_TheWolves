package View;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * The small line drawings of our design, like the play sign of New Game and the gear of Settings.
 *
 * Every icon is drawn by the game on a grid of 24 by 24 steps, so it stays sharp in every window
 * size and needs no picture file. An icon takes the color of the words next to it.
 */
public class LineIcon implements Icon {

    /**
     * The drawings we have.
     */
    public enum Sign {
        PLAY, BOOK, CALENDAR, LAYERS, GEAR, EXIT, SUN, MOON, BACK, PLUS, PENCIL, TRASH, GLOBE, PALETTE, GRID,
        SPEAKER, MUTED, CHECK, CLOSE, DIE, DOWN, HOME, STAR, GIFT, ARROW, QUESTION, WARNING, INFORMATION
    }

    // The steps of the grid on which every icon is drawn
    private static final double GRID = 24;

    private final Sign sign;
    private final int size;
    // The color of the icon, or null for the color of the words of its component
    private final Color ownColor;

    public LineIcon(Sign sign, int size) {
        this(sign, size, null);
    }

    public LineIcon(Sign sign, int size, Color ownColor) {
        this.sign = sign;
        this.size = size;
        this.ownColor = ownColor;
    }

    public Sign getSign() {
        return sign;
    }

    // The size grows with the window, like the text does
    @Override
    public int getIconWidth() {
        return UiScale.px(size);
    }

    @Override
    public int getIconHeight() {
        return UiScale.px(size);
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Color color = ownColor;
        if (color == null) {
            color = component == null ? Shade.TEXT.get() : ButtonLook.wordsColor(component);
        }
        // Back and Exit point the way out, so they turn around in Hebrew and Arabic
        boolean turned = (sign == Sign.BACK || sign == Sign.EXIT) && component != null
                && !component.getComponentOrientation().isLeftToRight();
        draw(graphics, sign, x, y, getIconWidth(), color, turned);
    }

    /**
     * Draws a sign with its corner at x and y, in this size and color. The board uses it too.
     */
    static void draw(Graphics graphics, Sign sign, double x, double y, double size, Color color, boolean turned) {
        Graphics2D pen = (Graphics2D) graphics.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        pen.translate(x, y);
        pen.scale(size / GRID, size / GRID);
        if (turned) {
            pen.transform(new AffineTransform(-1, 0, 0, 1, GRID, 0));
        }
        pen.setColor(color);
        pen.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        drawSign(pen, sign);
        pen.dispose();
    }

    private static void drawSign(Graphics2D pen, Sign sign) {
        switch (sign) {
            case PLAY:
                pen.fill(path(true, 7, 4, 20, 12, 7, 20));
                pen.draw(path(true, 7, 4, 20, 12, 7, 20));
                break;
            case BOOK:
                pen.draw(path(true, 12, 6, 4, 4, 4, 18, 12, 20, 20, 18, 20, 4));
                line(pen, 12, 6, 12, 20);
                break;
            case CALENDAR:
                box(pen, 3, 5, 18, 16, 3);
                line(pen, 3, 10, 21, 10);
                line(pen, 8, 2.5, 8, 6.5);
                line(pen, 16, 2.5, 16, 6.5);
                for (int dot = 0; dot < 6; dot++) {
                    dot(pen, 8 + dot % 3 * 4, 13.6 + dot / 3 * 3.6, 1.1);
                }
                break;
            case LAYERS:
                pen.draw(path(true, 12, 3, 21, 8, 12, 13, 3, 8));
                pen.draw(path(false, 3, 12.5, 12, 17.5, 21, 12.5));
                pen.draw(path(false, 3, 17, 12, 22, 21, 17));
                break;
            case GEAR:
                drawGear(pen);
                break;
            case EXIT:
                pen.draw(path(false, 10, 3, 4, 3, 4, 21, 10, 21));
                line(pen, 9, 12, 21, 12);
                pen.draw(path(false, 16.5, 7.5, 21, 12, 16.5, 16.5));
                break;
            case SUN:
                circle(pen, 12, 12, 4);
                for (int ray = 0; ray < 8; ray++) {
                    double angle = Math.PI / 4 * ray;
                    line(pen, 12 + 7.5 * Math.cos(angle), 12 + 7.5 * Math.sin(angle),
                            12 + 10 * Math.cos(angle), 12 + 10 * Math.sin(angle));
                }
                break;
            case MOON:
                // A full circle without the part that a second circle covers
                Area moon = new Area(new Ellipse2D.Double(3, 3, 18, 18));
                moon.subtract(new Area(new Ellipse2D.Double(9, 0, 17, 17)));
                pen.draw(moon);
                break;
            case BACK:
                line(pen, 4, 12, 20, 12);
                pen.draw(path(false, 10, 6, 4, 12, 10, 18));
                break;
            case PLUS:
                line(pen, 12, 4, 12, 20);
                line(pen, 4, 12, 20, 12);
                break;
            case PENCIL:
                pen.draw(path(true, 4, 20, 5, 15.5, 16.5, 4, 20, 7.5, 8.5, 19));
                line(pen, 13.5, 7, 17, 10.5);
                break;
            case TRASH:
                line(pen, 4, 6.5, 20, 6.5);
                pen.draw(path(false, 9, 6, 9, 3, 15, 3, 15, 6));
                pen.draw(path(false, 6, 7, 7, 21, 17, 21, 18, 7));
                line(pen, 10, 11, 10, 17);
                line(pen, 14, 11, 14, 17);
                break;
            case GLOBE:
                circle(pen, 12, 12, 9);
                pen.draw(new Ellipse2D.Double(8, 3, 8, 18));
                line(pen, 3, 12, 21, 12);
                break;
            case PALETTE:
                pen.draw(new Arc2D.Double(3, 3, 18, 18, -50, 320, Arc2D.OPEN));
                pen.draw(path(false, 17.8, 18.9, 14, 16, 17, 14, 20.8, 13.6));
                dot(pen, 8, 9, 1.4);
                dot(pen, 13, 7, 1.4);
                dot(pen, 17, 10, 1.4);
                dot(pen, 8, 14.5, 1.4);
                break;
            case GRID:
                box(pen, 3, 3, 7, 7, 1.5);
                box(pen, 14, 3, 7, 7, 1.5);
                box(pen, 3, 14, 7, 7, 1.5);
                box(pen, 14, 14, 7, 7, 1.5);
                break;
            case SPEAKER:
                pen.draw(path(true, 3, 9, 7, 9, 12, 4.5, 12, 19.5, 7, 15, 3, 15));
                pen.draw(new Arc2D.Double(10, 8, 8, 8, -50, 100, Arc2D.OPEN));
                pen.draw(new Arc2D.Double(8, 4, 14, 16, -50, 100, Arc2D.OPEN));
                break;
            case MUTED:
                pen.draw(path(true, 3, 9, 7, 9, 12, 4.5, 12, 19.5, 7, 15, 3, 15));
                line(pen, 16, 9.5, 21, 14.5);
                line(pen, 21, 9.5, 16, 14.5);
                break;
            case CHECK:
                pen.draw(path(false, 5, 12.5, 10, 17.5, 19, 7));
                break;
            case CLOSE:
                line(pen, 6, 6, 18, 18);
                line(pen, 18, 6, 6, 18);
                break;
            case DIE:
                box(pen, 3.5, 3.5, 17, 17, 3);
                dot(pen, 8.5, 8.5, 1.4);
                dot(pen, 12, 12, 1.4);
                dot(pen, 15.5, 15.5, 1.4);
                break;
            case DOWN:
                pen.draw(path(false, 6, 9, 12, 15, 18, 9));
                break;
            case HOME:
                pen.draw(path(false, 3, 12, 12, 4, 21, 12));
                pen.draw(path(false, 6, 10, 6, 20, 18, 20, 18, 10));
                break;
            case STAR:
                pen.draw(star());
                break;
            case GIFT:
                box(pen, 3, 8, 18, 4.5, 1);
                pen.draw(path(false, 5, 12.5, 5, 21, 19, 21, 19, 12.5));
                line(pen, 12, 8, 12, 21);
                pen.draw(new Ellipse2D.Double(6.5, 3, 5.5, 5));
                pen.draw(new Ellipse2D.Double(12, 3, 5.5, 5));
                break;
            case ARROW:
                pen.fill(path(true, 6, 4, 20, 12, 6, 20));
                break;
            case QUESTION:
                circle(pen, 12, 12, 10);
                pen.draw(new Arc2D.Double(8.5, 6, 7, 6.5, 180, -230, Arc2D.OPEN));
                line(pen, 12, 13, 12, 14);
                dot(pen, 12, 17.3, 1.3);
                break;
            case WARNING:
                pen.draw(path(true, 12, 3, 22, 20.5, 2, 20.5));
                line(pen, 12, 9.5, 12, 14);
                dot(pen, 12, 17.3, 1.3);
                break;
            case INFORMATION:
                circle(pen, 12, 12, 10);
                line(pen, 12, 11.5, 12, 17);
                dot(pen, 12, 7.6, 1.3);
                break;
            default:
                throw new IllegalArgumentException("Unknown sign " + sign);
        }
    }

    // A ring with eight short teeth and a hole in the middle
    private static void drawGear(Graphics2D pen) {
        Path2D.Double gear = new Path2D.Double();
        for (int tooth = 0; tooth < 8; tooth++) {
            double middle = Math.PI / 4 * tooth;
            double[][] corners = {{-0.27, 7.4}, {-0.17, 10}, {0.17, 10}, {0.27, 7.4}};
            for (double[] corner : corners) {
                double pointX = 12 + corner[1] * Math.cos(middle + corner[0]);
                double pointY = 12 + corner[1] * Math.sin(middle + corner[0]);
                if (gear.getCurrentPoint() == null) {
                    gear.moveTo(pointX, pointY);
                } else {
                    gear.lineTo(pointX, pointY);
                }
            }
        }
        gear.closePath();
        pen.draw(gear);
        circle(pen, 12, 12, 3.2);
    }

    // A five point star made of ten corners, every second corner is closer to the middle
    private static Path2D.Double star() {
        double[] corners = new double[20];
        for (int corner = 0; corner < 10; corner++) {
            double radius = corner % 2 == 0 ? 10 : 4.4;
            double angle = Math.PI / 5 * corner - Math.PI / 2;
            corners[2 * corner] = 12 + radius * Math.cos(angle);
            corners[2 * corner + 1] = 12.6 + radius * Math.sin(angle);
        }
        return path(true, corners);
    }

    // A line through these points, every two numbers are the x and the y of one point
    private static Path2D.Double path(boolean closed, double... numbers) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(numbers[0], numbers[1]);
        for (int index = 2; index < numbers.length; index += 2) {
            path.lineTo(numbers[index], numbers[index + 1]);
        }
        if (closed) {
            path.closePath();
        }
        return path;
    }

    private static void line(Graphics2D pen, double x1, double y1, double x2, double y2) {
        pen.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static void circle(Graphics2D pen, double middleX, double middleY, double radius) {
        pen.draw(new Ellipse2D.Double(middleX - radius, middleY - radius, 2 * radius, 2 * radius));
    }

    private static void dot(Graphics2D pen, double middleX, double middleY, double radius) {
        pen.fill(new Ellipse2D.Double(middleX - radius, middleY - radius, 2 * radius, 2 * radius));
    }

    private static void box(Graphics2D pen, double left, double top, double width, double height, double corner) {
        pen.draw(new RoundRectangle2D.Double(left, top, width, height, 2 * corner, 2 * corner));
    }
}
