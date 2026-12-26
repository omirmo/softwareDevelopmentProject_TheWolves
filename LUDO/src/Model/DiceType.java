package Model;

import java.util.Locale;

/**
 * The three kinds of dice described in the project specification.
 *
 * STEP is the regular die with faces 1 to 6 that every level uses. 
 * BOOST determines how much does the STEP die gets multiplied in Medium difficulty (has values 1 to 3)
 * ULTRA_BOOST determines how much does the STEP die gets multiplied in Hard difficulty (has values 1 to 6)
 */
public enum DiceType {
    STEP(1, 6, false),
    BOOST(1, 3, true),
    ULTRA_BOOST(1, 6, true);

    private final int lowestFace;
    private final int highestFace;
    private final boolean multiplierDice;

    DiceType(int lowestFace, int highestFace, boolean multiplierDice) {
        this.lowestFace = lowestFace;
        this.highestFace = highestFace;
        this.multiplierDice = multiplierDice;
    }

    // getters and is's (which is just another type of getter?)
    /**
     * The name in the chosen language, taken from the texts files.
     */
    public String getDisplayName() {
        return Texts.get("dice." + name().toLowerCase(Locale.ROOT));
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
        return getDisplayName();
    }
}
