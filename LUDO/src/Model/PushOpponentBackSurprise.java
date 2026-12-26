package Model;

/**
 * E2, chance 10 percent. The player rolls the step die and chooses a piece of another player,
 * which moves back by half of the roll, rounded up, see FR SURP 3. If no piece of any other
 * player can move back, the event is cancelled.
 */
public class PushOpponentBackSurprise implements SurpriseEffect {

    @Override
    public String getName() {
        return Texts.get("surprise.pushOpponentBack");
    }

    @Override
    public int getChancePercent() {
        return 10;
    }

    @Override
    public MoveResult apply(GameSession game, GamePiece piece) {
        int roll = game.rollOneStepDie();
        // Adding 1 before dividing rounds a half up, so 5 gives 3 and 6 gives 3
        int steps = (roll + 1) / 2;
        game.askToChooseOpponentPiece(roll, steps);
        return null;
    }
}
