package View;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Random;

/**
 * One die that is thrown onto the board. It flies in from the side, falls, jumps up from the board a
 * few times, each time lower, turns around itself all the way and stops on its real result.
 *
 * The game has already rolled the dice before the throw starts. The throw is only the picture. We start
 * from the end, how the die lies on the right face, and add turns that get slower and slower until they
 * are over. So the die always stops on the result of the game and never has to jump to it.
 */
final class DiceThrow {

    // How long the die moves, and how long it stays on the board after that so everybody can read it
    static final int MOVE_MILLIS = 950;
    static final int READ_MILLIS = 450;
    static final int WHOLE_MILLIS = MOVE_MILLIS + READ_MILLIS;

    // The parts of the time at which the die touches the board, and how high it flies before each of them.
    // The first flight starts in the hand, so it only goes down.
    private static final double[] TOUCHES = {0.30, 0.62, 0.84, 1.0};
    private static final double[] HEIGHTS = {2.6, 1.3, 0.5, 0.15};

    private final int face;
    private final int highestNumber;
    private final Color dieColor;
    private final Color dotColor;
    // The place where the die starts and where it stops, as parts of the board from 0 to 1
    private final Point2D.Double start;
    private final Point2D.Double stop;
    // The line the die turns around while it flies, and how many radians it turns until it stops
    private final double lineX;
    private final double lineY;
    private final double lineZ;
    private final double wholeTurn;

    DiceThrow(int face, int highestNumber, Color dieColor, Color dotColor, Point2D.Double start, Point2D.Double stop,
            Random random) {
        this.face = face;
        this.highestNumber = highestNumber;
        this.dieColor = dieColor;
        this.dotColor = dotColor;
        this.start = start;
        this.stop = stop;
        // A die that rolls to one side turns around the line that crosses its way. A little chance
        // makes every throw look different.
        double wayX = stop.x - start.x;
        double wayY = stop.y - start.y;
        double way = Math.max(0.01, Math.hypot(wayX, wayY));
        this.lineX = -wayY / way + (random.nextDouble() - 0.5) * 0.5;
        this.lineY = wayX / way + (random.nextDouble() - 0.5) * 0.5;
        this.lineZ = (random.nextDouble() - 0.5) * 0.8;
        this.wholeTurn = Math.PI * 2 * (2.2 + random.nextDouble());
    }

    int getFace() {
        return face;
    }

    /**
     * How the die is turned after this time. From the end of the move on it lies on its result.
     */
    DiceCube.Turn turnAt(double millis) {
        double left = 1 - part(millis);
        // The turns that are left get smaller fast at the start and slowly at the end
        double angle = -wholeTurn * left * left;
        return DiceCube.restingOn(face).then(DiceCube.Turn.around(lineX, lineY, lineZ, angle));
    }

    /**
     * How high the die is above the board after this time, counted in dice. Zero means on the board.
     */
    double heightAt(double millis) {
        double part = part(millis);
        double from = 0;
        for (int flight = 0; flight < TOUCHES.length; flight++) {
            if (part < TOUCHES[flight]) {
                double inside = (part - from) / (TOUCHES[flight] - from);
                if (flight == 0) {
                    // The first flight falls faster and faster, like everything that falls
                    return HEIGHTS[0] * (1 - inside * inside);
                }
                // Every other flight goes up and down again
                return HEIGHTS[flight] * 4 * inside * (1 - inside);
            }
            from = TOUCHES[flight];
        }
        return 0;
    }

    /**
     * The place of the die on the board after this time, as parts of the board from 0 to 1.
     */
    Point2D.Double placeAt(double millis) {
        double left = 1 - part(millis);
        double done = 1 - left * left;
        return new Point2D.Double(start.x + (stop.x - start.x) * done, start.y + (stop.y - start.y) * done);
    }

    // Which part of the move is over, from 0 to 1
    private static double part(double millis) {
        return Math.max(0, Math.min(1, millis / MOVE_MILLIS));
    }

    /**
     * Draws the die and its shadow after this time. The board starts at left and top, and boardSize is
     * its width. The higher the die is the bigger it looks, and the farther and paler its shadow is.
     */
    void draw(Graphics2D pen, double millis, int left, int top, int boardSize, double dieSize) {
        Point2D.Double place = placeAt(millis);
        double height = heightAt(millis);
        double x = left + place.x * boardSize;
        double y = top + place.y * boardSize;
        double wide = dieSize * (1.35 + height * 0.25);
        double away = dieSize * (0.12 + height * 0.35);
        int dark = (int) (95 / (1 + height));
        // Three circles over each other make the edge of the shadow soft
        for (int ring = 0; ring < 3; ring++) {
            double size = wide * (1 - ring * 0.14);
            pen.setColor(new Color(0, 0, 0, dark / 2));
            pen.fill(new Ellipse2D.Double(x + away - size / 2, y + dieSize * 0.28 + away - size * 0.42, size, size * 0.84));
        }
        double closer = 1 + height * 0.2;
        DiceCube.draw(pen, x, y - height * dieSize * 0.45, dieSize * closer, turnAt(millis), highestNumber, dieColor, dotColor);
    }
}
