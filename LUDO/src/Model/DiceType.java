package Model;

/**
 * The three kinds of dice described in the project specification.
 *
 * STEP is the regular die with faces 1 to 6 that every level uses. 
 * BOOST determines how much does the STEP die gets multiplied in Medium difficulty (has values 1 to 3)
 * ULTRA_BOOST determines how much does the STEP die gets multiplied in Hard difficulty (has values 1 to 6)
 */
public enum DiceType {
    STEP("Step die", 1, 6, false),
    BOOST("Boost die", 1, 3, true),
    ULTRA_BOOST("UltraBoost die", 1, 6, true);

    private final String displayName;
    private final int lowestFace;
    private final int highestFace;
    private final boolean multiplierDice;

    DiceType(String displayName, int lowestFace, int highestFace, boolean multiplierDice) {
        this.displayName = displayName;
        this.lowestFace = lowestFace;
        this.highestFace = highestFace;
        this.multiplierDice = multiplierDice;
    }

    // getters and is's (which is just another type of getter?)
    public String getDisplayName() {
        return displayName;
    }
    public int getLowestFace() {
        return lowestFace;
    }
    public int getHighestFace() {
        return highestFace;
    }
    public int getFaceCount() {
        return highestFace - lowestFace + 1;
    }
    public boolean isMultiplierDice() {
        return multiplierDice;
    }
    public boolean isValidFace(int faceValue) {
        return faceValue >= lowestFace && faceValue <= highestFace;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
