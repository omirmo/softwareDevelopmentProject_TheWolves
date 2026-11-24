package Model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The game board and the route every piece walks on it.
 *
 * A board is made of track rings. Ring 0 is the cross of the Easy board, with 52 squares.
 * Medium adds a square ring of 64 squares around it, and Hard adds one more square ring of
 * 72 squares around that. Each color also has a home path of five colored squares that
 * leads to the finish in the middle.
 *
 * This class is abstract because every level builds its own rings. EasyBoard, MediumBoard
 * and HardBoard do that in their constructors, and BoardFactory decides which one to
 * create, so the rest of the game never needs to know which board class it got.
 *
 * Every piece walks the same kind of route. It starts on the start square of its color on
 * the outer ring and walks clockwise. When it reaches an arrow of its own color it moves to
 * the next inner ring, and the arrow on the cross takes it into its home path. Arrows of
 * other colors do nothing for it.
 *
 * We describe the route with simple numbers. Route position 0 is the start square and the
 * numbers go up by one for every step. After the last arrow come the five home path squares,
 * and the finish is the last position of all. The finish is not a square of the board.
 */
public abstract class Board {

    // The colored squares between the last arrow and the finish
    public static final int HOME_PATH_SQUARES = 5;

    // The cross in the middle of every board has 52 squares
    public static final int CROSS_RING_SQUARES = 52;

    // We split every ring into four equal quarters, one for each color. Green has the first
    // quarter and the other colors follow clockwise, in the order of PlayerColor.
    private static final int QUARTERS = 4;

    // On the cross the arrow of a color is two squares before the first square of its quarter,
    // and a piece that comes in from an outer ring enters one square before it
    private static final int CROSS_ARROW_BEFORE_QUARTER = 2;
    private static final int CROSS_ENTRY_BEFORE_QUARTER = 1;

    // A square ring starts at its corner. In the spec pictures the arrow of a color sits seven
    // squares before its corner, and the square just inside the arrow is six squares before
    // the corner of the next inner ring
    private static final int SQUARE_RING_ARROW_BEFORE_QUARTER = 7;
    private static final int SQUARE_RING_ENTRY_BEFORE_QUARTER = 6;

    private final DifficultyLevel level;
    // Only the sizes are collected while a subclass describes its rings, the squares come later
    private final List<Integer> ringSizes = new ArrayList<>();
    private final List<List<Square>> rings = new ArrayList<>();
    private final Map<PlayerColor, List<Square>> homePaths = new EnumMap<>(PlayerColor.class);
    private final Map<PlayerColor, List<Square>> routes = new EnumMap<>(PlayerColor.class);

    protected Board(DifficultyLevel level) {
        if (level == null) {
            throw new IllegalArgumentException("Please choose a difficulty level.");
        }
        this.level = level;
    }

    /**
     * Adds the cross of the Easy board. It must be the first ring of every board.
     */
    protected final void addCrossRing() {
        if (!ringSizes.isEmpty()) {
            throw new IllegalStateException("The cross must be the first ring of the board.");
        }
        ringSizes.add(CROSS_RING_SQUARES);
    }

    /**
     * Adds a square ring around the rings that are already there.
     */
    protected final void addSquareRing(int squareCount) {
        if (ringSizes.isEmpty()) {
            throw new IllegalStateException("A square ring needs the cross inside it.");
        }
        if (squareCount % QUARTERS != 0) {
            throw new IllegalArgumentException("A ring must split into four equal quarters.");
        }
        ringSizes.add(squareCount);
    }

