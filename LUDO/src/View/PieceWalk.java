package View;

import Model.GamePiece;

import java.util.ArrayList;
import java.util.List;

/**
 * One piece that jumps from square to square along its route on the screen.
 *
 * The game has already moved the piece, the walk only shows the way it went. In every jump the piece
 * goes up toward the player who looks at the board and comes down on the next square. A long walk on
 * the Hard board jumps faster and lower, so no walk takes longer than about two and a half seconds.
 * A piece that leaves its castle, that is sent back to it, or that wins a free way to the finish makes
 * one long and high jump.
 *
 * The walk does not count pictures, it only answers where the piece is after some time. So it takes
 * the same time on a slow computer and on a fast one.
 */
final class PieceWalk {

    // The time of one jump to the next square in a short walk
    static final int JUMP_MILLIS = 280;
    // No walk takes longer than this
    static final int MOST_MILLIS = 2400;
    // The time of one long jump, for example from the castle to the start square
    static final int LONG_JUMP_MILLIS = 750;
    // The dice never move a piece more squares than this. A longer way is a gift, and it is one jump.
    static final int MOST_STEPS = 30;

    // How high the jumps are, counted in squares
    private static final double HIGH = 1.4;
    private static final double LOW = 0.5;
    private static final double LONG_JUMP_HIGH = 3;
    // The piece stands still for this part of every jump, half of it before and half of it after
    private static final double REST = 0.2;

    /**
     * Where the piece is at one moment, somewhere between two places of its way.
     */
    static final class Moment {
        // The number of the stop the piece jumps from, the next stop is the one it jumps to
        final int stop;
        // Which part of the way between the two stops is behind the piece, from 0 to 1
        final double part;
        // How high the piece is above the board, counted in squares
        final double height;

        Moment(int stop, double part, double height) {
            this.stop = stop;
            this.part = part;
            this.height = height;
        }
    }

    private final GamePiece piece;
    // The places on the way, the first is where the piece stood and the last is where it stands now
    private final List<Integer> stops;
    private final int startMillis;
    private final int jumpMillis;
    private final double jumpHeight;

    /**
     * A walk that starts after the given time, so a captured piece can wait for the piece that captures it.
     * The finish is the route position of the finish of this board.
     */
    PieceWalk(BoardChanges.Walk walk, int finish, int startMillis) {
        this.piece = walk.piece;
        this.stops = stopsBetween(walk.from, walk.to, finish);
        this.startMillis = startMillis;
        int jumps = stops.size() - 1;
        if (isLongJump(walk.from, walk.to, finish)) {
            this.jumpMillis = LONG_JUMP_MILLIS;
            this.jumpHeight = LONG_JUMP_HIGH;
        } else {
            this.jumpMillis = Math.min(JUMP_MILLIS, MOST_MILLIS / jumps);
            this.jumpHeight = Math.max(LOW, HIGH * jumpMillis / JUMP_MILLIS);
        }
    }

    // A way that starts or ends in the castle, and a way longer than the dice can give
    private static boolean isLongJump(int from, int to, int finish) {
        if (from == BoardChanges.IN_CASTLE || to == BoardChanges.IN_CASTLE || from == BoardChanges.FINISHED) {
            return true;
        }
        return Math.abs(Math.min(to, finish) - from) > MOST_STEPS;
    }

    /**
     * All the places of the way from one place to another, with the first and the last. A walk back
     * gives the positions going down, and a long jump has only its two ends.
     */
    static List<Integer> stopsBetween(int from, int to, int finish) {
        List<Integer> stops = new ArrayList<>();
        stops.add(from);
        if (isLongJump(from, to, finish)) {
            stops.add(to);
            return stops;
        }
        int direction = to < from ? -1 : 1;
        int position = from;
        // The finish has its own place in the picture of the board, so the steps end right before it
        while (position != to) {
            position += direction;
            if (position == finish) {
                position = to;
            }
            stops.add(position);
        }
        return stops;
    }

    GamePiece getPiece() {
        return piece;
    }

    List<Integer> getStops() {
        return stops;
    }

    /**
     * The time at which the piece has arrived, counted from the start of the whole movement.
     */
    int getEndMillis() {
        return startMillis + jumpMillis * (stops.size() - 1);
    }

    /**
     * True while the piece still waits for its turn to move.
     */
    boolean isWaiting(double millis) {
        return millis < startMillis;
    }

    /**
     * How many times the piece already came down on a square after this time, from 0 to the number of
     * its jumps. The board asks it in every picture, so every step can be heard.
     */
    int countLandings(double millis) {
        // The piece is down again a little before the end of every jump, because then it rests
        double jumps = (millis - startMillis) / jumpMillis + REST / 2;
        return (int) Math.max(0, Math.min(stops.size() - 1, Math.floor(jumps)));
    }

    /**
     * Where the piece is after this time. Before the walk it is at the first stop, after it at the last.
     */
    Moment momentAt(double millis) {
        double jumps = Math.max(0, (millis - startMillis) / jumpMillis);
        int last = stops.size() - 2;
        if (jumps >= last + 1) {
            return new Moment(last, 1, 0);
        }
        int stop = (int) jumps;
        double inside = jumps - stop;
        // The piece touches the square for a short time before it jumps and after it comes down
        double part = Math.max(0, Math.min(1, (inside - REST / 2) / (1 - REST)));
        return new Moment(stop, part, jumpHeight * 4 * part * (1 - part));
    }
}
