package Model;

/**
 * One square of the board.
 *
 * A square knows its type, the color it belongs to, the track ring it sits on and its
 * number inside that ring. Ring 0 is the cross of the Easy board in the middle, ring 1 is
 * the ring of 64 squares around it and ring 2 is the ring of 72 squares of the Hard board.
 * The squares of a ring are numbered in clockwise order.
 *
 * Home path squares are not on a ring, so their ring number is the constant for no ring, and
 * their number goes from 0 next to the last arrow up to 4 next to the finish.
 *
 * Start, arrow and home path squares belong to one color. The other squares belong to
 * nobody, and then the color is null. Only a question square has a question level.
 */
public class Square {

    // The ring number of a home path square, because the home path is not part of any ring
    public static final int NOT_ON_A_RING = -1;

    private final SquareType type;
    private final PlayerColor color;
    private final int ringNumber;
    private final int indexInPath;
    private final QuestionDifficulty questionDifficulty;

    public Square(SquareType type, PlayerColor color, int ringNumber, int indexInPath) {
        this(type, color, ringNumber, indexInPath, null);
    }

    public Square(SquareType type, PlayerColor color, int ringNumber, int indexInPath, QuestionDifficulty questionDifficulty) {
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
        }
        if (typeNeedsColor && color == null) {
            throw new IllegalArgumentException("A " + type + " square must belong to a color.");
        }
        if (!typeNeedsColor && color != null) {
            throw new IllegalArgumentException("A " + type + " square cannot belong to a color.");
        }
        // A question square needs to know which level of question it asks, and no other square has one
        if (type == SquareType.QUESTION && questionDifficulty == null) {
            throw new IllegalArgumentException("A question square needs a question level.");
        }
        if (type != SquareType.QUESTION && questionDifficulty != null) {
            throw new IllegalArgumentException("Only a question square has a question level.");
        }
        this.type = type;
        this.color = color;
        this.ringNumber = ringNumber;
        this.indexInPath = indexInPath;
        this.questionDifficulty = questionDifficulty;
    }

    public SquareType getType() {
        return type;
    }

    /**
     * The color this square belongs to, or null for squares that belong to nobody.
     */
    public PlayerColor getColor() {
        return color;
    }

    /**
     * The ring of the square. A home path square gives the constant for no ring.
     */
    public int getRingNumber() {
        return ringNumber;
    }

    public int getIndexInPath() {
        return indexInPath;
    }

    /**
     * The question level of a question square, or null for every other square.
     */
    public QuestionDifficulty getQuestionDifficulty() {
        return questionDifficulty;
    }

    public boolean isOnHomePath() {
        return type == SquareType.HOME_PATH;
    }

    public boolean isProtected() {
        return type.isProtected();
    }

    @Override
    public String toString() {
        if (type == SquareType.QUESTION) {
            return questionDifficulty.getDisplayName() + " question square";
        }
        if (color == null) {
            return type + " square " + indexInPath + " of ring " + ringNumber;
        }
        return color.getDisplayName() + " " + type + " square " + indexInPath;
    }
}
