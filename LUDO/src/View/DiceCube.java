package View;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * One die drawn as a real cube with six faces, seen by a camera that looks at it from above.
 *
 * Java has no ready 3D drawing in Swing, so this class does the small part we need by itself.
 * Every point of the cube has three numbers. The first goes right, the second goes down and the third
 * goes up to the camera. To turn the cube we turn every point, and to draw it we make the points that are
 * closer to the camera a little bigger. A face is drawn only when it looks at the camera.
 *
 * On a real die two faces across from each other always make 7 together, and it is the same here.
 */
final class DiceCube {

    /**
     * How the cube is turned. It keeps where the three directions of the cube point to now.
     */
    static final class Turn {

        // The cube as it is before it was turned
        static final Turn NONE = new Turn(new double[][] {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}});

        // Three rows of three numbers, the usual way to write a turn in space
        private final double[][] rows;

        private Turn(double[][] rows) {
            this.rows = rows;
        }

        /**
         * A turn around a line through the middle of the cube. The three numbers say where the
         * line points to, and the angle is in radians.
         */
        static Turn around(double x, double y, double z, double angle) {
            double length = Math.sqrt(x * x + y * y + z * z);
            double a = x / length;
            double b = y / length;
            double c = z / length;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            double rest = 1 - cos;
            // This is the known formula for a turn around any line
            return new Turn(new double[][] {
                {cos + a * a * rest, a * b * rest - c * sin, a * c * rest + b * sin},
                {b * a * rest + c * sin, cos + b * b * rest, b * c * rest - a * sin},
                {c * a * rest - b * sin, c * b * rest + a * sin, cos + c * c * rest}
            });
        }

