package View;

import Model.Board;
import Model.PlayerColor;
import Model.Square;
import Model.Texts;

import java.awt.Point;
import java.util.HashMap;
import java.util.Map;

/**
 * Knows what to explain about every place of a board when the mouse rests on it.
 *
 * The places are the squares of the rings and of the home paths, the four castles and the finish in
 * the middle. The board does not change during a game, so the names of the explanations are found
 * once for a new board. The words are read later, so they always have the language of the game.
 */
final class SquareHelp {

    // How many squares wide a castle and the finish are
    private static final int CASTLE_WIDTH = 6;
    private static final int FINISH_WIDTH = 3;

    // The name of the text of every place, by its column and its row
    private final Map<Point, String> names = new HashMap<>();

    SquareHelp(Board board, BoardLayout layout) {
        for (PlayerColor color : PlayerColor.values()) {
            addPlace(layout.getCastleCorner(color), CASTLE_WIDTH, "sq.castle");
        }
        addPlace(layout.getCenterCorner(), FINISH_WIDTH, "sq.finish");
        for (int ring = 0; ring < board.getRingCount(); ring++) {
            for (Square square : board.getRing(ring)) {
                names.put(layout.getTrackCell(square), nameFor(square));
            }
        }
        for (PlayerColor color : PlayerColor.values()) {
            for (Square square : board.getHomePath(color)) {
                names.put(layout.getHomePathCell(color, square.getIndexInPath()), nameFor(square));
            }
        }
    }

    private void addPlace(Point corner, int width, String name) {
        for (int column = 0; column < width; column++) {
            for (int row = 0; row < width; row++) {
                names.put(new Point(corner.x + column, corner.y + row), name);
            }
        }
    }

    /**
     * The name of the text that explains this kind of square.
     */
    static String nameFor(Square square) {
        switch (square.getType()) {
            case START:
                return "sq.start";
            case SAFE:
                return "sq.safe";
            case ARROW:
                return "sq.arrow";
            case HOME_PATH:
                return "sq.homePath";
            case SURPRISE:
                return "sq.surprise";
            case QUESTION:
                // The number of squares to move is different in every level
                switch (square.getQuestionDifficulty()) {
                    case EASY:
                        return "sq.question.easy";
                    case MEDIUM:
                        return "sq.question.medium";
                    default:
                        return "sq.question.hard";
                }
            default:
                return "sq.regular";
        }
    }

    /**
     * The explanation of the place in this column and row, or null when there is nothing to explain.
     */
    String textAt(int column, int row) {
        String name = names.get(new Point(column, row));
        if (name == null) {
            return null;
        }
        return Texts.get(name);
    }
}
