package View;

import Model.PlayerColor;

import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/**
 * A shape for every player color, for the colorblind mode.
 *
 * Some people cannot tell green from red, or yellow from green. So in the colorblind mode the
 * color is never the only clue. Every piece of a player has the shape of its color, and the same
 * shape is drawn small on the start square, the home path, the castle and the arrows of that color.
 * Green is a triangle, yellow a square, blue a diamond and red a circle.
 */
public final class ColorMarks {

    /**
     * The four shapes. Each color has its own one.
     */
    enum Mark {
        TRIANGLE, SQUARE, DIAMOND, CIRCLE
    }

    // Nobody creates an object of this class, it only holds the methods below
    private ColorMarks() {
    }

    static Mark markFor(PlayerColor color) {
        switch (color) {
            case GREEN:
                return Mark.TRIANGLE;
            case YELLOW:
                return Mark.SQUARE;
            case BLUE:
                return Mark.DIAMOND;
            case RED:
                return Mark.CIRCLE;
            default:
                throw new IllegalArgumentException("Unknown color " + color);
        }
    }

    /**
     * The shape of a color around the given middle point. The size is the width of the shape.
     */
    static Shape shapeFor(PlayerColor color, double middleX, double middleY, double size) {
        double half = size / 2;
        switch (markFor(color)) {
            case TRIANGLE:
                // The point is up, and the middle of the triangle is a little low, so a number fits inside
                Path2D.Double triangle = new Path2D.Double();
                triangle.moveTo(middleX, middleY - half * 1.15);
                triangle.lineTo(middleX + half * 1.1, middleY + half * 0.85);
                triangle.lineTo(middleX - half * 1.1, middleY + half * 0.85);
                triangle.closePath();
                return triangle;
            case SQUARE:
                // A square looks bigger than a circle of the same width, so it is a little smaller
                double side = size * 0.9;
                return new Rectangle2D.Double(middleX - side / 2, middleY - side / 2, side, side);
            case DIAMOND:
                Path2D.Double diamond = new Path2D.Double();
                diamond.moveTo(middleX, middleY - half * 1.15);
                diamond.lineTo(middleX + half * 1.15, middleY);
                diamond.lineTo(middleX, middleY + half * 1.15);
                diamond.lineTo(middleX - half * 1.15, middleY);
                diamond.closePath();
                return diamond;
            default:
                return new Ellipse2D.Double(middleX - half, middleY - half, size, size);
        }
    }
}
