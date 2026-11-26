package View;

import Model.PlayerColor;
import Model.Square;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Says where every part of a board is drawn on the screen.
 *
 * The Easy board is a grid of 15 by 15 cells, like the Easy picture in the spec. Every extra
 * ring of Medium and Hard adds one cell on each side, so Medium is 17 by 17 and Hard is 19
 * by 19. The cross of the Easy board stays in the middle and the castles move with it.
 *
 * Each Point here holds a column in x and a row in y, counted from the top left cell. The
 * model numbers the squares of every ring and of the home paths, and this class turns those
 * numbers into cells. That keeps the drawing out of the model and the rules out of the view.
 */
public final class BoardLayout {

    // The cross alone needs 15 by 15 cells
    private static final int CROSS_GRID_SIZE = 15;

    // The cells of the cross, as on the Easy board of iteration 1, before moving them to the middle
    private static final List<Point> CROSS_CELLS = buildCrossCells();

    private final int ringCount;
    // How many cells the cross moves right and down to make room for the outer rings
    private final int offset;

    public BoardLayout(int ringCount) {
        if (ringCount < 1) {
            throw new IllegalArgumentException("A board has at least the cross.");
        }
        this.ringCount = ringCount;
        this.offset = ringCount - 1;
    }

    // Walks around the cross shape clockwise, starting on the start square of green on Easy.
    // The order must match the square numbers of the model, so square 0 is the green start of Easy.
    private static List<Point> buildCrossCells() {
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
     * How many cells the board has on each side.
     */
    public int getGridSize() {
        return CROSS_GRID_SIZE + 2 * offset;
    }

    /**
     * The cell of a square of one of the rings.
     */
    public Point getTrackCell(Square square) {
        int ringNumber = square.getRingNumber();
        int index = square.getIndexInPath();
        if (ringNumber == 0) {
            Point crossCell = CROSS_CELLS.get(index);
            return new Point(crossCell.x + offset, crossCell.y + offset);
        }
        return getSquareRingCell(ringNumber, index);
    }

    // A square ring is walked clockwise from its top left corner. The outer ring touches the
    // edge of the grid, and every ring further inside starts one cell further in.
    private Point getSquareRingCell(int ringNumber, int index) {
        int edge = ringCount - 1 - ringNumber;
        int cellsPerSide = CROSS_GRID_SIZE + 2 * ringNumber - 1;
        int first = edge;
        int last = edge + cellsPerSide;
        if (index < cellsPerSide) {
            return new Point(first + index, first);
        }
        if (index < 2 * cellsPerSide) {
            return new Point(last, first + index - cellsPerSide);
        }
        if (index < 3 * cellsPerSide) {
            return new Point(last - (index - 2 * cellsPerSide), last);
        }
        return new Point(first, last - (index - 3 * cellsPerSide));
    }

    /**
     * The cell of a home path square. Number 0 is the square right after the last arrow.
     */
    public Point getHomePathCell(PlayerColor color, int homeIndex) {
        switch (color) {
            case GREEN:
                return new Point(1 + homeIndex + offset, 7 + offset);
            case YELLOW:
                return new Point(7 + offset, 1 + homeIndex + offset);
            case BLUE:
                return new Point(13 - homeIndex + offset, 7 + offset);
            case RED:
                return new Point(7 + offset, 13 - homeIndex + offset);
            default:
                throw new IllegalArgumentException("Unknown color " + color);
        }
    }

    /**
     * The top left cell of the castle of a color. Every castle is 6 by 6 cells.
     */
    public Point getCastleCorner(PlayerColor color) {
        switch (color) {
            case GREEN:
                return new Point(offset, offset);
            case YELLOW:
                return new Point(9 + offset, offset);
            case BLUE:
                return new Point(9 + offset, 9 + offset);
            case RED:
                return new Point(offset, 9 + offset);
            default:
                throw new IllegalArgumentException("Unknown color " + color);
        }
    }

    /**
     * The top left cell of the 3 by 3 middle where the four finish triangles are.
     */
    public Point getCenterCorner() {
        return new Point(6 + offset, 6 + offset);
    }

    /**
     * The middle of the waiting spot of a piece inside its castle, in cell units.
     * Pieces 1 and 2 wait in the upper row, pieces 3 and 4 in the lower row.
     */
    public Point2D.Double getCastleSpot(PlayerColor color, int pieceNumber) {
        Point corner = getCastleCorner(color);
        int column = (pieceNumber - 1) % 2;
        int row = (pieceNumber - 1) / 2;
        return new Point2D.Double(corner.x + 2 + 2 * column, corner.y + 2 + 2 * row);
    }

    /**
     * The middle of the colored triangle in the center where finished pieces are drawn.
     */
    public Point2D.Double getFinishSpot(PlayerColor color) {
        switch (color) {
            case GREEN:
                return new Point2D.Double(6.7 + offset, 7.5 + offset);
            case YELLOW:
                return new Point2D.Double(7.5 + offset, 6.7 + offset);
            case BLUE:
                return new Point2D.Double(8.3 + offset, 7.5 + offset);
            case RED:
                return new Point2D.Double(7.5 + offset, 8.3 + offset);
            default:
                throw new IllegalArgumentException("Unknown color " + color);
        }
    }

    /**
     * Which way the arrows of a color point, as one step in x and y. All arrows of one color
     * sit on the same side of the board and point inward, toward the home path.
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
