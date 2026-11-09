
package Model;

/**
 * One square of the board.
 *
 * A square knows its type and its number inside its path.
 * Squares of the shared track are numbered 0 to 51 in clockwise order.
 * Home path squares are numbered 0 to 4 from the arrow toward the middle.
 *
 * TODO: Add PlayerColor in a future commit.
 * Start, arrow and home path squares will belong to a player color.
 */
public class Square {

    private final SquareType type;
    private final int indexInPath;

    public Square(SquareType type, int indexInPath) {

        if (type == null) {
            throw new IllegalArgumentException("Every square needs a type.");
        }

        this.type = type;
        this.indexInPath = indexInPath;
    }

    public SquareType getType() {
        return type;
    }

    public int getIndexInPath() {
        return indexInPath;
    }

    public boolean isOnHomePath() {
        return type == SquareType.HOME_PATH;
    }

    @Override
    public String toString() {
        return type + " square " + indexInPath;
    }
}
