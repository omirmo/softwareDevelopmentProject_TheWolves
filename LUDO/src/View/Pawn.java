package View;

import Model.PlayerColor;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/**
 * One game piece that stands on the board like a real one, with a wide foot, a body that gets thin
 * at the neck and a round head with the number of the piece on it.
 *
 * Light comes from the upper left, so the left side of the piece is bright and the right side is
 * dark. That is what makes the flat picture look round. In the colorblind mode the head has the
 * shape of the color, so the shape is as easy to see as before.
 *
 * The foot is the place of the piece on the board. All the sizes are parts of the width of the foot.
 */
final class Pawn {

    // From the middle of the foot up to the top of the head
    static final double HEIGHT = 1.28;
    // The foot is a circle that we see from the side, so it is lower than it is wide
    private static final double FOOT_HEIGHT = 0.42;
    // How thick the plate of the foot is
    private static final double PLATE = 0.12;
    private static final double HEAD = 0.66;
    // The shapes have corners, so a head with a shape is a little wider to have room for the number
    private static final double SHAPE_HEAD = 0.76;
    private static final double SMALLEST_HEAD_POINTS = 12;

    private final PlayerColor color;
    private final Color paint;
    private final double x;
    private final double footY;
    private final double width;
    private final double headMiddle;
    private final double headSize;
    private final Shape head;
    private final Shape body;
    private final Shape plate;
    private final Shape top;
    private final Area outline;

    /**
     * A piece whose foot stands at this point of the screen and is this wide.
     */
    Pawn(PlayerColor color, double x, double footY, double width) {
        this.color = color;
        this.paint = ColorPalette.colorFor(color);
        this.x = x;
        this.footY = footY;
        this.width = width;
        double part = BoardOptions.isColorblind() ? SHAPE_HEAD : HEAD;
        // On a small board the head gets bigger, so the number on it can still be read
        this.headSize = Math.max(width * part, Math.min(width * 0.95, SMALLEST_HEAD_POINTS));
        this.headMiddle = footY - width * HEIGHT + headSize / 2;
        this.head = BoardOptions.isColorblind() ? ColorMarks.shapeFor(color, x, headMiddle, headSize)
                : new Ellipse2D.Double(x - headSize / 2, headMiddle - headSize / 2, headSize, headSize);
        this.top = flat(footY - width * PLATE, width * 0.94);
        Area wholePlate = new Area(flat(footY, width));
        wholePlate.add(new Area(new Rectangle2D.Double(x - width * 0.47, footY - width * PLATE, width * 0.94,
                width * PLATE)));
        wholePlate.add(new Area(top));
        this.plate = wholePlate;
        this.body = makeBody();
        this.outline = new Area(plate);
        outline.add(new Area(body));
        outline.add(new Area(head));
    }

    // A circle that lies on the board
    private Shape flat(double middleY, double wide) {
        double high = wide * FOOT_HEIGHT;
        return new Ellipse2D.Double(x - wide / 2, middleY - high / 2, wide, high);
    }

    // The body is wide on the foot and bends in to the thin neck under the head
    private Shape makeBody() {
        double low = footY - width * PLATE;
        double neck = headMiddle + headSize * 0.3;
        double wide = width * 0.37;
        double thin = width * 0.15;
        double bend = low - (low - neck) * 0.45;
        Path2D.Double path = new Path2D.Double();
        path.moveTo(x - wide, low);
        path.quadTo(x - thin * 1.1, bend, x - thin, neck);
        path.lineTo(x + thin, neck);
        path.quadTo(x + thin * 1.1, bend, x + wide, low);
        path.quadTo(x, low + width * 0.22, x - wide, low);
        path.closePath();
        return path;
    }

    /**
     * Everything the player sees of the piece. A click inside it is a click on the piece.
     */
    Shape getOutline() {
        return outline;
    }

