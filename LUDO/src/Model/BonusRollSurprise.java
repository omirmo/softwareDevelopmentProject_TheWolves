package Model;

/**
 * E6, chance 10 percent. The player rolls at once the step die and the UltraBoost die, on any
 * level and even after two 6s. A 6 on this roll gives one more roll, but it does not count in
 * the row of 6s, see FR SURP 6.
 */
public class BonusRollSurprise implements SurpriseEffect {

    @Override
    public String getName() {
        return Texts.get("surprise.bonusRoll");
    }

    @Override
    public int getChancePercent() {
        return 10;
    }

    @Override
    public MoveResult apply(GameSession game, GamePiece piece) {
        game.giveBonusUltraBoostRoll();
        return null;
    }
}
