package Model;

import java.util.Random;

/**
 * Rolls dice using the Random built in class (or is it a type? same thing? im unsure)
 */
public class DiceRoller {
    private final Random random;

    // builder function:
    public DiceRoller(Random random) {
        if (random == null) { // if no Random given - throw exception
            throw new IllegalArgumentException("The dice roller needs a source of random numbers.");
        }
        this.random = random;
    }

    /** Rolls ONLY the regular step die => easy difficulty die throw */
    public DiceRollResult rollStepDiceOnly() {
        return DiceRollResult.stepDiceOnly(rollSingleDie(DiceType.STEP));
    }

    /**
     * Rolls the step die && the given multiplier die together, which must be Boost or UltraBoost.
     * The step die is always rolled first, and the tests rely on that order.
     */
    public DiceRollResult rollStepDiceWithMultiplier(DiceType multiplierDiceType) {
        if (multiplierDiceType == null || multiplierDiceType.isMultiplierDice()==false) {
        	// if: gave an illegal ENum die then throw exception
            throw new IllegalArgumentException("Please choose a Boost or an UltraBoost die as the multiplier.");
        }
        int stepDiceValue = rollSingleDie(DiceType.STEP);
        int multiplierDiceValue = rollSingleDie(multiplierDiceType);
        return DiceRollResult.withMultiplierDice(stepDiceValue, multiplierDiceType, multiplierDiceValue);
    }

    // changed the function because i didnt like what the AI did:
    // now its a simple nextInt function from the lowest face of the dice to the highest face
    // for example- from 1 to 7 but 7 isnt included so its a very simple from 1 to 6.
    // and we use the getLowestFace just in case there will be an addition to the rules that a dice doesnt have the face with value of 1 or something like that
    private int rollSingleDie(DiceType diceType) {
        return random.nextInt(diceType.getLowestFace(), diceType.getFaceCount()+1);
    }

}