        /**
         * This turn, and after it the other one.
         */
        Turn then(Turn next) {
            double[][] both = new double[3][3];
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    for (int step = 0; step < 3; step++) {
                        both[row][column] += next.rows[row][step] * rows[step][column];
                    }
                }
            }
            return new Turn(both);
        }

        // Where a point of the cube is after the turn
        private double[] move(double[] point) {
            double[] moved = new double[3];
            for (int row = 0; row < 3; row++) {
                moved[row] = rows[row][0] * point[0] + rows[row][1] * point[1] + rows[row][2] * point[2];
            }
            return moved;
        }
    }

    // Where each face looks before the cube is turned. The first line belongs to the face 1, which looks
    // at the camera, and the last one to the face 6, which lies on the table.
    private static final double[][] LOOKS = {
        {0, 0, 1}, {1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {-1, 0, 0}, {0, 0, -1}
    };
    // The two directions along each face, one for every number of a dot
    private static final double[][] ACROSS = {
        {1, 0, 0}, {0, 0, 1}, {1, 0, 0}, {1, 0, 0}, {0, 0, 1}, {1, 0, 0}
    };
    private static final double[][] ALONG = {
        {0, 1, 0}, {0, 1, 0}, {0, 0, 1}, {0, 0, 1}, {0, 1, 0}, {0, 1, 0}
    };
    // The light comes from the left, from the back and mostly from above
    private static final double[] LIGHT = {-0.35, -0.45, 0.82};
    // The warm dark color of the sides that the light does not reach
    private static final Color SHADE = new Color(70, 52, 44);
    // A resting die is turned to the side and leans a little to the back, so we see three faces of it
    private static final double REST_SIDE = 0.5;
    private static final double REST_LEAN = 0.62;
    // How far the camera is, counted in halves of a die. A smaller number makes the depth stronger.
    private static final double CAMERA = 9;
    // The flat part of a face, the rest of it is the round edge
    private static final double FLAT = 0.78;
    // How round the corners of the flat part are
    private static final double CORNER = 0.34;
    private static final double DOT = 0.16;

    // Nobody creates an object of this class, it only holds the methods below
    private DiceCube() {
    }

    /**
     * How a die lies when it has stopped on this face. The face is on top and the easiest to see.
     */
    static Turn restingOn(int face) {
        Turn toTheTop;
        switch (face) {
            case 1:
                toTheTop = Turn.NONE;
                break;
            case 2:
                toTheTop = Turn.around(0, 1, 0, -Math.PI / 2);
                break;
            case 3:
                toTheTop = Turn.around(1, 0, 0, Math.PI / 2);
                break;
            case 4:
                toTheTop = Turn.around(1, 0, 0, -Math.PI / 2);
                break;
            case 5:
                toTheTop = Turn.around(0, 1, 0, Math.PI / 2);
                break;
            case 6:
                toTheTop = Turn.around(1, 0, 0, Math.PI);
                break;
            default:
                throw new IllegalArgumentException("A die has the faces 1 to 6, not " + face + ".");
        }
        return toTheTop.then(Turn.around(0, 0, 1, REST_SIDE)).then(Turn.around(1, 0, 0, REST_LEAN));
    }

    /**
     * The face that looks at the camera the most, which is the one a player reads.
     */
    static int faceOnTop(Turn turn) {
        int best = 1;
        for (int face = 2; face <= 6; face++) {
            if (turn.move(LOOKS[face - 1])[2] > turn.move(LOOKS[best - 1])[2]) {
                best = face;
            }
        }
        return best;
    }

    /**
     * The number printed on a face. The Boost die has only the numbers 1 to 3, so each of them is
     * printed two times, on faces that are across from each other.
     */
    static int numberOn(int face, int highestNumber) {
        if (face > highestNumber) {
            return 7 - face;
        }
        return face;
    }

    /**
     * Draws the cube around this middle point. The size is the length of one edge.
     */
    static void draw(Graphics2D pen, double middleX, double middleY, double size, Turn turn, int highestNumber,
            Color dieColor, Color dotColor) {
        Graphics2D diePen = (Graphics2D) pen.create();
        diePen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        diePen.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        List<Integer> seen = new ArrayList<>();
        for (int face = 1; face <= 6; face++) {
            if (looksAtCamera(turn.move(LOOKS[face - 1]))) {
                seen.add(face);
            }
        }
        // First the round edges. A thick line around every face we see fills the gaps between the faces.
        // It is drawn two times, a little wider and darker first, and that gives the die a thin outline.
        double edge = size * (1 - FLAT) * 1.15;
        for (int round = 0; round < 2; round++) {
            for (int face : seen) {
                Color color = shine(dieColor, turn.move(LOOKS[face - 1]));
                diePen.setColor(round == 0 ? BoardPanel.mix(color, SHADE, 0.6) : BoardPanel.mix(color, Color.WHITE, 0.2));
                float width = (float) (round == 0 ? edge + Math.max(1.6, size * 0.05) : edge);
                diePen.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Shape shape = faceShape(middleX, middleY, size, turn, face);
                diePen.draw(shape);
                diePen.fill(shape);
            }
        }
        // Then the flat faces with their dots
        for (int face : seen) {
            Color color = shine(dieColor, turn.move(LOOKS[face - 1]));
            diePen.setColor(color);
            diePen.fill(faceShape(middleX, middleY, size, turn, face));
            diePen.setColor(BoardPanel.mix(dotColor, color, 0.08));
            for (Point2D.Double dot : DicePanel.dotsOf(numberOn(face, highestNumber))) {
                diePen.fill(dotShape(middleX, middleY, size, turn, face, dot));
            }
        }
        diePen.dispose();
    }

    // A face is seen when it looks up to the camera. The camera is near, so a face that stands
    // almost straight is already hidden.
    private static boolean looksAtCamera(double[] look) {
        return look[2] > 1 / CAMERA;
    }

    // A face that looks at the light is bright, and a face that looks away from it is darker
    private static Color shine(Color color, double[] look) {
        double light = Math.max(0, look[0] * LIGHT[0] + look[1] * LIGHT[1] + look[2] * LIGHT[2]);
        return BoardPanel.mix(BoardPanel.mix(color, SHADE, 0.42), BoardPanel.mix(color, Color.WHITE, 0.12), light);
    }

    // The place of a point of a face on the screen. The two numbers go from minus 1 to 1 along the face.
    private static Point2D.Double onScreen(double middleX, double middleY, double size, Turn turn, int face,
            double across, double along) {
        double[] point = new double[3];
        for (int axis = 0; axis < 3; axis++) {
            point[axis] = LOOKS[face - 1][axis] + across * ACROSS[face - 1][axis] + along * ALONG[face - 1][axis];
        }
        double[] moved = turn.move(point);
        // A point closer to the camera is drawn farther from the middle
        double closer = CAMERA / (CAMERA - moved[2]) * size / 2;
        return new Point2D.Double(middleX + moved[0] * closer, middleY + moved[1] * closer);
    }

    // The flat part of a face, a square with round corners
    private static Shape faceShape(double middleX, double middleY, double size, Turn turn, int face) {
        Path2D.Double shape = new Path2D.Double();
        double straight = FLAT - CORNER;
        // The four corners one after the other, each one is a quarter of a circle made of short lines
        int lines = 6;
        for (int corner = 0; corner < 4; corner++) {
            double middleAngle = Math.PI / 2 * corner + Math.PI / 4;
            double cornerX = Math.signum(Math.cos(middleAngle)) * straight;
            double cornerY = Math.signum(Math.sin(middleAngle)) * straight;
            for (int line = 0; line <= lines; line++) {
                double angle = Math.PI / 2 * corner + Math.PI / 2 * line / lines;
                addPoint(shape, onScreen(middleX, middleY, size, turn, face,
                        cornerX + CORNER * Math.cos(angle), cornerY + CORNER * Math.sin(angle)));
            }
        }
        shape.closePath();
        return shape;
    }

    // One dot, a circle that lies on the face, so it gets narrow together with it
    private static Shape dotShape(double middleX, double middleY, double size, Turn turn, int face, Point2D.Double dot) {
        Path2D.Double shape = new Path2D.Double();
        int lines = 14;
        for (int line = 0; line < lines; line++) {
            double angle = 2 * Math.PI * line / lines;
            addPoint(shape, onScreen(middleX, middleY, size, turn, face,
                    (dot.x * 2 - 1) * 0.88 + DOT * Math.cos(angle), (dot.y * 2 - 1) * 0.88 + DOT * Math.sin(angle)));
        }
        shape.closePath();
        return shape;
    }

    // The first point starts the shape and every other one makes a line to it
    private static void addPoint(Path2D.Double shape, Point2D.Double point) {
        if (shape.getCurrentPoint() == null) {
            shape.moveTo(point.x, point.y);
        } else {
            shape.lineTo(point.x, point.y);
        }
    }
}
