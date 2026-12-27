package View;

import Model.Board;
import Model.GamePiece;
import Model.Player;
import Model.PlayerColor;
import Model.Square;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds the marks the board draws to help the players follow the game.
 *
 * A Double Block, two or more pieces of one player on one square, gets a pale shield in the
 * color of its owner, so everybody sees that no other piece can pass there. After a move, the
 * square where a piece landed gets a ring, and the square a captured piece was sent home from gets
 * a cross. These two marks fade away in a few seconds, the shield stays as long as the block does.
 */
final class BoardMarks {

    // How long a ring or a cross stays on the board until it has faded away
    static final int LIFE_MILLIS = 3000;
    // How strong a new mark is, from 0 that cannot be seen to 255 that is fully solid
    static final int FIRST_ALPHA = 220;

    /**
     * The two kinds of short marks.
     */
    enum Kind {
        // A piece landed on this square
        LANDED,
        // A piece was sent back to its castle from this square
        SENT_HOME
    }

    /**
     * One short mark on one square, in the color of the piece it is about.
     */
    static final class EventMark {
        final Square square;
        final PlayerColor color;
        final Kind kind;

        EventMark(Square square, PlayerColor color, Kind kind) {
            this.square = square;
            this.color = color;
            this.kind = kind;
        }
    }

    // Nobody creates an object of this class, it only holds the methods below
    private BoardMarks() {
    }

    /**
     * Every square of the track that holds a Double Block, with the color of its owner.
     * The home path squares are left out, the pieces of the other players never come there anyway.
     */
    static Map<Square, PlayerColor> findBlocks(Board board, List<Player> players) {
        Map<Square, PlayerColor> blocks = new LinkedHashMap<>();
        for (Player player : players) {
            Map<Square, Integer> piecesPerSquare = new HashMap<>();
            for (GamePiece piece : player.getPieces()) {
                if (!piece.isOnBoard()) {
                    continue;
                }
                Square square = board.getSquareOnRoute(piece.getOwnerColor(), piece.getRoutePosition());
                if (!square.isOnHomePath()) {
                    piecesPerSquare.merge(square, 1, Integer::sum);
                }
            }
            for (Map.Entry<Square, Integer> entry : piecesPerSquare.entrySet()) {
                if (entry.getValue() >= 2) {
                    blocks.put(entry.getKey(), player.getColor());
                }
            }
        }
        return blocks;
    }

    /**
     * The short marks of the changes between two pictures of the board, see BoardChanges.
     * A piece that reached a new square of the board gets a ring there, also when it just left
     * its castle. A piece that went back to its castle gets a cross on the square it was on.
     */
    static List<EventMark> marksBetween(Board board, Map<GamePiece, Integer> before, Map<GamePiece, Integer> after) {
        List<EventMark> marks = new ArrayList<>();
        for (Map.Entry<GamePiece, Integer> entry : after.entrySet()) {
            GamePiece piece = entry.getKey();
            Integer from = before.get(piece);
            int to = entry.getValue();
            if (from == null || from == to) {
                continue;
            }
            if (to == BoardChanges.IN_CASTLE && from != BoardChanges.FINISHED) {
                marks.add(new EventMark(board.getSquareOnRoute(piece.getOwnerColor(), from), piece.getOwnerColor(),
                        Kind.SENT_HOME));
            } else if (to != BoardChanges.FINISHED && to != BoardChanges.IN_CASTLE) {
                marks.add(new EventMark(board.getSquareOnRoute(piece.getOwnerColor(), to), piece.getOwnerColor(),
                        Kind.LANDED));
            }
        }
        return marks;
    }

    /**
     * How strong a short mark is after it was shown for the given time. It fades evenly from
     * FIRST_ALPHA down to 0 at the end of its life.
     */
    static int alphaAt(long ageMillis) {
        if (ageMillis <= 0) {
            return FIRST_ALPHA;
        }
        if (ageMillis >= LIFE_MILLIS) {
            return 0;
        }
        return (int) (FIRST_ALPHA * (LIFE_MILLIS - ageMillis) / LIFE_MILLIS);
    }
}
