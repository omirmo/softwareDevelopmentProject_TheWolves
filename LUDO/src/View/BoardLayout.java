package View;

import Model.PlayerColor;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Says where every part of the Easy board is drawn on the screen.
 *
 * The Easy board is a grid of 15 by 15 cells, like the Easy picture in the spec. Each Point
 * here holds a column in x and a row in y, counted from the top left cell. The model numbers
 * the squares of the track and the home paths, and this class turns those numbers into
 * cells. That keeps the drawing out of the model and the rules out of the view.
 */
public final class BoardLayout {

    public static final int GRID_SIZE = 15;

    private static final List<Point> TRACK_CELLS = buildTrackCells();

    // Nobody should create an object of this class, it only has static methods
    private BoardLayout() {
    }

    // Walks around the cross shape clockwise, starting on the start square of green.
    // The order must match the track numbers of the model, so square 0 is the green start.
    private static List<Point> buildTrackCells() {
        List<Point> cells = new ArrayList<>();
        // Left arm, upper row, walking right toward the middle
        for (int column = 1; column <= 5; column++) {
            cells.add(new Point(column, 6));
        }
        // Top arm, left column, walking up
        for (int row = 5; row >= 0; row--) {
            cells.add(new Point(6, row));
        }
        // The two cells at the top end of the cross
        cells.add(new Point(7, 0));
        cells.add(new Point(8, 0));
        // Top arm, right column, walking down
        for (int row = 1; row <= 5; row++) {
            cells.add(new Point(8, row));
        }
        // Right arm, upper row, walking right
        for (int column = 9; column <= 14; column++) {
            cells.add(new Point(column, 6));
        }
        // The two cells at the right end of the cross
        cells.add(new Point(14, 7));
        cells.add(new Point(14, 8));
        // Right arm, lower row, walking left
        for (int column = 13; column >= 9; column--) {
            cells.add(new Point(column, 8));
        }
        // Bottom arm, right column, walking down
        for (int row = 9; row <= 14; row++) {
            cells.add(new Point(8, row));
        }
        // The two cells at the bottom end of the cross
        cells.add(new Point(7, 14));
        cells.add(new Point(6, 14));
        // Bottom arm, left column, walking up
        for (int row = 13; row >= 9; row--) {
            cells.add(new Point(6, row));
        }
        // Left arm, lower row, walking left
        for (int column = 5; column >= 0; column--) {
            cells.add(new Point(column, 8));
        }
        // The two cells at the left end, the last one sits just before the green start
        cells.add(new Point(0, 7));
        cells.add(new Point(0, 6));
        return List.copyOf(cells);
    }

    /**
     * The cell of a square of the shared track, using the track number of the model.
     */
    public static Point getTrackCell(int trackIndex) {
        return TRACK_CELLS.get(trackIndex);
    }

    /**
     * The cell of a home path square. Number 0 is the square right after the arrow.
     */
    public static Point getHomePathCell(PlayerColor color, int homeIndex) {
        switch (color) {
            case GREEN:
                return new Point(1 + homeIndex, 7);
            case YELLOW:
                return new Point(7, 1 + homeIndex);
            case BLUE:
                return new Point(13 - homeIndex, 7);
            case RED:
                return new Point(7, 13 - homeIndex);
            default:
                throw new IllegalArgumentException("Unknown color " + color);
        }
    }

    /**
     * The top left cell of the castle of a color. Every castle is 6 by 6 cells.
     */
    public static Point getCastleCorner(PlayerColor color) {
        switch (color) {
            case GREEN:
                return new Point(0, 0);
            case YELLOW:
                return new Point(9, 0);
            case BLUE:
                return new Point(9, 9);
            case RED:
                return new Point(0, 9);
            default:
                throw new IllegalArgumentException("Unknown color " + color);
        }
    }

    /**
     * The middle of the waiting spot of a piece inside its castle, in cell units.
     * Pieces 1 and 2 wait in the upper row, pieces 3 and 4 in the lower row.
     */
    public static Point2D.Double getCastleSpot(PlayerColor color, int pieceNumber) {
        Point corner = getCastleCorner(color);
        int column = (pieceNumber - 1) % 2;
        int row = (pieceNumber - 1) / 2;
        return new Point2D.Double(corner.x + 2 + 2 * column, corner.y + 2 + 2 * row);
    }

    /**
     * The middle of the colored triangle in the center where finished pieces are drawn.
     */
    public static Point2D.Double getFinishSpot(PlayerColor color) {
        switch (color) {
            case GREEN:
                return new Point2D.Double(6.7, 7.5);
            case YELLOW:
                return new Point2D.Double(7.5, 6.7);
            case BLUE:
                return new Point2D.Double(8.3, 7.5);
            case RED:
                return new Point2D.Double(7.5, 8.3);
            default:
                throw new IllegalArgumentException("Unknown color " + color);
        }
    }

    /**
     * Which way the arrow of a color points, as one step in x and y. It points into the home path.
     */
    public static Point getArrowDirection(PlayerColor color) {
        switch (color) {
            case GREEN:
                return new Point(1, 0);
            case YELLOW:
                return new Point(0, 1);
            case BLUE:
                return new Point(-1, 0);
            case RED:
                return new Point(0, -1);
            default:
                throw new IllegalArgumentException("Unknown color " + color);
        }
    }
}
