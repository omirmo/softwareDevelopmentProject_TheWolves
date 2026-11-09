package Model;

import java.util.List;
import java.util.Optional;

/**
 * The three difficulty levels and the numbers the specification gives for each one.
 *
 * We keep these numbers here as data instead of spreading if statements around the code.
 * The board reads these values, and if the course changes a number we only need to change
 * it in this file.
 *
 * All levels share the regular track of 52 squares. Medium adds a ring of 64 squares
 * around it, and Hard adds that ring of 64 squares plus another ring of 72 squares.
 */
public enum DifficultyLevel {
    EASY("Easy", List.of(52), 4, 4, 0, 0, null),
    MEDIUM("Medium", List.of(52, 64), 8, 8, 6, 2, DiceType.BOOST),
    HARD("Hard", List.of(52, 64, 72), 12, 12, 9, 3, DiceType.ULTRA_BOOST);

    // Every level has one start square per color, so there are always four of them
    public static final int START_TILE_COUNT = 4;

    // The spec gives each color an end path of 6 squares. On our board these are the
    // five colored squares after the arrow and then the finish in the middle.
    public static final int HOME_PATH_TILES_PER_COLOR = 6;

    // Question squares come in three question difficulties, easy, medium and hard,
    // and the spec gives the same number of squares to each of them
    private static final int QUESTION_DIFFICULTY_COUNT = 3;

    private final String displayName;
    private final List<Integer> trackTileCounts;
    private final int protectionTileCount;
    private final int arrowTileCount;
    private final int questionTileCount;
    private final int surpriseTileCount;
    // Stays null on the Easy level, because Easy uses only the regular step die
    private final DiceType multiplierDiceType;

    DifficultyLevel(String displayName, List<Integer> trackTileCounts, int protectionTileCount, int arrowTileCount,
                    int questionTileCount, int surpriseTileCount, DiceType multiplierDiceType) {
        this.displayName = displayName;
        this.trackTileCounts = trackTileCounts;
        this.protectionTileCount = protectionTileCount;
        this.arrowTileCount = arrowTileCount;
        this.questionTileCount = questionTileCount;
        this.surpriseTileCount = surpriseTileCount;
        this.multiplierDiceType = multiplierDiceType;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * The size of every track on this level, starting with the regular track of 52 squares
     * and then each extra ring from the inside out. The list is read only.
     */
    public List<Integer> getTrackTileCounts() {
        return trackTileCounts;
    }

    public int getTotalTrackTileCount() {
        int totalTiles = 0;
        for (int trackTiles : trackTileCounts) {
            totalTiles += trackTiles;
        }
        return totalTiles;
    }

    public int getProtectionTileCount() {
        return protectionTileCount;
    }

    public int getArrowTileCount() {
        return arrowTileCount;
    }

    public int getQuestionTileCount() {
        return questionTileCount;
    }

    public int getQuestionTilesPerQuestionDifficulty() {
        return questionTileCount / QUESTION_DIFFICULTY_COUNT;
    }

    public int getSurpriseTileCount() {
        return surpriseTileCount;
    }

    public boolean usesMultiplierDice() {
        return multiplierDiceType != null;
    }

    /**
     * The Boost or UltraBoost die that this level rolls together with the step die.
     * On the Easy level the Optional is empty.
     */
    public Optional<DiceType> getMultiplierDiceType() {
        return Optional.ofNullable(multiplierDiceType);
    }

    // Swing combo boxes call toString to show their items, so we return the friendly name
    @Override
    public String toString() {
        return displayName;
    }
}
