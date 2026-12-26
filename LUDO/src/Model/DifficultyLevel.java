package Model;

import java.util.List;
import java.util.Locale;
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
    EASY(List.of(52), 4, 4, 0, 0, null),
    MEDIUM(List.of(52, 64), 8, 8, 6, 2, DiceType.BOOST),
    HARD(List.of(52, 64, 72), 12, 12, 9, 3, DiceType.ULTRA_BOOST);

    // Every level has one start square per color, so there are always four of them
    public static final int START_TILE_COUNT = 4;

    /**
     * Each color has six final movement positions:
     * five colored home path squares and the central finish.
     */
    public static final int HOME_PATH_TILES_PER_COLOR = 6;

    // Question squares come in three question difficulties, easy, medium and hard,
    // and the spec gives the same number of squares to each of them
    private static final int QUESTION_DIFFICULTY_COUNT = 3;

    private final List<Integer> trackTileCounts;
    private final int protectionTileCount;
    private final int arrowTileCount;
    private final int questionTileCount;
    private final int surpriseTileCount;
    // Stays null on the Easy level, because Easy uses only the regular step die
    private final DiceType multiplierDiceType;

    DifficultyLevel(List<Integer> trackTileCounts, int protectionTileCount, int arrowTileCount,
                    int questionTileCount, int surpriseTileCount, DiceType multiplierDiceType) {
        this.trackTileCounts = trackTileCounts;
        this.protectionTileCount = protectionTileCount;
        this.arrowTileCount = arrowTileCount;
        this.questionTileCount = questionTileCount;
        this.surpriseTileCount = surpriseTileCount;
        this.multiplierDiceType = multiplierDiceType;
    }

    /**
     * The name of the level in the chosen language. The texts files call it level.easy and so on.
     */
    public String getDisplayName() {
        return Texts.get("level." + name().toLowerCase(Locale.ROOT));
    }

    /**
     * Returns the number of squares in each track, starting from the inner track.
     * Easy has [52], Medium has [52, 64] and Hard has [52, 64, 72].
     * The returned list cannot be modified.
     */
    public List<Integer> getTrackTileCounts() {
        return trackTileCounts;
    }

    /**
     * Calculates the total number of squares on all tracks for this level.
     * For example, Medium has 52 + 64 = 116 squares.
     * This does not include home path or castle
     */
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

    /**
     * Calculates how many question squares belong to each question difficulty.
     * The squares are divided equally between easy, medium and hard questions.
     * For example, Medium has 6 question squares, so each difficulty gets 2.
     */
    public int getQuestionTilesPerQuestionDifficulty() {
        return questionTileCount / QUESTION_DIFFICULTY_COUNT;
    }

    public int getSurpriseTileCount() {
        return surpriseTileCount;
    }

    /**
     * Checks if this level uses an extra multiplier die.
     * Easy does not use one, while Medium and Hard do.
     */
    public boolean usesMultiplierDice() {
        return multiplierDiceType != null;
    }

    /**
     * Returns the multiplier die used by this difficulty level.
     * Easy returns an empty Optional because it has no multiplier die.
     * This lets other classes check for a die without dealing with null.
     */
    public Optional<DiceType> getMultiplierDiceType() {
        return Optional.ofNullable(multiplierDiceType);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