    /**
     * The soft shadow on the board, on the right side because the light comes from the left. The height
     * says how far the piece is above the board in points. A high piece has a pale shadow farther away.
     */
    void drawShadow(Graphics2D pen, double height) {
        double away = height * 0.35;
        int dark = (int) (30 / (1 + height / width * 0.6));
        for (int ring = 0; ring < 3; ring++) {
            double wide = width * (1.22 - ring * 0.12);
            double high = wide * FOOT_HEIGHT;
            pen.setColor(new Color(0, 0, 0, dark));
            pen.fill(new Ellipse2D.Double(x + width * 0.1 + away - wide / 2, footY + width * 0.05 + away * 0.5 - high / 2,
                    wide, high));
        }
    }

    /**
     * A thick line around the piece, it shows the player that this piece may move now.
     */
    void drawRing(Graphics2D pen, Color ring) {
        pen.setColor(ring);
        // Half of the line is hidden behind the piece
        pen.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        pen.draw(outline);
    }

    /**
     * Draws the piece with its number.
     */
    void draw(Graphics2D pen, int number) {
        Color dark = BoardPanel.mix(paint, Color.BLACK, 0.45);
        Color bright = BoardPanel.mix(paint, Color.WHITE, 0.45);
        // A thin dark line around everything, so the piece shows on a square of its own color too
        pen.setColor(BoardPanel.mix(paint, Color.BLACK, 0.6));
        pen.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        pen.draw(outline);
        pen.setPaint(fromLeftToRight(width * 0.5, bright, paint, dark));
        pen.fill(plate);
        pen.setPaint(fromLeftToRight(width * 0.5, BoardPanel.mix(paint, Color.WHITE, 0.6), bright, paint));
        pen.fill(top);
        pen.setPaint(fromLeftToRight(width * 0.34, bright, paint, dark));
        pen.fill(body);
        drawHead(pen, dark);
        drawNumber(pen, number);
    }

    // The colors change from the left side to the right side, and that makes a round body
    private LinearGradientPaint fromLeftToRight(double half, Color left, Color middle, Color right) {
        return new LinearGradientPaint(new Point2D.Double(x - half, 0), new Point2D.Double(x + half, 0),
                new float[] {0.08f, 0.45f, 1f}, new Color[] {left, middle, right});
    }

    private void drawHead(Graphics2D pen, Color dark) {
        // A small dark line under the head, where it hides the light from the neck
        pen.setColor(new Color(0, 0, 0, 60));
        pen.setStroke(new BasicStroke((float) Math.max(1, width * 0.05)));
        pen.draw(head);
        // The number stands in the middle, so there the head has its plain color
        pen.setPaint(new RadialGradientPaint(new Point2D.Double(x - headSize * 0.12, headMiddle - headSize * 0.14),
                (float) (headSize * 0.68), new float[] {0f, 0.55f, 1f},
                new Color[] {BoardPanel.mix(paint, Color.WHITE, 0.08), paint, dark}));
        pen.fill(head);
        // The light of a lamp shines on the upper left side of the head
        if (!BoardOptions.isColorblind()) {
            AffineTransform turn = AffineTransform.getRotateInstance(-0.7, x - headSize * 0.24, headMiddle - headSize * 0.3);
            pen.setColor(new Color(255, 255, 255, 190));
            pen.fill(turn.createTransformedShape(new Ellipse2D.Double(x - headSize * 0.38, headMiddle - headSize * 0.36,
                    headSize * 0.28, headSize * 0.12)));
        }
    }

    private void drawNumber(Graphics2D pen, int number) {
        String text = String.valueOf(number);
        pen.setFont(Look.font(Font.BOLD, (int) Math.max(10, headSize * 0.72)));
        FontMetrics metrics = pen.getFontMetrics();
        float textX = (float) (x - metrics.stringWidth(text) / 2.0);
        float textY = (float) (headMiddle - metrics.getHeight() / 2.0 + metrics.getAscent());
        // Yellow needs a dark number to stay easy to read, the other colors a white one
        pen.setColor(BoardPanel.markLineColor(color));
        pen.drawString(text, textX, textY);
    }
}
