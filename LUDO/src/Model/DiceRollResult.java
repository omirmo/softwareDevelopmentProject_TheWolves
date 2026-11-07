package Model;

import java.util.Optional;

/**
 * What came out of one roll, AKA the step die and maybe one multiplier die.
 *
 * the steps die is a simple die, has 6 sides meaning values of 1 to 6
 * the boost (or ultra boost) has values 1 to 3 on Medium difficulty (or 1 to 6 on Hard difficulty)
 * but the end result for the boost die is always (n-1) so the values are 0 to 2 (or 0 to 5)
 * and yes it can actually make the player not move at all during their turn
 * 
 * additionally, if the steps die gets a 6: the player can take a piece out of their castle onto the board's path
 */
public final class DiceRollResult {

    // Rolling this on the step die is the only way to bring a piece out of the castle
    public static final int CASTLE_EXIT_VALUE = 6;

    private final int stepDiceValue;
    // Stays null when the roll had no multiplier die, which is always the case on the Easy level
    private final DiceType multiplierDiceType;
    private final int multiplierDiceValue;

    private DiceRollResult(int stepDiceValue, DiceType multiplierDiceType, int multiplierDiceValue) {
        if (DiceType.STEP.isValidFace(stepDiceValue)==false) {
            throw new IllegalArgumentException("A step die can only show 1 to 6, but it showed " + stepDiceValue + ".");
        }
        this.stepDiceValue = stepDiceValue;
        this.multiplierDiceType = multiplierDiceType;
        this.multiplierDiceValue = multiplierDiceValue;
    }

    /**
     * Creates a result for a roll of the step die only.
     */
    public static DiceRollResult stepDiceOnly(int stepDiceValue) {
        return new DiceRollResult(stepDiceValue, null, 0);
    }

    /**
     * Creates a result for a roll of BOTH dice (steps + ONE of the boost dice).
     */
    public static DiceRollResult withMultiplierDice(int stepDiceValue, DiceType multiplierDiceType, int multiplierDiceValue) {
        if (multiplierDiceType == null || !multiplierDiceType.isMultiplierDice()) {
            throw new IllegalArgumentException("The second die must be a Boost or an UltraBoost die.");
        }
        if (!multiplierDiceType.isValidFace(multiplierDiceValue)) {
            throw new IllegalArgumentException("A " + multiplierDiceType.getDisplayName() + " cannot show " + multiplierDiceValue + ".");
        }
        return new DiceRollResult(stepDiceValue, multiplierDiceType, multiplierDiceValue);
    }

    public int getStepDiceValue() {
        return stepDiceValue;
    }
    public boolean hasMultiplierDice() {
        return (multiplierDiceType != null);
    }
    public Optional<DiceType> getMultiplierDiceType() {
        return Optional.ofNullable(multiplierDiceType);
    }

    /**
     * Returns the face the multiplier die showed. 
     * Call hasMultiplierDice first, because a roll without a multiplier die has no value to return.
     */
    public int getMultiplierDiceValue() {
        if (!hasMultiplierDice()) {
            throw new IllegalStateException("This roll did not include a multiplier die.");
        }
        return multiplierDiceValue;
    }

    /**
     * The number we multiply the step die by. without a boost die the multiplier is 1.
     */
    public int getMultiplierFactor() {
        if (!hasMultiplierDice()) {
            return 1;
        }
        return multiplierDiceValue - 1;
    }

    /**
     * How many steps a piece that is already on the board may move with this roll.
     */
    public int getStepsForPieceOnBoard() {
        return stepDiceValue * getMultiplierFactor();
    }

    /**
     * a simple "did the steps die get a 6" meaning- "can we take a piece out of the castle"
     */
    public boolean allowsLeavingCastle() {
        return stepDiceValue == CASTLE_EXIT_VALUE;
    }

    @Override
    public String toString() {
        if (!hasMultiplierDice()) {
            return "Step die " + stepDiceValue;
        }
        return "Step die " + stepDiceValue + " and " + multiplierDiceType.getDisplayName() + " " + multiplierDiceValue;
    }
}