    /**
     * Creates all the squares once the subclass added its rings. The start and arrow squares
     * are fixed, and the safe, question and surprise squares are placed at random, so every
     * game gets a new board, see FR BOARD 4.
     */
    protected final void finishBoard(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("A board needs a source of random numbers.");
        }
        if (!rings.isEmpty()) {
            throw new IllegalStateException("The board is already finished.");
        }
        SquarePlan plan = new SquarePlan(ringSizes);
        markStartAndArrowSquares(plan);
        plan.placeAtRandom(SquareType.SAFE, null, level.getProtectionTileCount(), random);
        for (QuestionDifficulty questionLevel : QuestionDifficulty.values()) {
            plan.placeAtRandom(SquareType.QUESTION, questionLevel, level.getQuestionTilesPerQuestionDifficulty(), random);
        }
        plan.placeAtRandom(SquareType.SURPRISE, null, level.getSurpriseTileCount(), random);
        for (int ringNumber = 0; ringNumber < ringSizes.size(); ringNumber++) {
            rings.add(plan.createSquaresOfRing(ringNumber));
        }
        for (PlayerColor color : PlayerColor.values()) {
            homePaths.put(color, buildHomePath(color));
            routes.put(color, buildRoute(color));
        }
    }

    // The start squares sit on the outer ring and every ring has one arrow of each color
    private void markStartAndArrowSquares(SquarePlan plan) {
        int outerRing = ringSizes.size() - 1;
        for (PlayerColor color : PlayerColor.values()) {
            plan.mark(outerRing, getStartIndex(color), SquareType.START, color);
            for (int ringNumber = 0; ringNumber < ringSizes.size(); ringNumber++) {
                plan.mark(ringNumber, getArrowIndex(ringNumber, color), SquareType.ARROW, color);
            }
        }
    }

    private static List<Square> buildHomePath(PlayerColor color) {
        List<Square> path = new ArrayList<>();
        for (int homeIndex = 0; homeIndex < HOME_PATH_SQUARES; homeIndex++) {
            path.add(new Square(SquareType.HOME_PATH, color, Square.NOT_ON_A_RING, homeIndex));
        }
        return List.copyOf(path);
    }

    // Walks from the start square clockwise. On every ring the piece walks until the arrow of
    // its color, then it steps inward to the next ring, and after the cross come the home path squares.
    private List<Square> buildRoute(PlayerColor color) {
        List<Square> route = new ArrayList<>();
        int outerRing = ringSizes.size() - 1;
        for (int ringNumber = outerRing; ringNumber >= 0; ringNumber--) {
            List<Square> ring = rings.get(ringNumber);
            int index;
            if (ringNumber == outerRing) {
                index = getStartIndex(color);
            } else {
                index = getEntryIndex(ringNumber, color);
            }
            int arrowIndex = getArrowIndex(ringNumber, color);
            route.add(ring.get(index));
            while (index != arrowIndex) {
                index = (index + 1) % ring.size();
                route.add(ring.get(index));
            }
        }
        route.addAll(homePaths.get(color));
        return List.copyOf(route);
    }

    // The first square of the quarter of a color on a ring
    private int getQuarterStart(int ringNumber, PlayerColor color) {
        return color.ordinal() * ringSizes.get(ringNumber) / QUARTERS;
    }

    // The start square of a color is the first square of its quarter on the outer ring.
    // On Easy that is the start square of iteration 1, on Medium and Hard it is the outer corner.
    private int getStartIndex(PlayerColor color) {
        return getQuarterStart(ringSizes.size() - 1, color);
    }

    private int getArrowIndex(int ringNumber, PlayerColor color) {
        int distance = ringNumber == 0 ? CROSS_ARROW_BEFORE_QUARTER : SQUARE_RING_ARROW_BEFORE_QUARTER;
        return wrapAroundRing(ringNumber, getQuarterStart(ringNumber, color) - distance);
    }

    private int getEntryIndex(int ringNumber, PlayerColor color) {
        int distance = ringNumber == 0 ? CROSS_ENTRY_BEFORE_QUARTER : SQUARE_RING_ENTRY_BEFORE_QUARTER;
        return wrapAroundRing(ringNumber, getQuarterStart(ringNumber, color) - distance);
    }

    /**
     * Keeps a square number inside its ring, because the rings are circular. For example the
     * arrow of green on the cross is 2 squares before square 0, which gives minus 2, and
     * adding the ring size turns it into 50.
     */
    private int wrapAroundRing(int ringNumber, int index) {
        int size = ringSizes.get(ringNumber);
        return (index % size + size) % size;
    }

    public DifficultyLevel getLevel() {
        return level;
    }

    public int getRingCount() {
        return rings.size();
    }

    /**
     * All squares of one ring in clockwise order. Ring 0 is the cross. The list is read only.
     */
    public List<Square> getRing(int ringNumber) {
        return rings.get(ringNumber);
    }

    /**
     * The five home path squares of one color, from the last arrow toward the middle.
     */
    public List<Square> getHomePath(PlayerColor color) {
        return homePaths.get(color);
    }

    /**
     * Every square a piece of this color walks on, from its start square to the last home
     * path square. The list is read only.
     */
    public List<Square> getRoute(PlayerColor color) {
        return routes.get(color);
    }

    /**
     * The route position of the finish. It is the same for every color of one board.
     */
    public int getFinishPosition() {
        return routes.get(PlayerColor.GREEN).size();
    }

    /**
     * The route position of the last arrow, the last square before the home path.
     */
    public int getLastTrackPosition() {
        return getFinishPosition() - HOME_PATH_SQUARES - 1;
    }

    /**
     * True when this route position is one of the home path squares.
     */
    public boolean isHomePathPosition(int routePosition) {
        return routePosition > getLastTrackPosition() && routePosition < getFinishPosition();
    }

    public Square getStartSquare(PlayerColor color) {
        return routes.get(color).get(0);
    }

    /**
     * Finds the square that a piece of the given color stands on at the given route position.
     * The finish is not a square of the board, so asking for it is an error.
     */
    public Square getSquareOnRoute(PlayerColor color, int routePosition) {
        if (routePosition < 0 || routePosition >= getFinishPosition()) {
            throw new IllegalArgumentException("Route position " + routePosition + " is not a square of the board.");
        }
        return routes.get(color).get(routePosition);
    }

    /**
     * Counts the squares of the given type on all the rings together.
     */
    public int countTrackSquaresOfType(SquareType type) {
        int count = 0;
        for (List<Square> ring : rings) {
            for (Square square : ring) {
                if (square.getType() == type) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Counts the question squares of one question level on all the rings.
     */
    public int countQuestionSquares(QuestionDifficulty questionLevel) {
        int count = 0;
        for (List<Square> ring : rings) {
            for (Square square : ring) {
                if (square.getQuestionDifficulty() == questionLevel) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Remembers what every square of the rings will become, before the squares are created.
     * A square object never changes after it is made, so we decide everything here first.
     */
    private static class SquarePlan {

        private final List<SquareType[]> types = new ArrayList<>();
        private final List<PlayerColor[]> colors = new ArrayList<>();
        private final List<QuestionDifficulty[]> questionLevels = new ArrayList<>();

        SquarePlan(List<Integer> ringSizes) {
            for (int size : ringSizes) {
                SquareType[] ringTypes = new SquareType[size];
                Arrays.fill(ringTypes, SquareType.REGULAR);
                types.add(ringTypes);
                colors.add(new PlayerColor[size]);
                questionLevels.add(new QuestionDifficulty[size]);
            }
        }

        void mark(int ringNumber, int index, SquareType type, PlayerColor color) {
            types.get(ringNumber)[index] = type;
            colors.get(ringNumber)[index] = color;
        }

        // Special squares go only on regular squares of the rings, never on start or arrow
        // squares and never on top of each other. Two of them may still sit next to each other.
        void placeAtRandom(SquareType type, QuestionDifficulty questionLevel, int howMany, Random random) {
            for (int placed = 0; placed < howMany; placed++) {
                List<int[]> freeSquares = new ArrayList<>();
                for (int ringNumber = 0; ringNumber < types.size(); ringNumber++) {
                    SquareType[] ringTypes = types.get(ringNumber);
                    for (int index = 0; index < ringTypes.length; index++) {
                        if (ringTypes[index] == SquareType.REGULAR) {
                            freeSquares.add(new int[] {ringNumber, index});
                        }
                    }
                }
                int[] chosen = freeSquares.get(random.nextInt(freeSquares.size()));
                types.get(chosen[0])[chosen[1]] = type;
                questionLevels.get(chosen[0])[chosen[1]] = questionLevel;
            }
        }

        List<Square> createSquaresOfRing(int ringNumber) {
            SquareType[] ringTypes = types.get(ringNumber);
            List<Square> squares = new ArrayList<>();
            for (int index = 0; index < ringTypes.length; index++) {
                squares.add(new Square(ringTypes[index], colors.get(ringNumber)[index], ringNumber, index,
                        questionLevels.get(ringNumber)[index]));
            }
            return List.copyOf(squares);
        }
    }
}
