package Model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The game board and the route every piece walks on it.
 *
 * In iteration 1 we build the Easy board only, exactly like the Easy picture in the spec.
 * It has a shared track of 52 squares, and each color has a home path of five colored
 * squares that leads to the finish in the middle.
 *
 * Every piece walks the same kind of route. It starts on the start square of its color,
 * walks clockwise around the track, and when it reaches the arrow of its color it turns
 * into its home path. Together with the finish that makes the six squares of the end path
 * that the spec talks about.
 *
 * We describe the route with simple numbers. Route position 0 is the start square, and
 * the numbers go up by one for every step. The last track position is the arrow, after it
 * come the home path squares, and the finish is the last position of all.
 */
public class Board {

	public static final int TRACK_LENGTH = DifficultyLevel.EASY.getTotalTrackTileCount();
	
    // The colored squares between the arrow and the finish
    public static final int HOME_PATH_SQUARES = 5;

    // The start squares are spread evenly, so each one is 13 squares after the previous one
    private static final int SQUARES_BETWEEN_STARTS = 13;

    // In the spec picture the arrow of a color is two squares before its start square
    private static final int ARROW_DISTANCE_BEFORE_START = 2;

    // In the spec picture each star is eight squares after a start square
    private static final int SAFE_DISTANCE_AFTER_START = 8;

    // A piece walks 50 steps from its start square until it stands on its own arrow
    public static final int LAST_TRACK_POSITION = TRACK_LENGTH - ARROW_DISTANCE_BEFORE_START;

    // After the arrow come the five home path squares and then the finish
    public static final int FINISH_POSITION = LAST_TRACK_POSITION + HOME_PATH_SQUARES + 1;

    private final DifficultyLevel level;
    private final List<Square> trackSquares;
    private final Map<PlayerColor, List<Square>> homePaths;

    public Board(DifficultyLevel level) {
        if (level == null) {
            throw new IllegalArgumentException("Please choose a difficulty level.");
        }
        // The extra rings of Medium and Hard are planned for iteration 2
        if (level != DifficultyLevel.EASY) {
            throw new IllegalArgumentException("The " + level.getDisplayName()
                    + " board is added in the next iteration. Please choose Easy for now.");
        }
        this.level = level;
        this.trackSquares = buildTrack();
        this.homePaths = buildHomePaths();
    }

    private static List<Square> buildTrack() {
        List<Square> squares = new ArrayList<>();
        for (int trackIndex = 0; trackIndex < TRACK_LENGTH; trackIndex++) {
            squares.add(createTrackSquare(trackIndex));
        }
        return List.copyOf(squares);
    }

    // Decides what kind of square sits at this place of the track by checking every color
    private static Square createTrackSquare(int trackIndex) {
        for (PlayerColor color : PlayerColor.values()) {
            if (trackIndex == getStartTrackIndex(color)) {
                return new Square(SquareType.START, color, trackIndex);
            }
            if (trackIndex == getArrowTrackIndex(color)) {
                return new Square(SquareType.ARROW, color, trackIndex);
            }
            if (trackIndex == wrapAroundTrack(getStartTrackIndex(color) + SAFE_DISTANCE_AFTER_START)) {
                return new Square(SquareType.SAFE, null, trackIndex);
            }
        }
        return new Square(SquareType.REGULAR, null, trackIndex);
    }

    
    /**
     * Creates a separate home path for each of the four colors.
     * The Map connects each PlayerColor to a list of its five home path squares.
     * For example, GREEN is the key, and its five squares are the value.
     * All four paths are created even if only two or three players are playing.
     */
    private static Map<PlayerColor, List<Square>> buildHomePaths() {
        Map<PlayerColor, List<Square>> paths = new EnumMap<>(PlayerColor.class);
        for (PlayerColor color : PlayerColor.values()) {
            List<Square> path = new ArrayList<>();
            for (int homeIndex = 0; homeIndex < HOME_PATH_SQUARES; homeIndex++) {
                path.add(new Square(SquareType.HOME_PATH, color, homeIndex));
            }
            paths.put(color, List.copyOf(path));
        }
        return paths;
    }

    /**
     * The place on the track where the pieces of this color enter the board. Green starts
     * at 0 and the other colors follow clockwise, 13 squares apart.
     */
    public static int getStartTrackIndex(PlayerColor color) {
        switch (color) {
            case GREEN:
                return 0;
            case YELLOW:
                return SQUARES_BETWEEN_STARTS;
            case BLUE:
                return 2 * SQUARES_BETWEEN_STARTS;
            case RED:
                return 3 * SQUARES_BETWEEN_STARTS;
            default:
                throw new IllegalArgumentException("Unknown color " + color);
        }
    }

    /**
     * The place on the track of the arrow of this color, where its pieces turn into the home path.
     */
    public static int getArrowTrackIndex(PlayerColor color) {
        return wrapAroundTrack(getStartTrackIndex(color) - ARROW_DISTANCE_BEFORE_START);
    }

    /**
     * Keeps the track index between 0 and 51 because the board is circular.
     * For example, Green starts at index 0, but its arrow is 2 squares before it.
     * This gives index -2, which should actually be index 50.
     * Adding TRACK_LENGTH (52) before % converts -2 into 50.
     */
    private static int wrapAroundTrack(int trackIndex) {
        return (trackIndex + TRACK_LENGTH) % TRACK_LENGTH;
    }

    public DifficultyLevel getLevel() {
        return level;
    }

    /**
     * All 52 squares of the shared track in clockwise order. The list is read only.
     */
    public List<Square> getTrackSquares() {
        return trackSquares;
    }

    /**
     * The five home path squares of one color, from the arrow toward the middle.
     */
    public List<Square> getHomePath(PlayerColor color) {
        return homePaths.get(color);
    }

    /**
     * Finds the square that a piece of the given color stands on at the given route position.
     * The finish is not a square of the board, so asking for it is an error.
     */
    public Square getSquareOnRoute(PlayerColor color, int routePosition) {
        if (routePosition < 0 || routePosition >= FINISH_POSITION) {
            throw new IllegalArgumentException("Route position " + routePosition + " is not a square of the board.");
        }
        if (routePosition <= LAST_TRACK_POSITION) {
            return trackSquares.get(wrapAroundTrack(getStartTrackIndex(color) + routePosition));
        }
        return homePaths.get(color).get(routePosition - LAST_TRACK_POSITION - 1);
    }

    /**
     * Counts the squares of given type on the shared track.
     */
    public int countTrackSquaresOfType(SquareType type) {
        int count = 0;
        for (Square square : trackSquares) {
            if (square.getType() == type) {
                count++;
            }
        }
        return count;
    }
}
