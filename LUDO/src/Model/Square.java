package Model;

/**
 * One square of the board.
 *
 * A square knows its type, the color it belongs to and its number inside its path.
 * Squares of the shared track are numbered 0 to 51 in clockwise order. Home path squares
 * are numbered 0 to 4 from the arrow toward the middle of the board.
 *
 * Start, arrow and home path squares belong to one color. Regular and safe squares belong
 * to nobody, and then the color is null.
 */
public class Square {

    private final SquareType type;
    private final PlayerColor color;
    private final int indexInPath;

    public Square(SquareType type, PlayerColor color, int indexInPath) {
        if (type == null) {
            throw new IllegalArgumentException("Every square needs a type.");
        }
        boolean typeNeedsColor;

        if (type == SquareType.START ||
            type == SquareType.ARROW ||
            type == SquareType.HOME_PATH) {
            typeNeedsColor = true;
        } else {
            typeNeedsColor = false;
        }        if (typeNeedsColor && color == null) {
            throw new IllegalArgumentException("A " + type + " square must belong to a color.");
        }
        if (!typeNeedsColor && color != null) {
            throw new IllegalArgumentException("A " + type + " square cannot belong to a color.");
        }
        this.type = type;
        this.color = color;
        this.indexInPath = indexInPath;
    }

    public SquareType getType() {
        return type;
    }

    /**
     * The color this square belongs to, or null for regular and safe squares.
     */
    public PlayerColor getColor() {
        return color;
    }

    public int getIndexInPath() {
        return indexInPath;
    }

    public boolean isOnHomePath() {
        return type == SquareType.HOME_PATH;
    }

    @Override
    public String toString() {
        if (color == null) {
            return type + " square " + indexInPath;
        }
        return color.getDisplayName() + " " + type + " square " + indexInPath;
    }
}
