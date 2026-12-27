package View;

import Model.GamePiece;

import java.util.ArrayList;
import java.util.List;

/**
 * One piece that walks square by square along its route on the screen.
 *
 * The game has already moved the piece, the walk only shows the way it went. The board paints
 * the piece at the current square of the walk, and its timer moves the walk on one frame at a time.
 * Every square is shown for a few frames, but a long walk on the Hard board goes faster, so no walk
 * takes longer than about one and a half seconds and the game never feels slow.
 */
final class PieceWalk {

    // The time of one frame of the board timer
    static final int FRAME_MILLIS = 40;
    // A short walk shows every square for this many frames
    static final int FRAMES_PER_SQUARE = 3;
    // No walk takes more frames than this, about one and a half seconds
    static final int MOST_FRAMES = 38;

    private final GamePiece piece;
    // The route positions the piece passes, the last one is where it stands now
    private final List<Integer> positions;
    private final int framesPerSquare;
    private int frame = 0;

    PieceWalk(GamePiece piece, int from, int to) {
        this.piece = piece;
        this.positions = stepsBetween(from, to);
        // A long walk gives every square fewer frames, but at least one
        this.framesPerSquare = Math.max(1, Math.min(FRAMES_PER_SQUARE, MOST_FRAMES / Math.max(1, positions.size())));
    }

    /**
     * The route positions from one place to another, without the first and with the last.
     * A walk back gives the positions going down.
     */
    static List<Integer> stepsBetween(int from, int to) {
        List<Integer> steps = new ArrayList<>();
        int direction = 1;
        if (to < from) {
            direction = -1;
        }
        int position = from;
        while (position != to) {
            position += direction;
            steps.add(position);
        }
        return steps;
    }

    GamePiece getPiece() {
        return piece;
    }

    /**
     * The route position where the piece is shown now.
     */
    int currentPosition() {
        int index = Math.min(frame / framesPerSquare, positions.size() - 1);
        return positions.get(index);
    }

    /**
     * Moves the walk on by one frame. Returns false when the piece has arrived.
     */
    boolean nextFrame() {
        frame++;
        return frame < positions.size() * framesPerSquare;
    }

    boolean isDone() {
        return positions.isEmpty() || frame >= positions.size() * framesPerSquare;
    }
}
