package View;

import Model.GamePiece;
import Model.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds what changed on the board between two pictures of it.
 *
 * The board only gets the players again after every action, it is never told what happened.
 * So it keeps a picture of where every piece stood, and compares it with the new one. Every piece
 * that stands somewhere else now has walked there, also from the castle, back to it or to the finish.
 */
final class BoardChanges {

    // The place of a piece in the picture. On the board it is the route position of the piece.
    static final int IN_CASTLE = -1;
    static final int FINISHED = Integer.MAX_VALUE;

    /**
     * One piece that went from one place to another, forward or back.
     */
    static final class Walk {
        final GamePiece piece;
        final int from;
        final int to;

        Walk(GamePiece piece, int from, int to) {
            this.piece = piece;
            this.from = from;
            this.to = to;
        }

        /**
         * True when the piece was sent back to its castle.
         */
        boolean isSentHome() {
            return to == IN_CASTLE;
        }
    }

    // Nobody creates an object of this class, it only holds the methods below
    private BoardChanges() {
    }

    /**
     * A picture of the board, where every piece of every player stands right now.
     */
    static Map<GamePiece, Integer> picture(List<Player> players) {
        Map<GamePiece, Integer> places = new HashMap<>();
        for (Player player : players) {
            for (GamePiece piece : player.getPieces()) {
                places.put(piece, placeOf(piece));
            }
        }
        return places;
    }

    static int placeOf(GamePiece piece) {
        if (piece.isInCastle()) {
            return IN_CASTLE;
        }
        if (piece.isFinished()) {
            return FINISHED;
        }
        return piece.getRoutePosition();
    }

    /**
     * True when at least one piece stands somewhere else in the second picture.
     */
    static boolean anyChange(Map<GamePiece, Integer> before, Map<GamePiece, Integer> after) {
        return !before.equals(after);
    }

    /**
     * All the pieces that went to another place between the two pictures.
     */
    static List<Walk> walksBetween(Map<GamePiece, Integer> before, Map<GamePiece, Integer> after) {
        List<Walk> walks = new ArrayList<>();
        for (Map.Entry<GamePiece, Integer> entry : after.entrySet()) {
            Integer from = before.get(entry.getKey());
            int to = entry.getValue();
            if (from != null && from != to) {
                walks.add(new Walk(entry.getKey(), from, to));
            }
        }
        return walks;
    }
}
